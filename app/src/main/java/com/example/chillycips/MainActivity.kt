package com.example.chillycips

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// --- ÖZEL TASARIM RENKLERİ ---
val DeepBlack = Color(0xFF080000)
val FireOrange = Color(0xFFFF8A00)
val FireRed = Color(0xFFE62E00)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ChipBrain.train(50000)
        setContent {
            ChipGameApp()
        }
    }
}

// --- ORTAK ARKA PLAN BİLEŞENİ ---
@Composable
fun FireBackground() {
    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF421100), Color.Transparent),
                        center = Offset(500f, 1500f),
                        radius = 1200f
                    )
                )
        )
    }
}

@Composable
fun ChipGameApp() {
    var currentScreen by remember { mutableStateOf("MENU") }
    var totalScore by remember { mutableIntStateOf(0) }
    var lastResult by remember { mutableStateOf("") }

    AnimatedContent(targetState = currentScreen, label = "ScreenTransition") { screen ->
        Box(modifier = Modifier.fillMaxSize()) {
            FireBackground() // Her ekranın en altına bu arka planı koyuyoruz

            when (screen) {
                "MENU" -> MenuScreen(totalScore) { currentScreen = "GAME" }
                "GAME" -> GameScreen(onGameOver = { win, points ->
                    totalScore += points
                    lastResult = if (win) "KAZANDIN!" else "YANDIN!"
                    currentScreen = "RESULT"
                })
                "RESULT" -> ResultScreen(lastResult, totalScore) { currentScreen = "MENU" }
            }
        }
    }
}

@Composable
fun MenuScreen(score: Int, onStart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🔥", fontSize = 70.sp)
        Text("Acılı", style = TextStyle(fontSize = 54.sp, fontWeight = FontWeight.Black, color = Color.White, shadow = Shadow(color = FireOrange, blurRadius = 30f)))
        Text("Cips Ruleti", style = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = FireOrange))

        Spacer(modifier = Modifier.height(60.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(70.dp)
                .clickable { onStart() }
                .shadow(elevation = 20.dp, shape = RoundedCornerShape(35.dp), spotColor = FireOrange),
            shape = RoundedCornerShape(35.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier.background(Brush.horizontalGradient(listOf(FireRed, FireOrange))).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("BAŞLA", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Surface(
            modifier = Modifier.border(1.dp, FireOrange.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            color = Color.Black.copy(alpha = 0.3f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Toplam Puanın: $score", modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp), color = Color.White, fontSize = 18.sp)
        }
    }
}

@Composable
fun GameScreen(onGameOver: (Boolean, Int) -> Unit) {
    var chipsLeft by remember { mutableIntStateOf(9) }
    var spicyLeft by remember { mutableIntStateOf(3) }
    var userSpicy by remember { mutableIntStateOf(0) }
    var agentSpicy by remember { mutableIntStateOf(0) }
    var isUserTurn by remember { mutableStateOf(true) }
    val eatenChips = remember { mutableStateListOf<Int>() }
    var showFireAnimation by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                PlayerInfo("SEN", userSpicy)
                PlayerInfo("AJAN", agentSpicy)
            }
            Spacer(modifier = Modifier.weight(1f))
            LazyVerticalGrid(columns = GridCells.Fixed(3)) {
                items(9) { index ->
                    val isEaten = eatenChips.contains(index)
                    Box(
                        modifier = Modifier.padding(8.dp).aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                            .background(if (isEaten) Color.Transparent else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isEaten) Color.Transparent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .clickable(enabled = !isEaten && isUserTurn) {
                                eatenChips.add(index)
                                val hit = Random.nextInt(chipsLeft) < spicyLeft
                                if (hit) { userSpicy++; spicyLeft--; showFireAnimation = true }
                                chipsLeft--
                                if (userSpicy >= 2) onGameOver(false, -50) else isUserTurn = false
                            },
                        contentAlignment = Alignment.Center
                    ) { if (!isEaten) {
                        Image(
                            painter = painterResource(id = R.drawable.cips_resmi), // Buraya drawable'daki dosya adını yaz
                            contentDescription = "Cips",
                            modifier = Modifier.size(100.dp) // Boyutunu buradan ayarla
                        )
                    }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(if (isUserTurn) "SIRA SENDE" else "AJAN DÜŞÜNÜYOR...", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 30.dp), fontWeight = FontWeight.Bold)
        }

        if (showFireAnimation) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AnimatedVisibility(visible = showFireAnimation, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                    Text("🔥", fontSize = 150.sp, style = TextStyle(shadow = Shadow(color = Color.Red, blurRadius = 50f)))
                }
            }
            LaunchedEffect(Unit) { delay(1000); showFireAnimation = false }
        }
    }

    if (!isUserTurn && chipsLeft > 0) {
        LaunchedEffect(isUserTurn) {
            delay(1200)
            val hit = Random.nextInt(chipsLeft) < spicyLeft
            if (hit) { agentSpicy++; spicyLeft--; showFireAnimation = true }
            chipsLeft--
            val available = (0..8).filter { !eatenChips.contains(it) }
            if (available.isNotEmpty()) eatenChips.add(available.random())
            if (agentSpicy >= 2) onGameOver(true, 100) else isUserTurn = true
        }
    }
}

@Composable
fun PlayerInfo(label: String, count: Int) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Row { repeat(2) { i -> Text("🔥", modifier = Modifier.graphicsLayer(alpha = if (i < count) 1f else 0.2f), fontSize = 24.sp) } }
    }
}

@Composable
fun ResultScreen(result: String, score: Int, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(result, fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color.White, style = TextStyle(shadow = Shadow(color = FireRed, blurRadius = 40f)))
        Text("TOPLAM PUAN: $score", color = FireOrange, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(60.dp))

        Surface(
            modifier = Modifier.height(60.dp).width(200.dp).clickable { onBack() }.shadow(10.dp, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF252525)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("TEKRAR DENE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}