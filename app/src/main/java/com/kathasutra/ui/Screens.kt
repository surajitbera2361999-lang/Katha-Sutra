package com.kathasutra.ui

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.kathasutra.AppViewModel
import com.kathasutra.data.Verse
import com.kathasutra.data.meaning
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private val topLevel = listOf("home", "chapters", "bookmarks", "settings")

@Composable
fun KathaApp(vm: AppViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    var splash by rememberSaveable { mutableStateOf(true) }

    Box(Modifier.fillMaxSize()) {
        DivineBackground(Modifier.fillMaxSize()) {}
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            bottomBar = {
                if (route in topLevel) FloatingNav(route) { r ->
                    nav.navigate(r) { popUpTo("home"); launchSingleTop = true }
                }
            }
        ) { pad ->
            NavHost(
                nav, startDestination = "home", modifier = Modifier.padding(pad),
                enterTransition = { fadeIn(tween(350)) + slideInHorizontally(tween(350)) { it / 10 } },
                exitTransition = { fadeOut(tween(200)) },
                popEnterTransition = { fadeIn(tween(350)) },
                popExitTransition = { fadeOut(tween(250)) + slideOutHorizontally(tween(300)) { it / 10 } }
            ) {
                composable("home") {
                    HomeScreen(vm, { nav.navigate("chapters") }) { nav.navigate("verse/$it") }
                }
                composable("chapters") { ChaptersScreen(vm) { nav.navigate("verses/$it") } }
                composable(
                    "verses/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { e ->
                    VersesScreen(vm, e.arguments!!.getLong("id"), { nav.popBackStack() }) {
                        nav.navigate("verse/$it")
                    }
                }
                composable(
                    "verse/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { e -> DetailScreen(vm, e.arguments!!.getLong("id")) { nav.popBackStack() } }
                composable("bookmarks") { BookmarksScreen(vm) { nav.navigate("verse/$it") } }
                composable("settings") { SettingsScreen(vm) }
            }
        }
        if (splash) IrisSplash { splash = false }
    }
}

// ---------- Home ----------
@Composable
fun HomeScreen(vm: AppViewModel, onStart: () -> Unit, onOpen: (Long) -> Unit) {
    val daily by vm.daily.collectAsStateWithLifecycle()
    val tr = rememberInfiniteTransition(label = "btn")
    val pulse by tr.animateFloat(
        1f, 1.05f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "pulse"
    )
    Box(Modifier.fillMaxSize()) {
        LightBeam(Modifier.fillMaxWidth().height(420.dp))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            GlowLotus()
            Row(Modifier.appear(0), verticalAlignment = Alignment.CenterVertically) {
                ShimmerText("Katha", 44.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Sutra", color = Gold, fontSize = 44.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                )
            }
            Text("গল্পে শুনি, সহজে বুঝি", color = Color.White, fontSize = 20.sp, modifier = Modifier.appear(1))
            Spacer(Modifier.height(6.dp))
            Text(
                "শ্রীমদ্ভগবদগীতা", color = Gold, fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.appear(2)
            )
            Text(
                "জ্ঞান • কর্ম • ভক্তি", color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp, modifier = Modifier.appear(2)
            )
            Spacer(Modifier.height(26.dp))

            daily?.let { v ->
                Column(
                    Modifier
                        .appear(3)
                        .fillMaxWidth()
                        .background(Paper, RoundedCornerShape(22.dp))
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            "✨ আজকের শ্লোক  ·  শ্লোক ${v.number}", color = Color(0xFF8A5A00),
                            fontWeight = FontWeight.Bold, fontSize = 14.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            v.sanskrit, color = PaperInk, fontSize = 19.sp,
                            lineHeight = 29.sp, fontFamily = FontFamily.Serif
                        )
                    }
                    TicketDivider()
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp)) {
                        Text(
                            v.meaning, color = PaperInk.copy(alpha = 0.85f),
                            fontSize = 15.sp, maxLines = 3, lineHeight = 22.sp
                        )
                        TextButton(onClick = { onOpen(v.id) }, modifier = Modifier.align(Alignment.End)) {
                            Text("পড়ুন ও শুনুন  →", color = Color(0xFF8A5A00), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                modifier = Modifier
                    .appear(4)
                    .fillMaxWidth()
                    .height(56.dp)
                    .graphicsLayer { scaleX = pulse; scaleY = pulse },
                shape = RoundedCornerShape(30.dp)
            ) { Text("শুরু করুন  →", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- Top bar ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KsTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif) },
        navigationIcon = {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "back")
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent, titleContentColor = Color.White,
            navigationIconContentColor = Color.White, actionIconContentColor = Color.White
        )
    )
}

// ---------- Chapters: bishal songkhya, upor-niche swipe (Skyline video-r "Choose a floor") ----------
@Composable
fun ChaptersScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    val sections by vm.sections().collectAsStateWithLifecycle(emptyList())
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        KsTopBar("অধ্যায় বাছুন")
        if (sections.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = Gold) }
        } else {
            val pager = rememberPagerState(pageCount = { sections.size })
            Row(Modifier.weight(1f).fillMaxWidth()) {
                VerticalPager(state = pager, modifier = Modifier.weight(1f).fillMaxHeight()) { page ->
                    val s = sections[page]
                    val off = (pager.currentPage - page) + pager.currentPageOffsetFraction
                    val a = (1f - abs(off)).coerceIn(0f, 1f)
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp)
                            .graphicsLayer {
                                alpha = 0.15f + 0.85f * a
                                scaleX = 0.8f + 0.2f * a
                                scaleY = 0.8f + 0.2f * a
                                translationY = off * -120f
                            },
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("অধ্যায়", color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${s.number}",
                            style = TextStyle(
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFFFFE9A0), Gold, Color(0xFF9A6A00))
                                ),
                                fontSize = 140.sp, fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        )
                        Text(s.title, color = Color.White, fontSize = 26.sp, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.height(4.dp))
                        Text("${s.verseCount} টি শ্লোক", color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp)
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { onOpen(s.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.height(52.dp)
                        ) { Text("অধ্যায় খুলুন  →", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                        Spacer(Modifier.height(12.dp))
                        Text("↕ উপরে-নিচে টেনে অধ্যায় বদলান", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    }
                }
                Column(
                    Modifier.fillMaxHeight().padding(end = 14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    sections.forEachIndexed { i, _ ->
                        val sel = pager.currentPage == i
                        val h by animateDpAsState(if (sel) 20.dp else 6.dp, label = "dot")
                        Box(
                            Modifier
                                .padding(vertical = 3.dp)
                                .width(6.dp).height(h)
                                .background(if (sel) Gold else Color.White.copy(alpha = 0.3f), CircleShape)
                                .clickable { scope.launch { pager.animateScrollToPage(i) } }
                        )
                    }
                }
            }
        }
    }
}

// ---------- Verse list ----------
@Composable
fun VersesScreen(vm: AppViewModel, sectionId: Long, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val section by vm.section(sectionId).collectAsStateWithLifecycle(null)
    val verses by vm.verses(sectionId).collectAsStateWithLifecycle(emptyList())
    Column(Modifier.fillMaxSize()) {
        KsTopBar(section?.let { "অধ্যায় ${it.number} – ${it.title}" } ?: "", onBack)
        section?.let {
            Text(
                "মোট শ্লোক: ${it.verseCount} টি", color = Gold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(8.dp), fontWeight = FontWeight.SemiBold
            )
        }
        if (verses.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text("এই অধ্যায়ের শ্লোক শীঘ্রই আসছে 🙏", fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        } else LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(verses, key = { _, v -> v.id }) { i, v ->
                PressCard(onClick = { onOpen(v.id) }, modifier = Modifier.appear(i).fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("শ্লোক ${v.number}", fontWeight = FontWeight.Bold, color = Gold)
                            Text(v.meaning, maxLines = 2, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                        }
                        Icon(Icons.Default.PlayCircle, null, tint = Gold, modifier = Modifier.size(38.dp))
                    }
                }
            }
        }
    }
}

// ---------- Verse detail: six layers + story ----------
private val layerTitles = listOf(
    "মূল শ্লোক", "প্রেক্ষাপট", "আধ্যাত্মিক ব্যাখ্যা",
    "ব্যক্তিগত জীবন", "পরিবার ও সমাজ", "পেশাগত জীবন", "গল্প"
)
private val layerEmoji = listOf("📖", "🏛️", "🕉️", "🧘", "👨‍👩‍👧", "💼", "📚")
private val Brown = Color(0xFF8A5A00)

@Composable
fun DetailScreen(vm: AppViewModel, firstId: Long, onBack: () -> Unit) {
    var verseId by remember { mutableLongStateOf(firstId) }
    val verse by vm.verse(verseId).collectAsStateWithLifecycle(null)
    val saved by vm.isBookmarked(verseId).collectAsStateWithLifecycle(false)
    val scale by vm.fontScale.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { layerTitles.size })
    val scope = rememberCoroutineScope()
    val bookmarkScale by animateFloatAsState(
        if (saved) 1.15f else 0.9f, spring(dampingRatio = 0.3f), label = "bm"
    )

    DisposableEffect(Unit) { onDispose { vm.speaker.stop(); vm.audio.stop() } }
    LaunchedEffect(verseId) { pagerState.scrollToPage(0) }

    fun go(delta: Int) {
        val v = verse ?: return
        scope.launch {
            vm.neighbour(v, delta)?.let {
                vm.speaker.stop(); vm.audio.stop(); verseId = it.id
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        KsTopBar("শ্লোক ${verse?.number ?: ""}", onBack, actions = {
            IconButton(onClick = { verse?.let { vm.toggleBookmark(it.id, saved) } }) {
                Icon(
                    if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "bookmark",
                    tint = if (saved) Gold else Color.White,
                    modifier = Modifier.graphicsLayer { scaleX = bookmarkScale; scaleY = bookmarkScale }
                )
            }
        })
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage, edgePadding = 8.dp,
            containerColor = Color.Transparent, contentColor = Gold
        ) {
            layerTitles.forEachIndexed { i, t ->
                Tab(
                    selected = pagerState.currentPage == i,
                    onClick = { scope.launch { pagerState.animateScrollToPage(i) } },
                    selectedContentColor = Gold,
                    unselectedContentColor = Color.White.copy(alpha = 0.6f),
                    text = { Text(t, fontSize = 14.sp) }
                )
            }
        }
        val v = verse
        if (v == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                CircularProgressIndicator(color = Gold)
            }
        } else {
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                    LayerPage(page, v, scale)
                }
            }
            PlayerBar(vm, v, onPrev = { go(-1) }, onNext = { go(1) })
        }
    }
}

// Kagoj-er mote cream card (tikit-er dhaanche)
@Composable
private fun LayerPage(page: Int, v: Verse, scale: Float) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Paper, RoundedCornerShape(22.dp))
            .padding(20.dp)
    ) {
        Text(
            "${layerEmoji[page]}  ${layerTitles[page]}",
            fontWeight = FontWeight.Bold, color = Brown, fontSize = 18.sp, fontFamily = FontFamily.Serif
        )
        Spacer(Modifier.height(12.dp))
        when (page) {
            0 -> {
                Label("সংস্কৃত শ্লোক")
                Text(
                    v.sanskrit, color = PaperInk, fontSize = (20 * scale).sp,
                    lineHeight = (31 * scale).sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.height(10.dp))
                TicketDivider()
                Spacer(Modifier.height(10.dp))
                Label("বাংলা উচ্চারণ")
                Text(v.banglaUccharon, color = PaperInk, fontSize = (17 * scale).sp, lineHeight = (27 * scale).sp)
                Spacer(Modifier.height(14.dp))
                if (v.banglaArtho.isNotBlank()) {
                    Label("সহজ বাংলা অর্থ")
                    Text(v.banglaArtho, color = PaperInk, fontSize = (17 * scale).sp, lineHeight = (27 * scale).sp)
                } else {
                    Label("অর্থ (ইংরেজি) · বাংলা অর্থ শীঘ্রই আসছে")
                    Text(v.englishArtho, color = PaperInk, fontSize = (16 * scale).sp, lineHeight = (25 * scale).sp)
                }
            }
            1 -> Body(v.contextText, scale)
            2 -> Body(v.spiritualText, scale)
            3 -> Body(v.personalText, scale)
            4 -> Body(v.familyText, scale)
            5 -> Body(v.professionalText, scale)
            else -> Body(v.storyText, scale)
        }
    }
}

@Composable
private fun Body(t: String, scale: Float) {
    Text(
        if (t.isBlank()) "এই অংশ শীঘ্রই যোগ করা হবে 🙏" else t,
        color = PaperInk, fontSize = (17 * scale).sp, lineHeight = (28 * scale).sp
    )
}

@Composable
private fun Label(t: String) {
    Text(t, fontWeight = FontWeight.Bold, color = Brown, fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
}

private fun fmt(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

// ---------- Player ----------
@Composable
fun PlayerBar(vm: AppViewModel, v: Verse, onPrev: () -> Unit, onNext: () -> Unit) {
    val ctx = LocalContext.current
    val voice by vm.voice.collectAsStateWithLifecycle()
    val ttsSpeaking by vm.speaker.speaking.collectAsStateWithLifecycle()
    val exoPlaying by vm.audio.playing.collectAsStateWithLifecycle()
    val pos by vm.audio.position.collectAsStateWithLifecycle()
    val dur by vm.audio.duration.collectAsStateWithLifecycle()
    val err by vm.audio.error.collectAsStateWithLifecycle()

    val file: String? = if (voice == "female") v.audioFemale else v.audioMale
    val playingNow = if (file != null) exoPlaying else ttsSpeaking

    LaunchedEffect(v.id, file) {
        vm.audio.stop()
        if (file != null) vm.audio.load(file)
    }
    LaunchedEffect(exoPlaying) {
        while (exoPlaying) { vm.audio.tick(); delay(250) }
    }
    LaunchedEffect(err) {
        if (err) Toast.makeText(
            ctx, "অডিও চালানো যাচ্ছে না। ফাইলের নাম বা লিংক ঠিক আছে কিনা দেখুন।", Toast.LENGTH_LONG
        ).show()
    }

    val playScale by animateFloatAsState(
        if (playingNow) 1.1f else 1f, spring(dampingRatio = 0.4f), label = "play"
    )
    val onPlay: () -> Unit = {
        if (file != null) vm.audio.toggle()
        else if (ttsSpeaking) vm.speaker.stop()
        else if (v.banglaArtho.isBlank() && v.storyText.isBlank()) {
            Toast.makeText(ctx, "এই শ্লোকের বাংলা ব্যাখ্যা শীঘ্রই আসছে।", Toast.LENGTH_SHORT).show()
        }
        else if (!vm.speaker.speak("${v.banglaArtho}। ${v.storyText}")) {
            Toast.makeText(
                ctx, "ফোনে বাংলা TTS ভয়েস নেই। Settings → Text-to-speech থেকে বাংলা ইনস্টল করুন।",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Surface(
        color = Color(0xFF0E1230),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Equalizer(playingNow)
                Spacer(Modifier.width(10.dp))
                Text(
                    if (file != null) (if (voice == "female") "নারী কণ্ঠ" else "পুরুষ কণ্ঠ")
                    else "ফোনের কণ্ঠ (রেকর্ড করা অডিও এখনো নেই)",
                    color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp
                )
            }
            if (file != null) {
                Slider(
                    value = pos.toFloat().coerceAtMost(maxOf(dur, 1L).toFloat()),
                    onValueChange = { vm.audio.seekTo(it.toLong()) },
                    valueRange = 0f..maxOf(dur, 1L).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Gold, activeTrackColor = Gold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(fmt(pos), color = Color.White, fontSize = 12.sp)
                    Text(fmt(dur), color = Color.White, fontSize = 12.sp)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, "prev", tint = Color.White) }
                if (file != null) IconButton(onClick = { vm.audio.skip(-10_000) }) {
                    Icon(Icons.Default.Replay10, "back10", tint = Color.White)
                }
                FilledIconButton(
                    onClick = onPlay,
                    modifier = Modifier.size(58.dp).graphicsLayer { scaleX = playScale; scaleY = playScale },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Gold, contentColor = Color.Black)
                ) {
                    Icon(if (playingNow) Icons.Default.Pause else Icons.Default.PlayArrow, "play")
                }
                if (file != null) IconButton(onClick = { vm.audio.skip(10_000) }) {
                    Icon(Icons.Default.Forward10, "fwd10", tint = Color.White)
                }
                IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "next", tint = Color.White) }
            }
        }
    }
}

// ---------- Bookmarks ----------
@Composable
fun BookmarksScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    val list by vm.bookmarks().collectAsStateWithLifecycle(emptyList())
    Column(Modifier.fillMaxSize()) {
        KsTopBar("পছন্দের শ্লোক")
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text("এখনো কোনো শ্লোক বুকমার্ক করা হয়নি।", textAlign = TextAlign.Center)
            }
        } else LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(list, key = { _, v -> v.id }) { i, v ->
                PressCard(onClick = { onOpen(v.id) }, modifier = Modifier.appear(i).fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("শ্লোক ${v.number}", fontWeight = FontWeight.Bold, color = Gold)
                        Text(v.meaning, maxLines = 2, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// ---------- Settings ----------
@Composable
fun SettingsScreen(vm: AppViewModel) {
    val scale by vm.fontScale.collectAsStateWithLifecycle()
    val voice by vm.voice.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        KsTopBar("সেটিংস")
        Column(Modifier.padding(20.dp)) {
            Text("কণ্ঠ বাছাই", fontWeight = FontWeight.Bold, color = Gold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = voice == "male", onClick = { vm.voice.value = "male" },
                    label = { Text("পুরুষ কণ্ঠ") }
                )
                FilterChip(
                    selected = voice == "female", onClick = { vm.voice.value = "female" },
                    label = { Text("নারী কণ্ঠ") }
                )
            }
            Spacer(Modifier.height(24.dp))
            Text("লেখার সাইজ", fontWeight = FontWeight.Bold, color = Gold)
            Slider(value = scale, onValueChange = { vm.fontScale.value = it }, valueRange = 0.8f..1.6f)
            Text("নমুনা লেখা: ধর্মক্ষেত্রে কুরুক্ষেত্রে", fontSize = (17 * scale).sp)
            Spacer(Modifier.height(24.dp))
            Text("Katha Sutra v1.2 – শ্রীমদ্ভগবদগীতা", color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp)
        }
    }
}
