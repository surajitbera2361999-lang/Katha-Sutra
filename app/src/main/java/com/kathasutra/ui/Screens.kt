package com.kathasutra.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch

private val topLevel = listOf("home", "chapters", "bookmarks", "settings")

@Composable
fun KathaApp(vm: AppViewModel) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    Scaffold(
        bottomBar = {
            if (route in topLevel) NavigationBar(containerColor = Navy) {
                val items = listOf(
                    Triple("home", "হোম", Icons.Default.Home),
                    Triple("chapters", "অধ্যায়", Icons.AutoMirrored.Filled.List),
                    Triple("bookmarks", "পছন্দের", Icons.Default.Star),
                    Triple("settings", "সেটিংস", Icons.Default.Settings)
                )
                items.forEach { (r, label, icon) ->
                    NavigationBarItem(
                        selected = route == r,
                        onClick = {
                            nav.navigate(r) {
                                popUpTo("home"); launchSingleTop = true
                            }
                        },
                        icon = { Icon(icon, null) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold, selectedTextColor = Gold,
                            unselectedIconColor = Color.White, unselectedTextColor = Color.White,
                            indicatorColor = NavyLight
                        )
                    )
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen { nav.navigate("chapters") } }
            composable("chapters") { ChaptersScreen(vm) { nav.navigate("verses/$it") } }
            composable(
                "verses/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { e ->
                VersesScreen(vm, e.arguments!!.getLong("id"), { nav.popBackStack() }) { nav.navigate("verse/$it") }
            }
            composable(
                "verse/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { e -> DetailScreen(vm, e.arguments!!.getLong("id")) { nav.popBackStack() } }
            composable("bookmarks") { BookmarksScreen(vm) { nav.navigate("verse/$it") } }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}

// ---------- Home ----------
@Composable
fun HomeScreen(onStart: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Navy, Color(0xFF14307A), Color(0xFF0B1F5C)))
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🪷", fontSize = 64.sp)
            Spacer(Modifier.height(12.dp))
            Row {
                Text("Katha ", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text("Sutra", color = Gold, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            }
            Text("গল্পে শুনি, সহজে বুঝি", color = Color.White, fontSize = 20.sp)
            Spacer(Modifier.height(32.dp))
            Text("শ্রীমদ্ভগবদগীতা", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("জ্ঞান • কর্ম • ভক্তি", color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(30.dp)
            ) { Text("শুরু করুন  →", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

// ---------- Top bar helper ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KsTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "back")
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Navy, titleContentColor = Color.White,
            navigationIconContentColor = Color.White, actionIconContentColor = Color.White
        )
    )
}

// ---------- Chapters ----------
@Composable
fun ChaptersScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    val sections by vm.sections().collectAsStateWithLifecycle(emptyList())
    Column {
        KsTopBar("শ্রীমদ্ভগবদগীতা")
        if (sections.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sections, key = { it.id }) { s ->
                Card(
                    onClick = { onOpen(s.id) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(42.dp).background(Navy, CircleShape),
                            Alignment.Center
                        ) { Text("${s.number}", color = Color.White, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("${s.verseCount} টি শ্লোক", color = Color.Gray, fontSize = 13.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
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
    Column {
        KsTopBar(section?.let { "অধ্যায় ${it.number} – ${it.title}" } ?: "", onBack)
        section?.let {
            Surface(color = Color(0xFFFFE9A8), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "মোট শ্লোক: ${it.verseCount} টি", textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp), fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (verses.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text("এই অধ্যায়ের শ্লোক শীঘ্রই আসছে 🙏", fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        } else LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(verses, key = { it.id }) { v ->
                Card(
                    onClick = { onOpen(v.id) },
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("শ্লোক ${v.number}", fontWeight = FontWeight.Bold)
                            Text(v.banglaArtho, maxLines = 2, color = Color.Gray, fontSize = 13.sp)
                        }
                        Icon(Icons.Default.PlayCircle, null, tint = NavyLight, modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
    }
}

// ---------- Verse detail (read / listen) ----------
@Composable
fun DetailScreen(vm: AppViewModel, firstId: Long, onBack: () -> Unit) {
    var verseId by remember { mutableLongStateOf(firstId) }
    val verse by vm.verse(verseId).collectAsStateWithLifecycle(null)
    val saved by vm.isBookmarked(verseId).collectAsStateWithLifecycle(false)
    val scale by vm.fontScale.collectAsStateWithLifecycle()
    val speaking by vm.speaker.speaking.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    DisposableEffect(Unit) { onDispose { vm.speaker.stop() } }

    fun go(delta: Int) {
        val v = verse ?: return
        scope.launch {
            vm.neighbour(v, delta)?.let { vm.speaker.stop(); verseId = it.id }
        }
    }

    Column(Modifier.fillMaxSize()) {
        KsTopBar("শ্লোক ${verse?.number ?: ""}", onBack, actions = {
            IconButton(onClick = { verse?.let { vm.toggleBookmark(it.id, saved) } }) {
                Icon(if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, "bookmark")
            }
        })
        TabRow(selectedTabIndex = tab, containerColor = Color.White) {
            Tab(tab == 0, { tab = 0 }, text = { Text("পড়ুন") })
            Tab(tab == 1, { tab = 1 }, text = { Text("শুনুন") })
        }
        val v = verse
        if (v == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            if (tab == 0) ReadTab(v, scale) else ListenTab(v, scale)
        }
        // Player bar
        Surface(color = Navy) {
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { go(-1) }) { Icon(Icons.Default.SkipPrevious, "prev", tint = Color.White) }
                FilledIconButton(
                    onClick = {
                        if (speaking) vm.speaker.stop()
                        else {
                            val ok = vm.speaker.speak("${v.banglaArtho}। ${v.storyText}")
                            if (!ok) Toast.makeText(
                                ctx, "ফোনে বাংলা TTS ভয়েস নেই। Settings → Text-to-speech থেকে বাংলা ইনস্টল করুন।",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Gold, contentColor = Color.Black)
                ) { Icon(if (speaking) Icons.Default.Pause else Icons.Default.PlayArrow, "play") }
                IconButton(onClick = { go(1) }) { Icon(Icons.Default.SkipNext, "next", tint = Color.White) }
            }
        }
    }
}

@Composable
private fun ReadTab(v: Verse, scale: Float) {
    SectionLabel("📖 মূল শ্লোক (সংস্কৃত)")
    Text(v.sanskrit, fontSize = (20 * scale).sp, lineHeight = (30 * scale).sp, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(16.dp))
    SectionLabel("💬 বাংলা উচ্চারণ")
    Text(v.banglaUccharon, fontSize = (17 * scale).sp, lineHeight = (26 * scale).sp)
    Spacer(Modifier.height(16.dp))
    SectionLabel("💡 সহজ বাংলা অর্থ")
    Text(v.banglaArtho, fontSize = (17 * scale).sp, lineHeight = (26 * scale).sp)
}

@Composable
private fun ListenTab(v: Verse, scale: Float) {
    SectionLabel("🎧 অর্থ")
    Text(v.banglaArtho, fontSize = (17 * scale).sp, lineHeight = (26 * scale).sp)
    Spacer(Modifier.height(16.dp))
    SectionLabel("📚 গল্পের মাধ্যমে ব্যাখ্যা")
    Text(v.storyText, fontSize = (17 * scale).sp, lineHeight = (27 * scale).sp)
    Spacer(Modifier.height(12.dp))
    Text("নিচের ▶ বাটনে চাপ দিলে অর্থ ও গল্প শোনাবে।", color = Color.Gray, fontSize = 13.sp)
}

@Composable
private fun SectionLabel(t: String) {
    Text(t, fontWeight = FontWeight.Bold, color = Navy, fontSize = 15.sp, modifier = Modifier.padding(bottom = 6.dp))
}

// ---------- Bookmarks ----------
@Composable
fun BookmarksScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    val list by vm.bookmarks().collectAsStateWithLifecycle(emptyList())
    Column {
        KsTopBar("পছন্দের শ্লোক")
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
                Text("এখনো কোনো শ্লোক বুকমার্ক করা হয়নি।", textAlign = TextAlign.Center)
            }
        } else LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { v ->
                Card(
                    onClick = { onOpen(v.id) },
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("শ্লোক ${v.number}", fontWeight = FontWeight.Bold)
                        Text(v.banglaArtho, maxLines = 2, color = Color.Gray, fontSize = 13.sp)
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
    Column {
        KsTopBar("সেটিংস")
        Column(Modifier.padding(20.dp)) {
            Text("লেখার সাইজ", fontWeight = FontWeight.Bold)
            Slider(value = scale, onValueChange = { vm.fontScale.value = it }, valueRange = 0.8f..1.6f)
            Text("নমুনা লেখা: ধর্মক্ষেত্রে কুরুক্ষেত্রে", fontSize = (17 * scale).sp)
            Spacer(Modifier.height(24.dp))
            Text("Katha Sutra v1.0 – শ্রীমদ্ভগবদগীতা", color = Color.Gray, fontSize = 13.sp)
        }
    }
}
