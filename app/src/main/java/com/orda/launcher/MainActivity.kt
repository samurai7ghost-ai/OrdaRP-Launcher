package com.orda.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OrdaBackground = Color(0xFF090A0C)
private val OrdaPanel = Color(0xFF151619)
private val OrdaPanelLight = Color(0xFF1E1F22)
private val OrdaGold = Color(0xFFE2B957)
private val OrdaBrightGold = Color(0xFFFFD978)
private val OrdaMuted = Color(0xFFAAA9A3)
private val OrdaLine = Color(0xFF57431F)
private val OrdaGreen = Color(0xFF70C996)

private enum class LauncherPage {
    HOME,
    SERVERS,
    NEWS,
    PROFILE,
    SETTINGS,
    EVENT,
    BATTLE_PASS,
    ARTICLE
}

private data class NewsItem(
    val title: String,
    val date: String,
    val category: String,
    val description: String
)

private val projectNews = listOf(
    NewsItem(
        title = "Подготовка к открытию ORDA RP",
        date = "Скоро",
        category = "АНОНС",
        description = "Мы готовим сервер и новые подробности проекта. Следите за официальными новостями ORDA RP."
    ),
    NewsItem(
        title = "Твой мир. Твоя история.",
        date = "Скоро",
        category = "ПРОЕКТ",
        description = "Здесь появятся новости о запуске, обновлениях и жизни проекта ORDA RP."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OrdaLauncher() }
    }
}

@Composable
private fun OrdaLauncher() {
    var pageName by rememberSaveable { mutableStateOf(LauncherPage.HOME.name) }
    var selectedServer by rememberSaveable { mutableStateOf("ASTANA 01") }
    var selectedArticle by rememberSaveable { mutableStateOf(0) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    var showServerMessage by rememberSaveable { mutableStateOf(false) }
    var demoPlayerName by rememberSaveable { mutableStateOf("") }
    var demoPlayerLogin by rememberSaveable { mutableStateOf("") }

    val page = LauncherPage.valueOf(pageName)
    val serverConnected = false

    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = OrdaGold,
            background = OrdaBackground,
            surface = OrdaPanel,
            onPrimary = OrdaBackground,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = OrdaBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                Header(
                    onNotifications = { showNotifications = true },
                    onSettings = { pageName = LauncherPage.SETTINGS.name }
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (page) {
                        LauncherPage.HOME -> HomeScreen(
                            selectedServer = selectedServer,
                            serverConnected = serverConnected,
                            onPlay = { showServerMessage = true },
                            onChangeServer = { pageName = LauncherPage.SERVERS.name },
                            onEvent = { pageName = LauncherPage.EVENT.name },
                            onBattlePass = { pageName = LauncherPage.BATTLE_PASS.name },
                            onNews = { index ->
                                selectedArticle = index
                                pageName = LauncherPage.ARTICLE.name
                            }
                        )

                        LauncherPage.SERVERS -> ServerScreen(
                            selectedServer = selectedServer,
                            serverConnected = serverConnected,
                            onSelectServer = {
                                selectedServer = "ASTANA 01"
                                pageName = LauncherPage.HOME.name
                            }
                        )

                        LauncherPage.NEWS -> NewsScreen(
                            onNews = { index ->
                                selectedArticle = index
                                pageName = LauncherPage.ARTICLE.name
                            }
                        )

                        LauncherPage.PROFILE -> ProfileScreen(
                            playerName = demoPlayerName,
                            playerLogin = demoPlayerLogin,
                            onAuthenticated = { nickname, login ->
                                demoPlayerName = nickname
                                demoPlayerLogin = login
                            },
                            onSignOut = {
                                demoPlayerName = ""
                                demoPlayerLogin = ""
                            }
                        )
                        LauncherPage.SETTINGS -> SettingsScreen(
                            notificationsEnabled = notificationsEnabled,
                            onNotificationsChange = { notificationsEnabled = it }
                        )

                        LauncherPage.EVENT -> FeatureScreen(
                            title = "БАСТАМА",
                            eyebrow = "СОБЫТИЕ",
                            description = "Подробности события «Бастама» появятся ближе к открытию ORDA RP.",
                            onBack = { pageName = LauncherPage.HOME.name }
                        )

                        LauncherPage.BATTLE_PASS -> FeatureScreen(
                            title = "BATTLE PASS",
                            eyebrow = "СЕЗОННЫЙ ПРОГРЕСС",
                            description = "Информация о сезонах, наградах и заданиях будет опубликована перед запуском.",
                            onBack = { pageName = LauncherPage.HOME.name }
                        )

                        LauncherPage.ARTICLE -> ArticleScreen(
                            news = projectNews[selectedArticle],
                            onBack = { pageName = LauncherPage.NEWS.name }
                        )
                    }
                }

                BottomNavigationBar(
                    selectedPage = when (page) {
                        LauncherPage.SERVERS -> LauncherPage.SERVERS
                        LauncherPage.NEWS, LauncherPage.ARTICLE -> LauncherPage.NEWS
                        LauncherPage.PROFILE -> LauncherPage.PROFILE
                        LauncherPage.SETTINGS -> LauncherPage.SETTINGS
                        else -> LauncherPage.HOME
                    },
                    onSelect = { pageName = it.name }
                )
            }
        }

        if (showNotifications) {
            OrdaDialog(
                title = "УВЕДОМЛЕНИЯ",
                message = "Пока нет новых уведомлений. Важные новости ORDA RP появятся здесь.",
                onDismiss = { showNotifications = false }
            )
        }

        if (showServerMessage) {
            OrdaDialog(
                title = if (serverConnected) "СЕРВЕР ДОСТУПЕН" else "СКОРО ОТКРЫТИЕ",
                message = if (serverConnected) {
                    "Подключение к $selectedServer будет доступно после запуска игрового клиента."
                } else {
                    "Игровой сервер пока не подключён. Мы сообщим, когда ORDA RP будет готов к запуску."
                },
                onDismiss = { showServerMessage = false }
            )
        }
    }
}

@Composable
private fun Header(
    onNotifications: () -> Unit,
    onSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 14.dp, top = 7.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("♛", color = OrdaGold, fontSize = 25.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "ORDA",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.width(4.dp))
                Text("RP", color = OrdaGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "ROLEPLAY PROJECT",
                color = OrdaMuted,
                fontSize = 8.sp,
                letterSpacing = 2.sp
            )
        }
        HeaderAction(label = "◉", description = "Уведомления", onClick = onNotifications)
        Spacer(Modifier.width(8.dp))
        HeaderAction(label = "⚙", description = "Настройки", onClick = onSettings)
    }
}

@Composable
private fun HeaderAction(
    label: String,
    description: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(OrdaPanel)
            .border(1.dp, OrdaLine, shape)
            .semantics { contentDescription = description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = OrdaBrightGold, fontSize = 19.sp)
    }
}

@Composable
private fun HomeScreen(
    selectedServer: String,
    serverConnected: Boolean,
    onPlay: () -> Unit,
    onChangeServer: () -> Unit,
    onEvent: () -> Unit,
    onBattlePass: () -> Unit,
    onNews: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            HeroBanner()
            Spacer(Modifier.height(15.dp))
            ServerSummary(
                selectedServer = selectedServer,
                serverConnected = serverConnected,
                onChangeServer = onChangeServer
            )
            Spacer(Modifier.height(12.dp))
            PlayButton(onClick = onPlay)
            Spacer(Modifier.height(20.dp))

            SectionHeading(title = "В ЦЕНТРЕ ВНИМАНИЯ", action = "СЕЙЧАС")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HighlightCard(
                    modifier = Modifier.weight(1f),
                    eyebrow = "СОБЫТИЯ",
                    title = "Бастама",
                    caption = "Скоро",
                    glyph = "✦",
                    onClick = onEvent
                )
                HighlightCard(
                    modifier = Modifier.weight(1f),
                    eyebrow = "ORDA RP",
                    title = "BATTLE PASS",
                    caption = "Новый сезон",
                    glyph = "◇",
                    onClick = onBattlePass
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionHeading(title = "НОВОСТИ", action = "ORDA RP")
            Spacer(Modifier.height(10.dp))
            projectNews.forEachIndexed { index, news ->
                NewsCard(news = news, onClick = { onNews(index) })
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HeroBanner() {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(shape)
            .border(1.dp, Brush.linearGradient(listOf(OrdaBrightGold, OrdaLine)), shape)
    ) {
        Image(
            painter = painterResource(R.drawable.orda_astana_night),
            contentDescription = "Ночной город Астана",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x55060608),
                            Color(0x55101012),
                            Color(0xF2090A0C)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, end = 18.dp, bottom = 17.dp)
        ) {
            Text(
                text = "ORDA RP  •  ASTANA",
                color = OrdaBrightGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "ТВОЙ МИР. ТВОЯ ИСТОРИЯ",
                color = Color.White,
                fontSize = 21.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.4.sp
            )
            Text(
                text = "Новая история начинается в Астане",
                color = Color(0xFFD4D0C6),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ServerSummary(
    selectedServer: String,
    serverConnected: Boolean,
    onChangeServer: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(listOf(OrdaPanelLight, OrdaPanel, Color(0xFF111214)))
            )
            .border(1.dp, OrdaLine, shape)
            .padding(horizontal = 15.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF302617)),
            contentAlignment = Alignment.Center
        ) {
            Text("⌖", color = OrdaBrightGold, fontSize = 24.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ВЫБРАННЫЙ СЕРВЕР",
                color = OrdaMuted,
                fontSize = 8.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                text = selectedServer,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (serverConnected) OrdaGreen else OrdaGold)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (serverConnected) "ДОСТУПЕН" else "СКОРО ОТКРЫТИЕ",
                    color = if (serverConnected) OrdaGreen else OrdaGold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.7.sp,
                    maxLines = 1
                )
            }
        }
        TextButton(onClick = onChangeServer) {
            Text(
                text = "СМЕНИТЬ",
                color = OrdaBrightGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(shape)
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFFFDA78), OrdaGold, Color(0xFFC28C32)))
            )
            .border(1.dp, OrdaBrightGold, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("▶", color = OrdaBackground, fontSize = 19.sp)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "ИГРАТЬ",
                color = OrdaBackground,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp
        )
        Spacer(Modifier.weight(1f))
        Text(action, color = OrdaGold, fontSize = 8.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun HighlightCard(
    modifier: Modifier,
    eyebrow: String,
    title: String,
    caption: String,
    glyph: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(17.dp)
    Column(
        modifier = modifier
            .height(133.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF252116), OrdaPanel, Color(0xFF121315)))
            )
            .border(1.dp, OrdaLine, shape)
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    eyebrow,
                    color = OrdaGold,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(glyph, color = OrdaBrightGold, fontSize = 25.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(caption, color = OrdaMuted, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text("Подробнее  ›", color = OrdaBrightGold, fontSize = 9.sp)
        }
    }
}

@Composable
private fun NewsCard(news: NewsItem, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(shape)
            .border(1.dp, OrdaLine, shape)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(R.drawable.orda_astana_night),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xEB090A0C), Color(0xAA090A0C), Color(0x22090A0C))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.82f)
                .padding(start = 15.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Text(
                text = news.category,
                color = OrdaBrightGold,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = news.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Text(news.date, color = OrdaMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ServerScreen(
    selectedServer: String,
    serverConnected: Boolean,
    onSelectServer: () -> Unit
) {
    PageContainer {
        PageTitle("СЕРВЕРЫ", "Выбери мир, в котором начнётся твоя история.")
        Spacer(Modifier.height(18.dp))
        ServerSummary(
            selectedServer = selectedServer,
            serverConnected = serverConnected,
            onChangeServer = onSelectServer
        )
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OrdaLine, RoundedCornerShape(17.dp))
                    .padding(17.dp)
            ) {
                Text("ДОСТУПНЫЙ СЕРВЕР", color = OrdaGold, fontSize = 9.sp, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(7.dp))
                Text("ASTANA 01", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("Казахстан · Скоро открытие", color = OrdaMuted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onSelectServer,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedServer == "ASTANA 01") OrdaPanelLight else OrdaGold
                    )
                ) {
                    Text(
                        if (selectedServer == "ASTANA 01") "ВЫБРАН" else "ВЫБРАТЬ СЕРВЕР",
                        color = if (selectedServer == "ASTANA 01") OrdaBrightGold else OrdaBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Онлайн игроков появится только после подключения реального сервера.",
            color = OrdaMuted,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun NewsScreen(onNews: (Int) -> Unit) {
    PageContainer {
        PageTitle("НОВОСТИ", "Объявления и обновления ORDA RP.")
        Spacer(Modifier.height(17.dp))
        projectNews.forEachIndexed { index, news ->
            NewsCard(news = news, onClick = { onNews(index) })
            Spacer(Modifier.height(11.dp))
        }
        Text(
            text = "Новые публикации появятся здесь после официального анонса.",
            color = OrdaMuted,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun ProfileScreen(
    playerName: String,
    playerLogin: String,
    onAuthenticated: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    if (playerName.isBlank()) {
        AuthScreen(onAuthenticated = onAuthenticated)
    } else {
        PlayerProfileScreen(
            playerName = playerName,
            playerLogin = playerLogin,
            onSignOut = onSignOut
        )
    }
}

@Composable
private fun AuthScreen(onAuthenticated: (String, String) -> Unit) {
    var isRegistering by rememberSaveable { mutableStateOf(false) }
    val transition = androidx.compose.runtime.remember { Animatable(0.94f) }

    LaunchedEffect(isRegistering) {
        transition.snapTo(0.94f)
        transition.animateTo(1f, animationSpec = tween(durationMillis = 280))
    }

    PageContainer {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = transition.value
                    scaleX = transition.value
                    scaleY = transition.value
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("♛", color = OrdaBrightGold, fontSize = 34.sp, lineHeight = 38.sp)
            Text(
                "ORDA RP",
                color = OrdaBrightGold,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text("АККАУНТ ИГРОКА", color = OrdaMuted, fontSize = 9.sp, letterSpacing = 1.7.sp)
            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OrdaPanel)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OrdaLine, RoundedCornerShape(20.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        if (isRegistering) "СОЗДАЙ АККАУНТ" else "С ВОЗВРАЩЕНИЕМ",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        if (isRegistering) "Заполни данные профиля игрока." else "Войди, чтобы открыть профиль игрока.",
                        color = OrdaMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(17.dp))
                    AuthForm(
                        isRegistering = isRegistering,
                        onAuthenticated = onAuthenticated,
                        onModeChange = { isRegistering = !isRegistering }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "ДЕМО-РЕЖИМ • подойдут любые непустые данные; пароль не отправляется и не хранится.",
                color = OrdaMuted,
                fontSize = 9.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun AuthForm(
    isRegistering: Boolean,
    onAuthenticated: (String, String) -> Unit,
    onModeChange: () -> Unit
) {
    var nickname by remember { mutableStateOf("") }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatedPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var repeatedPasswordVisible by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    var feedbackIsError by remember { mutableStateOf(false) }

    if (isRegistering) {
        AuthField("Никнейм", nickname, { nickname = it })
        Spacer(Modifier.height(10.dp))
    }
    AuthField("Логин", login, { login = it })
    Spacer(Modifier.height(10.dp))
    AuthField(
        label = "Пароль",
        value = password,
        onValueChange = { password = it },
        isPassword = true,
        passwordVisible = passwordVisible,
        onTogglePassword = { passwordVisible = !passwordVisible }
    )
    if (isRegistering) {
        Spacer(Modifier.height(10.dp))
        AuthField(
            label = "Повторите пароль",
            value = repeatedPassword,
            onValueChange = { repeatedPassword = it },
            isPassword = true,
            passwordVisible = repeatedPasswordVisible,
            onTogglePassword = { repeatedPasswordVisible = !repeatedPasswordVisible }
        )
    }

    if (feedback.isNotEmpty()) {
        Spacer(Modifier.height(9.dp))
        Text(
            feedback,
            color = if (feedbackIsError) Color(0xFFFF8B83) else OrdaGreen,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }

    Spacer(Modifier.height(16.dp))
    Button(
        onClick = {
            val fieldsAreFilled = if (isRegistering) {
                nickname.isNotBlank() && login.isNotBlank() &&
                    password.isNotBlank() && repeatedPassword.isNotBlank()
            } else {
                login.isNotBlank() && password.isNotBlank()
            }
            when {
                !fieldsAreFilled -> {
                    feedback = "Заполни все поля."
                    feedbackIsError = true
                }
                isRegistering && password != repeatedPassword -> {
                    feedback = "Пароли не совпадают."
                    feedbackIsError = true
                }
                else -> onAuthenticated(
                    if (isRegistering) nickname.trim() else login.trim(),
                    login.trim()
                )
            }
        },
        modifier = Modifier.fillMaxWidth().height(51.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(containerColor = OrdaGold)
    ) {
        Text(
            if (isRegistering) "СОЗДАТЬ АККАУНТ" else "ВОЙТИ",
            color = OrdaBackground,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }

    Spacer(Modifier.height(9.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (isRegistering) "Уже есть аккаунт?" else "Впервые в ORDA RP?",
            color = OrdaMuted,
            fontSize = 11.sp
        )
        TextButton(
            onClick = {
                feedback = ""
                password = ""
                repeatedPassword = ""
                passwordVisible = false
                repeatedPasswordVisible = false
                onModeChange()
            }
        ) {
            Text(
                if (isRegistering) "ВОЙТИ" else "РЕГИСТРАЦИЯ",
                color = OrdaBrightGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        shape = RoundedCornerShape(13.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text
        ),
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (isPassword && onTogglePassword != null) {
            {
                TextButton(onClick = onTogglePassword) {
                    Text(
                        if (passwordVisible) "СКРЫТЬ" else "ПОКАЗАТЬ",
                        color = OrdaGold,
                        fontSize = 8.sp
                    )
                }
            }
        } else {
            null
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = OrdaPanelLight,
            unfocusedContainerColor = OrdaPanelLight,
            focusedBorderColor = OrdaGold,
            unfocusedBorderColor = OrdaLine,
            focusedLabelColor = OrdaBrightGold,
            unfocusedLabelColor = OrdaMuted,
            cursorColor = OrdaGold
        )
    )
}

@Composable
private fun PlayerProfileScreen(
    playerName: String,
    playerLogin: String,
    onSignOut: () -> Unit
) {
    PageContainer {
        PageTitle("ПРОФИЛЬ", "Твой аккаунт ORDA RP.")
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OrdaLine, RoundedCornerShape(18.dp))
                    .padding(20.dp)
            ) {
                Text("♛", color = OrdaGold, fontSize = 34.sp)
                Spacer(Modifier.height(8.dp))
                Text(playerName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("@$playerLogin", color = OrdaMuted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "ДЕМО-ПРОФИЛЬ • тестовый вход только в приложении",
                    color = OrdaGold,
                    fontSize = 9.sp,
                    lineHeight = 14.sp
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(47.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrdaPanelLight)
                ) {
                    Text("ВЫЙТИ ИЗ ПРОФИЛЯ", color = OrdaBrightGold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit
) {
    PageContainer {
        PageTitle("НАСТРОЙКИ", "Управляй уведомлениями приложения.")
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OrdaLine, RoundedCornerShape(18.dp))
                    .padding(horizontal = 17.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Новости и уведомления", color = Color.White, fontSize = 13.sp)
                        Text("Показывать обновления проекта", color = OrdaMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsChange
                    )
                }
                HorizontalDivider(color = Color(0xFF35332F))
                Text(
                    text = "ORDA RP  •  Версия 1.0",
                    modifier = Modifier.padding(vertical = 13.dp),
                    color = OrdaMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun FeatureScreen(
    title: String,
    eyebrow: String,
    description: String,
    onBack: () -> Unit
) {
    PageContainer {
        TextButton(onClick = onBack) { Text("‹  НАЗАД", color = OrdaBrightGold, fontSize = 11.sp) }
        Spacer(Modifier.height(8.dp))
        PageTitle(eyebrow, "ORDA RP")
        Spacer(Modifier.height(17.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(19.dp),
            colors = CardDefaults.cardColors(containerColor = OrdaPanel)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OrdaLine, RoundedCornerShape(19.dp))
                    .padding(20.dp)
            ) {
                Text(title, color = OrdaBrightGold, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(12.dp))
                Text(description, color = OrdaMuted, fontSize = 13.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(18.dp))
                Text("ПОДРОБНОСТИ СКОРО", color = OrdaGold, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
        }
    }
}

@Composable
private fun ArticleScreen(news: NewsItem, onBack: () -> Unit) {
    PageContainer {
        TextButton(onClick = onBack) { Text("‹  К НОВОСТЯМ", color = OrdaBrightGold, fontSize = 11.sp) }
        Spacer(Modifier.height(8.dp))
        NewsCard(news = news, onClick = onBack)
        Spacer(Modifier.height(18.dp))
        Text(news.date.uppercase(), color = OrdaGold, fontSize = 9.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        Text(news.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(news.description, color = OrdaMuted, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun PageContainer(content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp, vertical = 10.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Text(title, color = OrdaBrightGold, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = OrdaMuted, fontSize = 12.sp, lineHeight = 17.sp)
}

@Composable
private fun BottomNavigationBar(
    selectedPage: LauncherPage,
    onSelect: (LauncherPage) -> Unit
) {
    val tabs = listOf(
        Triple(LauncherPage.HOME, "⌂", "ГЛАВНАЯ"),
        Triple(LauncherPage.SERVERS, "◎", "СЕРВЕРЫ"),
        Triple(LauncherPage.NEWS, "▤", "НОВОСТИ"),
        Triple(LauncherPage.PROFILE, "◉", "ПРОФИЛЬ"),
        Triple(LauncherPage.SETTINGS, "⚙", "НАСТРОЙКИ")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF101113))
            .border(width = 1.dp, color = Color(0xFF28251F))
            .padding(horizontal = 5.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (target, icon, label) ->
            val selected = selectedPage == target
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 48.dp)
                    .clickable { onSelect(target) }
                    .background(if (selected) Color(0xFF2A2418) else Color.Transparent)
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = icon,
                    color = if (selected) OrdaBrightGold else OrdaMuted,
                    fontSize = 17.sp,
                    lineHeight = 20.sp
                )
                Text(
                    text = label,
                    color = if (selected) OrdaBrightGold else OrdaMuted,
                    fontSize = 7.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OrdaDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OrdaPanelLight,
        title = { Text(title, color = OrdaBrightGold, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = { Text(message, color = Color(0xFFE3E0D9), fontSize = 13.sp, lineHeight = 19.sp) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ПОНЯТНО", color = OrdaBrightGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}
