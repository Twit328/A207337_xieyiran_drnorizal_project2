package com.example.a207337_xieyiran_drnorizal_project1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a207337_xieyiran_drnorizal_project1.ui.theme.*
import kotlin.math.sqrt

/*
- PROJECT 2 (SDG 4: Quality Education - Language Learning App)
- 7 Screens: Home, Practice (Shake Sensor), Dictionary (Retrofit API),
             Review (Room CRUD), Community (Firebase Firestore), Stats, Profile
*/

object LanguageRoutes {
    const val HOME = "home"             // Screen 1
    const val PRACTICE = "practice"     // Screen 2 (Room Write + Accelerometer Sensor)
    const val DICTIONARY = "dictionary" // Screen 3 (Retrofit + Free Dictionary API)
    const val REVIEW = "review"         // Screen 4 (Room Read/Update/Delete + Share to Cloud)
    const val COMMUNITY = "community"   // Screen 5 (Firebase Firestore Real-time Sync)
    const val STATS = "stats"           // Screen 6 (Study Calculator)
    const val PROFILE = "profile"       // Screen 7 (Student Profile)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LanguageAppTheme {
                LanguageAppLayout()
            }
        }
    }
}

@Composable
fun LanguageAppLayout() {
    val navController = rememberNavController()
    val languageViewModel: LanguageViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // 统一的 Tab 跳转函数，彻底解决从页面内按钮跳转后无法切回 Home 的问题
    val navigateToTab: (String) -> Unit = { route ->
        if (route == LanguageRoutes.HOME) {
            navController.popBackStack(LanguageRoutes.HOME, inclusive = false)
        } else {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            LanguageBottomBar(
                currentRoute = currentRoute,
                onNavigate = navigateToTab
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LanguageRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(LanguageRoutes.HOME) {
                HomeScreen(
                    viewModel = languageViewModel,
                    onGoToPractice = { navigateToTab(LanguageRoutes.PRACTICE) },
                    onGoToStats = { navController.navigate(LanguageRoutes.STATS) },
                    onGoToProfile = { navController.navigate(LanguageRoutes.PROFILE) }
                )
            }
            composable(LanguageRoutes.PRACTICE) {
                PracticeScreen(languageViewModel)
            }
            composable(LanguageRoutes.DICTIONARY) {
                DictionaryScreen(languageViewModel)
            }
            composable(LanguageRoutes.REVIEW) {
                ReviewScreen(
                    viewModel = languageViewModel,
                    onGoToCommunity = { navigateToTab(LanguageRoutes.COMMUNITY) }
                )
            }
            composable(LanguageRoutes.COMMUNITY) {
                CommunityScreen(languageViewModel)
            }
            composable(LanguageRoutes.STATS) {
                StatsCalcScreen(
                    viewModel = languageViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(LanguageRoutes.PROFILE) {
                ProfileScreen(
                    viewModel = languageViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

// 底部导航放 5 个核心高频页面，Stats 和 Profile 从首页一键直达（总共 7 个页面，排版不拥挤）
@Composable
fun LanguageBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(containerColor = CardHighlight) {
        NavigationBarItem(
            selected = currentRoute == LanguageRoutes.HOME,
            onClick = { onNavigate(LanguageRoutes.HOME) },
            icon = { Text("🌍", fontSize = 18.sp) },
            label = { Text("Home", fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == LanguageRoutes.PRACTICE,
            onClick = { onNavigate(LanguageRoutes.PRACTICE) },
            icon = { Text("✍️", fontSize = 18.sp) },
            label = { Text("Practice", fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == LanguageRoutes.DICTIONARY,
            onClick = { onNavigate(LanguageRoutes.DICTIONARY) },
            icon = { Text("📖", fontSize = 18.sp) },
            label = { Text("API Dict", fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == LanguageRoutes.REVIEW,
            onClick = { onNavigate(LanguageRoutes.REVIEW) },
            icon = { Text("📊", fontSize = 18.sp) },
            label = { Text("Review", fontSize = 10.sp) }
        )
        NavigationBarItem(
            selected = currentRoute == LanguageRoutes.COMMUNITY,
            onClick = { onNavigate(LanguageRoutes.COMMUNITY) },
            icon = { Text("☁️", fontSize = 18.sp) },
            label = { Text("Cloud", fontSize = 10.sp) }
        )
    }
}

// ==========================================
// SCREEN 1: Home Menu (入口直达 Practice / Stats / Profile)
// ==========================================
@Composable
fun HomeScreen(
    viewModel: LanguageViewModel,
    onGoToPractice: () -> Unit,
    onGoToStats: () -> Unit,
    onGoToProfile: () -> Unit
) {
    val data = viewModel.languageData
    val animatedProgress by animateFloatAsState(
        targetValue = data.lessonProgress,
        animationSpec = tween(durationMillis = 800),
        label = "lessonProgress"
    )
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 顶部栏：点击头像进入 Screen 7 (Profile)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onGoToProfile() }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardHighlight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👩‍🎓", fontSize = 24.sp)
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = "${data.studentName} ▸",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Rank: ${data.rank} (Tap for Profile)",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥 12",
                    color = StreakFire,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 10.dp)
                )
                Text("💎 4.2k", color = GemBlue, fontWeight = FontWeight.Bold)
            }
        }

        // 学生卡片 + 快捷导航按钮（去 Practice 和 Screen 6 Stats）
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .animateContentSize(tween(300)),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = CardHighlight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "👤  STUDENT PROFILE (SDG 4)",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Matric No: ${data.matricNumber}",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Name: ${data.studentName} / Student",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onGoToPractice,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Practice ✍️",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onGoToStats,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Stats 🧮",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Text(
            "DAILY GOALS",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoalCard(
                modifier = Modifier.weight(1f),
                icon = "🎯",
                title = "15 Min Study",
                reward = "50 💎",
                rewardColor = GemBlue
            )
            GoalCard(
                modifier = Modifier.weight(1f),
                icon = "🏆",
                title = "Pass 1 Quiz",
                reward = "100 ⚡",
                rewardColor = StreakFire
            )
        }

        // UNIT 1 课程进度卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .animateContentSize(tween(300)),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "UNIT 1",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Spanish Basics",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Button(
                        onClick = { isExpanded = !isExpanded },
                        colors = ButtonDefaults.buttonColors(containerColor = CardHighlight),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            if (isExpanded) "Hide 🔼" else "Outline 🔽",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lesson progress", color = TextMuted)
                    Text(
                        "${(animatedProgress * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(DarkBlueBg, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(10.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn(tween(300)) + slideInVertically(animationSpec = tween(300))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .background(CardHighlight, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            "📋 Unit 1 Course Outline",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Lesson 1: Greetings & Intro — Completed ✓", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("• Lesson 2: Numbers & Count — In Progress ⏳", color = AccentOrange, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("• Lesson 3: Common Phrases — Locked 🔒", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = viewModel::resumeLesson,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("RESUME LESSON", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = viewModel::resetProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = CardHighlight)
                ) {
                    Text(
                        "RESET PROGRESS",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: Practice (Room 写入 + 加速度计摇一摇)
// ==========================================
@Composable
fun PracticeScreen(viewModel: LanguageViewModel) {
    val data = viewModel.languageData

    val randomWords = remember {
        listOf(
            "Hola" to "Hello",
            "Gracias" to "Thank you",
            "Amigo" to "Friend",
            "Escuela" to "School",
            "Libro" to "Book",
            "Agua" to "Water"
        )
    }

    // 硬件传感器：摇一摇随机抽词
    ShakeDetector(
        shakeThreshold = 2.0f,
        onShake = {
            val (word, meaning) = randomWords.random()
            viewModel.updateWordInput(word)
            viewModel.updateNoteInput(meaning)
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "✍️ Vocabulary Practice",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Words are permanently saved to your offline Room Database.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(300)),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    "🇪🇸 Practice & Save Word",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "📱 Sensor Active: Shake your phone to generate a random Spanish word!",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = data.wordInput,
                    onValueChange = viewModel::updateWordInput,
                    label = { Text("Word (e.g. Hola)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = TextMuted,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = data.noteInput,
                    onValueChange = viewModel::updateNoteInput,
                    label = { Text("Meaning / Note (e.g. Hello)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = TextMuted,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = viewModel::submitWord,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        "Save to Room Database",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(visible = data.resultMessage.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = CardHighlight)
                    ) {
                        Text(
                            text = data.resultMessage,
                            modifier = Modifier.padding(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: Online Dictionary (Retrofit + Free Dictionary API)
// ==========================================
@Composable
fun DictionaryScreen(viewModel: LanguageViewModel) {
    val data = viewModel.languageData

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "📖 Online Dictionary (REST API)",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Fetch live definitions via Retrofit from Free Dictionary API.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = data.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            label = { Text("Enter an English word (e.g. education, book)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = viewModel::lookupWordOnline,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Search Live API 🌐", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (data.isLoadingApi) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        if (data.apiError != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = data.apiError,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        data.apiResult?.let { entry ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = entry.word.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (!entry.phonetic.isNullOrBlank()) {
                        Text(text = entry.phonetic, color = TextMuted)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    entry.meanings.take(2).forEach { meaning ->
                        Text(
                            text = "[${meaning.partOfSpeech}]",
                            color = AccentOrange,
                            fontWeight = FontWeight.Bold
                        )
                        val firstDef = meaning.definitions.firstOrNull()
                        if (firstDef != null) {
                            Text(
                                text = "• ${firstDef.definition}",
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            if (!firstDef.example.isNullOrBlank()) {
                                Text(
                                    text = "Example: \"${firstDef.example}\"",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                        onClick = viewModel::saveApiWordToRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = CardHighlight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "💾 Save Word to My Room List",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: Review (Room CRUD + 分享到 Firebase 云端)
// ==========================================
@Composable
fun ReviewScreen(
    viewModel: LanguageViewModel,
    onGoToCommunity: () -> Unit
) {
    val data = viewModel.languageData
    val words by viewModel.learnedWords.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "📊 My Vocabulary (Room DB)",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Stored offline on device. Tap 'Share' to sync to Firebase Cloud.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )

        if (data.cloudStatusMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = data.cloudStatusMessage,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = CardHighlight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SAVED IN ROOM", color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "${words.size} Words",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(onClick = onGoToCommunity) {
                    Text("Open Cloud ☁️")
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (words.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    "No words saved yet. Go to Practice or API Dict to add your first word!",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(words, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.word,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (item.isMastered) "⭐ Mastered" else "⏳ Learning",
                                    color = if (item.isMastered) MaterialTheme.colorScheme.primary else AccentOrange,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.meaning,
                                color = TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleMastered(item) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (item.isMastered) "Unmark" else "Master", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { viewModel.shareWordToCloud(item) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Share ☁️", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.deleteWord(item) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: Community Word Bank (Firebase Firestore)
// ==========================================
@Composable
fun CommunityScreen(viewModel: LanguageViewModel) {
    val data = viewModel.languageData

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            "☁️ Community Word Bank",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Real-time shared vocabulary powered by Firebase Firestore (SDG 4).",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (data.communityWords.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    "No shared words in Firestore yet. Go to Review and click 'Share ☁️' on any word!",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(data.communityWords, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.word,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.meaning,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Shared by: ${item.author}",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.likeCommunityWord(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = CardHighlight)
                            ) {
                                Text("👍 ${item.likes}", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: Study Calculator
// ==========================================
@Composable
fun StatsCalcScreen(
    viewModel: LanguageViewModel,
    onBack: () -> Unit
) {
    val data = viewModel.languageData
    val words by viewModel.learnedWords.collectAsState()
    val wordCount = words.size
    val masteredCount = words.count { it.isMastered }

    val earnedXp = wordCount * 50 + masteredCount * 30
    val studyMinutes = wordCount * 5
    val progressPercent = (data.lessonProgress * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Text("← Back to Home")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "🧮 Study Calculator",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Calculated from $wordCount Room word(s) ($masteredCount mastered).",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = CardHighlight)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("TOTAL XP EARNED", color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "$earnedXp XP",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text("Formula: ($wordCount × 50 XP) + ($masteredCount mastered × 30 XP)", color = TextMuted)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoalCard(
                modifier = Modifier.weight(1f),
                icon = "⏱️",
                title = "$studyMinutes Mins",
                reward = "Study Time",
                rewardColor = GemBlue
            )
            GoalCard(
                modifier = Modifier.weight(1f),
                icon = "📈",
                title = "$progressPercent%",
                reward = "Unit Progress",
                rewardColor = StreakFire
            )
        }
    }
}

// ==========================================
// SCREEN 7: Student Profile
// ==========================================
@Composable
fun ProfileScreen(
    viewModel: LanguageViewModel,
    onBack: () -> Unit
) {
    val data = viewModel.languageData
    val words by viewModel.learnedWords.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        OutlinedButton(onClick = onBack) {
            Text("← Back to Home")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "👤 My Profile",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = CardHighlight),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("👩‍🎓", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    data.studentName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text("Rank: ${data.rank}", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Matric No: ${data.matricNumber}", color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    "LEARNING STATISTICS",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("🔥 Daily streak: 12 days", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("💎 Total gems: 4.2k", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("📚 Room words saved: ${words.size}", color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("☁️ Community words live: ${data.communityWords.size}", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun GoalCard(
    modifier: Modifier,
    icon: String,
    title: String,
    reward: String,
    rewardColor: Color
) {
    Card(
        modifier = modifier.animateContentSize(tween(300)),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Reward: $reward",
                color = rewardColor,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ==========================================
// 硬件传感器：加速度计摇一摇 (Accelerometer)
// ==========================================
@Composable
fun ShakeDetector(
    shakeThreshold: Float = 2.0f,
    cooldownMs: Long = 1000L,
    onShake: () -> Unit
) {
    val context = LocalContext.current
    var lastShakeTime by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH

                val currentTime = System.currentTimeMillis()
                if (gForce > shakeThreshold && (currentTime - lastShakeTime) > cooldownMs) {
                    lastShakeTime = currentTime
                    onShake()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
}