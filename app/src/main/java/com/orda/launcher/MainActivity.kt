package com.orda.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD6AD55)
private val Dark = Color(0xFF101014)
private val Panel = Color(0xFF202027)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OrdaLauncher()
        }
    }
}

@Composable
fun OrdaLauncher() {
    var tab by remember { mutableStateOf("Главная") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Dark
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(35.dp))

            Text(
                "♛ ORDA RP",
                color = Gold,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "ROLEPLAY PROJECT",
                color = Color.White,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(40.dp))

            when (tab) {
                "Главная" -> {
                    Text(
                        "ДОБРО ПОЖАЛОВАТЬ",
                        color = Color.White,
                        fontSize = 22.sp
                    )

                    Spacer(Modifier.height(25.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                "ORDA | ASTANA",
                                color = Gold,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Сервер 01 · Скоро открытие",
                                color = Color.White
                            )

                            Spacer(Modifier.height(20.dp))

                            Button(
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold
                                )
                            ) {
                                Text("ИГРАТЬ", color = Dark)
                            }
                        }
                    }
                }

                "Новости" -> Page("НОВОСТИ")
                "Профиль" -> Page("АККАУНТ")
                "Настройки" -> Page("НАСТРОЙКИ")
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    "Главная", "Новости", "Профиль", "Настройки"
                ).forEach { item ->
                    TextButton(onClick = { tab = item }) {
                        Text(
                            item,
                            color = if (tab == item) Gold else Color.White,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Page(title: String) {
    Text(
        title,
        color = Gold,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )
}
