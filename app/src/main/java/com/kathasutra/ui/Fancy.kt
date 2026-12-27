package com.kathasutra.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.hypot

// Camera lens-er moto gol chhidro bere giye app dekhay (Lumiere video theke projukti)
@Composable
fun IrisSplash(onDone: () -> Unit) {
    val r = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        glow.animateTo(1f, tween(900))
        delay(600)
        r.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
        onDone()
    }
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) { awaitPointerEvent().changes.forEach { it.consume() } }
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color(0xFF04050F))
            val maxR = hypot(size.width, size.height) / 2f
            val radius = 70.dp.toPx() + r.value * maxR
            drawCircle(Color.Black, radius = radius, center = center, blendMode = BlendMode.Clear)
            drawCircle(
                Gold.copy(alpha = 0.85f * (1f - r.value)), radius = radius, center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer { alpha = glow.value * (1f - r.value) },
            Alignment.Center
        ) { Text("ॐ", fontSize = 56.sp, color = Gold) }
    }
}

// Bhasha-ghor pill menu (Lumiere video theke)
@Composable
fun FloatingNav(route: String?, onGo: (String) -> Unit) {
    val items = listOf(
        Triple("home", "হোম", Icons.Default.Home),
        Triple("chapters", "অধ্যায়", Icons.Default.MenuBook),
        Triple("bookmarks", "পছন্দের", Icons.Default.Star),
        Triple("settings", "সেটিংস", Icons.Default.Settings)
    )
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF151A36), RoundedCornerShape(32.dp))
                .border(1.dp, Gold.copy(alpha = 0.25f), RoundedCornerShape(32.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { (r, label, icon) ->
                val sel = route == r
                val bg by animateColorAsState(if (sel) Gold else Color.Transparent, label = "navbg")
                Row(
                    Modifier
                        .clip(RoundedCornerShape(26.dp))
                        .background(bg)
                        .clickable { onGo(r) }
                        .padding(horizontal = if (sel) 16.dp else 12.dp, vertical = 10.dp)
                        .animateContentSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, label, tint = if (sel) Color.Black else Color.White.copy(alpha = 0.8f))
                    if (sel) {
                        Spacer(Modifier.width(6.dp))
                        Text(label, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// Upor theke ashe spotlight-er alo
@Composable
fun LightBeam(modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "beam")
    val a by tr.animateFloat(
        0.55f, 0.9f,
        infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "a"
    )
    Canvas(modifier) {
        val cx = size.width / 2f
        val p = Path().apply {
            moveTo(cx - 14.dp.toPx(), 0f)
            lineTo(cx + 14.dp.toPx(), 0f)
            lineTo(cx + size.width * 0.55f, size.height)
            lineTo(cx - size.width * 0.55f, size.height)
            close()
        }
        drawPath(p, Brush.verticalGradient(listOf(Gold.copy(alpha = 0.35f * a), Color.Transparent)))
    }
}

// Tikit-er moto dagkata line ar duto khachh
@Composable
fun TicketDivider() {
    Box(Modifier.fillMaxWidth().height(22.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth().height(2.dp).padding(horizontal = 14.dp)) {
            drawLine(
                Color(0xFFB9A98A), Offset(0f, 0f), Offset(size.width, 0f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
            )
        }
        Box(
            Modifier.align(Alignment.CenterStart).offset(x = (-11).dp).size(22.dp)
                .background(Color(0xFF080B22), CircleShape)
        )
        Box(
            Modifier.align(Alignment.CenterEnd).offset(x = 11.dp).size(22.dp)
                .background(Color(0xFF080B22), CircleShape)
        )
    }
}
