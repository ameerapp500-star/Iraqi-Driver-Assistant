package com.amir.driverassistant

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DriverAssistantApp()
            }
        }
    }
}

data class WarningSign(
    val title: String,
    val severity: String,
    val color: Color,
    val meaning: String,
    val action: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverAssistantApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)
    val goldAccent = Color(0xFFFFC107)

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = goldAccent,
            background = darkBg,
            surface = cardBg,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "مساعد السائق العراقي 🚗",
                            fontWeight = FontWeight.Bold,
                            color = goldAccent
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = cardBg)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = cardBg) {
                    val items = listOf(
                        Pair("الطبلون", Icons.Default.Warning),
                        Pair("الصيانة", Icons.Default.Build),
                        Pair("الطوارئ", Icons.Default.Phone),
                        Pair("خدمات أمير", Icons.Default.Star)
                    )
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(item.second, contentDescription = item.first) },
                            label = { Text(item.first, fontSize = 12.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = darkBg,
                                indicatorColor = goldAccent,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            },
            containerColor = darkBg
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                when (selectedTab) {
                    0 -> DashboardWarningsScreen()
                    1 -> MaintenanceCalculatorScreen()
                    2 -> EmergencyDirectoryScreen()
                    3 -> AmirServicesScreen()
                }
            }
        }
    }
}

@Composable
fun DashboardWarningsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    val signs = remember {
        listOf(
            WarningSign(
                "علامة المحرك (Check Engine)",
                "متوسطة - افحص قريباً",
                Color(0xFFFF9800),
                "وجود خلل في حساسات المحرك، البلكات، النوزلات، أو دبة البيئة بسبب رداءة الوقود.",
                "إذا السيارة طبيعية وما بيها رجة، روح لأقرب فحص كمبيوتر (OBD). إذا تومض بسرعة، وقف السيارة فوراً."
            ),
            WarningSign(
                "علامة حرارة المحرك (Red Thermometer)",
                "خطيرة جداً - توقف فوراً",
                Color(0xFFF44336),
                "ارتفاع حرارة المحرك بشكل خطير بسبب نقص ماء الراديتر، عطل المراوح، أو الواتر بمب.",
                "أطفئ التبريد فوراً، صف السيارة على جهة، ولا تفتح قبق الراديتر والمحرك حار أبداً!"
            ),
            WarningSign(
                "علامة ضغط الدهن (Oil Can)",
                "خطيرة جداً - أطفئ المحرك",
                Color(0xFFF44336),
                "انخفاض حاد بضغط زيت المحرك أو نقص شديد بالدهن.",
                "أطفئ المحرك فوراً لتجنب تجيم المحرك، وافحص مقياس الدهن (الشيش)."
            ),
            WarningSign(
                "علامة البطارية (Battery)",
                "عالية - افحص الدينمو",
                Color(0xFFF44336),
                "خلل في شحن الدينمو (الداينمو) أو قطع في قايش الدينمو.",
                "أطفئ الأجهزة الإضافية وتوجه لأقرب كهربائي قبل ما تطفى السيارة بالطريق."
            ),
            WarningSign(
                "علامة مانع الانزلاق (ABS)",
                "متوسطة - انتبه بالبريك",
                Color(0xFFFF9800),
                "عطل بأحد حساسات الإطارات لنظام منع انغلاق المكابح.",
                "البريك الاعتيادي شغال، بس نظام ABS متوقف. افحص الحساسات عند كهربائي."
            ),
            WarningSign(
                "علامة ضغط الإطارات (TPMS)",
                "بسيطة - افحص الهواء",
                Color(0xFFFFC107),
                "انخفاض ضغط الهواء بأحد الإطارات أو بنشر بطيء.",
                "مر على أقرب بنشرجي وافحص عيار الإطارات الأربعة."
            )
        )
    }

    val filtered = signs.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.meaning.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث عن علامة (مثل: حرارة، محرك، بطارية)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered) { sign ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(sign.color, RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(sign.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(sign.severity, color = sign.color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("السبب: ${sign.meaning}", fontSize = 14.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("التصرف الصحيح: ${sign.action}", fontSize = 14.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun MaintenanceCalculatorScreen() {
    var currentKm by remember { mutableStateOf("") }
    var lastOilChangeKm by remember { mutableStateOf("") }
    var oilInterval by remember { mutableStateOf("5000") }

    val current = currentKm.toIntOrNull() ?: 0
    val last = lastOilChangeKm.toIntOrNull() ?: 0
    val interval = oilInterval.toIntOrNull() ?: 5000
    val nextChange = last + interval
    val remaining = nextChange - current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("حاسبة تبديل دهن المحرك 🛢️", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFC107))

        OutlinedTextField(
            value = currentKm,
            onValueChange = { currentKm = it },
            label = { Text("عداد السيارة الحالي (كم)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lastOilChangeKm,
            onValueChange = { lastOilChangeKm = it },
            label = { Text("قراءة العداد عند آخر تبديل دهن (كم)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = oilInterval,
