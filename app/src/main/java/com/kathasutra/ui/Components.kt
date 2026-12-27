package com.kathasutra.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

// List item gulo ekta ekta kore fade + slide hoye ashe
fun Modifier.appear(index: Int): Modifier = composed {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 70).toLong())
        a.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    this.graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * 60f
    }
}

// Chap dile card ektu choto hoye bounce kore
@Composable
fun PressCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Panel,
    contentColor: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        if (pressed) 0.96f else 1f, spring(dampingRatio = 0.5f), label = "press"
    )
    Card(
        onClick = onClick,
        interactionSource = src,
        modifier = modifier.graphicsLayer { scaleX = s; scaleY = s },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = contentColor),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(3.dp),
        content = content
    )
}

// Jhilmil kora tara
@Composable
fun StarField(modifier: Modifier = Modifier) {
    val stars = remember {
        val r = Random(7)
        List(45) { Triple(r.nextFloat(), r.nextFloat(), r.nextFloat() * 6.28f) }
    }
    val tr = rememberInfiniteTransition(label = "stars")
    val t by tr.animateFloat(
        0f, 6.2832f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t"
    )
    Canvas(modifier) {
        stars.forEachIndexed { i, st ->
            val a = 0.25f + 0.75f * ((sin(t + st.third) + 1f) / 2f)
            drawCircle(
                Color.White.copy(alpha = a),
                radius = (1.2f + (i % 3)) * density,
                center = Offset(st.first * size.width, st.second * size.height)
            )
        }
    }
}

@Composable
fun DivineBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.background(
            Brush.verticalGradient(
                listOf(Color(0xFF04050F), Color(0xFF0A1038), Color(0xFF1A1245))
            )
        )
    ) {
        StarField(Modifier.matchParentSize())
        content()
    }
}

// Alo-jhalmal pod-phul
@Composable
fun GlowLotus(size: Dp = 96.dp) {
    val tr = rememberInfiniteTransition(label = "glow")
    val s by tr.animateFloat(
        0.9f, 1.15f,
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "s"
    )
    Box(Modifier.size(size * 1.6f), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(size * 1.6f)
                .graphicsLayer { scaleX = s; scaleY = s }
                .background(
                    Brush.radialGradient(listOf(Gold.copy(alpha = 0.45f), Color.Transparent)),
                    CircleShape
                )
        )
        Text("🪷", fontSize = (size.value * 0.6f).sp)
    }
}

// Sonali jhilik deya title
@Composable
fun ShimmerText(text: String, fontSize: TextUnit, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "shimmer")
    val x by tr.animateFloat(
        -300f, 900f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "x"
    )
    Text(
        text, modifier,
        style = TextStyle(
            brush = Brush.linearGradient(
                listOf(Color.White, Gold, Color.White),
                start = Offset(x, 0f), end = Offset(x + 400f, 0f)
            ),
            fontSize = fontSize, fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
        )
    )
}

// Audio chalar somoy nachte thaka bar
@Composable
fun Equalizer(active: Boolean, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "eq")
    Row(
        modifier.height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(500, 700, 450, 620).forEach { d ->
            val h by tr.animateFloat(
                0.2f, 1f,
                infiniteRepeatable(tween(d, easing = LinearEasing), RepeatMode.Reverse),
                label = "bar$d"
            )
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight(if (active) h else 0.2f)
                    .background(Gold, RoundedCornerShape(2.dp))
            )
        }
    }
}
