package com.orda.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OrdaGold = Color(0xFFD6AD55)
private val OrdaDark = Color(0xFF101014)
private val OrdaPanel = Color(0xFF202027)
private val OrdaMuted = Color(0xFFAAAAB2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OrdaLauncher() }
    }
}

@Composable
fun OrdaLauncher() {
    var selectedTab by remember { mutableStateOf("Главная") }
    var showServerDialog by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = OrdaGold,
            background = OrdaDark,
            surface = OrdaPanel,
            onPrimary = OrdaDark,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = OrdaDark) {
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Header()
                Spacer(Modifier.height(24.dp))
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedTab) {
                        "Главная" -> HomeScreen { showServerDialog = true }
                        "Новости" -> InfoScreen(
                            "НОВОСТИ",
                            "Здесь будут новости проекта, обновления и объявления ORDA RP."
                        )
                        "Аккаунт" -> AccountScreen()
                        "Настройки" -> SettingsScreen()
                    }
                }
                NavigationBar(selectedTab) { selectedTab = it }
            }
        }

        if (showServerDialog) {
            AlertDialog(
                onDismissRequest = { showServerDialog = false },
                containerColor = OrdaPanel,
                title = { Text("ORDA RP", color = OrdaGold, fontWeight = FontWeight.Bold) },
                text = { Text("Игровой сервер ещё не подключён. Это следующий этап разработки.") },
                confirmButton = {
                    TextButton(onClick = { showServerDialog = false }) {
                        Text("ПОНЯТНО", color = OrdaGold)
                    }
                }
            )
        }
    }
}

@Composable
private fun Header() {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("♛", color = OrdaGold, fontSize = 30.sp)
        Text(
            "ORDA RP",
            color = OrdaGold,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp
        )
        Text("ROLEPLAY PROJECT", color = Color.White, fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

@Composable
private fun HomeScreen(onPlay: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ДОБРО ПОЖАЛОВАТЬ", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Твоя история начинается здесь", color = OrdaMuted, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("СЕРВЕР 01", color = OrdaGold, fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                Text("ORDA | ASTANA", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Астана • Казахстан", color = OrdaMuted, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).background(OrdaGold, RoundedCornerShape(50)))
                    Spacer(Modifier.width(8.dp))
                    Text("СКОРО ОТКРЫТИЕ", color = OrdaGold, fontSize = 11.sp)
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onPlay,
                    Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrdaGold)
                ) {
                    Text("ИГРАТЬ", color = OrdaDark, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("О ПРОЕКТЕ", color = OrdaGold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "ORDA RP — отдельный roleplay-проект. Следи за новостями и готовься к открытию.",
                    color = OrdaMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun InfoScreen(title: String, message: String) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = OrdaGold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = OrdaPanel), shape = RoundedCornerShape(18.dp)) {
            Text(message, Modifier.padding(20.dp), color = OrdaMuted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun AccountScreen() {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("АККАУНТ", color = OrdaGold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("ВХОД И РЕГИСТРАЦИЯ", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Форма аккаунта будет подключена после подготовки серверной авторизации.",
                    color = OrdaMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    var notifications by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("НАСТРОЙКИ", color = OrdaGold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Уведомления", color = Color.White)
                    Switch(checked = notifications, onCheckedChange = { notifications = it })
                }
                HorizontalDivider(color = Color(0xFF383840))
                Spacer(Modifier.height(12.dp))
                Text("Версия лаунчера: 1.0", color = OrdaMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun NavigationBar(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf("Главная", "Новости", "Аккаунт", "Настройки")
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            TextButton(onClick = { onSelect(tab) }) {
                Text(
                    tab,
                    color = if (selected == tab) OrdaGold else OrdaMuted,
                    fontSize = 11.sp,
                    fontWeight = if (selected == tab) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
