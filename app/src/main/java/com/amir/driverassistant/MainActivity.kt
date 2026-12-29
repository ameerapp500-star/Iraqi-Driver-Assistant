package com.amir.driverassistant

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFFFC247)
private val Background = Color(0xFF10151D)
private val SurfaceDark = Color(0xFF1A2330)
private val Muted = Color(0xFFB8C2D1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DriverAssistantApp() }
    }
}

private data class WarningInfo(
    val title: String,
    val level: String,
    val color: Color,
    val meaning: String,
    val action: String
)

private val dailyChallenges = listOf(
    "افحص ضغط الإطارات وهي باردة وفق الملصق الموجود على باب السيارة.",
    "تأكد من عمل أضواء الفرامل والإشارات قبل القيادة.",
    "افحص مستوى زيت المحرك بالطريقة المذكورة في دليل المالك.",
    "تأكد من وجود إطار احتياطي سليم وأدوات تبديل مناسبة.",
    "نظّف الزجاج والمرايا وتأكد من سلامة المسّاحات.",
    "تأكد من ربط أحزمة الأمان لجميع الركاب.",
    "افحص عدم وجود تسرب واضح تحت السيارة قبل الانطلاق.",
    "راجع تاريخ آخر صيانة لفرامل السيارة."
)

private val warningSigns = listOf(
    WarningInfo("ضغط زيت المحرك", "خطر شديد", Color(0xFFFF5252), "قد يكون ضغط الزيت منخفضاً بسبب نقص الزيت أو خلل بمضخة الزيت أو حساس الضغط.", "أوقف السيارة بمكان آمن وأطفئ المحرك فوراً. لا تواصل القيادة قبل فحص السبب."),
    WarningInfo("ارتفاع حرارة المحرك", "خطر شديد", Color(0xFFFF5252), "قد ينتج عن نقص سائل التبريد أو تعطل المروحة أو الثرموستات أو وجود تهريب.", "توقف بأمان وأطفئ المحرك واتركه يبرد. لا تفتح غطاء الرديتر وهو حار."),
    WarningInfo("تحذير الفرامل", "خطر شديد", Color(0xFFFF5252), "قد يشير إلى انخفاض سائل الفرامل أو بقاء فرامل اليد مرفوعة أو خلل بنظام الفرامل.", "إذا بقي التحذير بعد تحرير فرامل اليد، توقف ولا تقد السيارة قبل فحصها."),
    WarningInfo("لمبة البطارية", "عالٍ", Color(0xFFFF7043), "خلل محتمل في نظام الشحن أو الدينمو أو السير أو التوصيلات.", "خفف الأحمال الكهربائية وتوجه إلى مكان آمن للصيانة. قد تتوقف السيارة بعد نفاد الشحن."),
    WarningInfo("Check Engine", "متوسط إلى عالٍ", Color(0xFFFFB74D), "خلل مسجل في المحرك أو الانبعاثات أو أحد الحساسات.", "افحص السيارة بجهاز OBD2. إذا كانت اللمبة تومض أو المحرك يهتز، توقف بأمان."),
    WarningInfo("ABS", "متوسط", Color(0xFFFFB74D), "قد يكون هناك خلل بنظام منع انغلاق المكابح.", "قد يتأثر نظام ABS؛ اترك مسافة أكبر وتجنب السرعة وافحص النظام."),
    WarningInfo("مانع الانزلاق", "متوسط", Color(0xFFFFB74D), "قد يكون النظام يعمل بسبب انزلاق أو يوجد خلل بالحساسات.", "خفف السرعة وتأكد من حالة الطريق والإطارات، وافحصه إذا بقي التحذير."),
    WarningInfo("ضغط الإطارات TPMS", "متوسط", Color(0xFFFFB74D), "ضغط أحد الإطارات منخفض أو يوجد خلل بحساس الضغط.", "افحص ضغط الإطارات وهي باردة وفق ملصق السيارة، وتأكد من عدم وجود ثقب."),
    WarningInfo("وسادة هوائية Airbag", "عالٍ", Color(0xFFFF7043), "خلل محتمل في نظام الوسائد الهوائية أو شدادات الأحزمة.", "افحص النظام لدى فني مختص؛ قد لا تعمل الوسائد كما ينبغي عند الحادث."),
    WarningInfo("حزام الأمان", "تنبيه", Color(0xFFFFD54F), "السائق أو أحد الركاب لا يستخدم الحزام أو يوجد شيء على المقعد.", "اربط أحزمة جميع الركاب قبل التحرك."),
    WarningInfo("الوقود منخفض", "تنبيه", Color(0xFFFFD54F), "مستوى الوقود وصل إلى الاحتياطي.", "خطط للتزود بالوقود ولا تعتمد على المسافة التقديرية وحدها."),
    WarningInfo("حرارة ناقل الحركة", "عالٍ", Color(0xFFFF7043), "قد ترتفع حرارة ناقل الحركة بسبب حمل زائد أو نقص/تدهور الزيت أو خلل.", "توقف بمكان آمن واتبع دليل السيارة. اطلب فحصاً إذا استمر التحذير."),
    WarningInfo("فلتر جسيمات الديزل DPF", "متوسط", Color(0xFFFFB74D), "قد يحتاج الفلتر إلى دورة تنظيف أو يوجد خلل بالنظام.", "راجع دليل السيارة ولا تنفذ تجديداً قسرياً دون معرفة الإجراء الصحيح."),
    WarningInfo("المفتاح غير موجود", "تنبيه", Color(0xFFFFD54F), "السيارة لا تتعرف على المفتاح الذكي أو بطاريته ضعيفة.", "قرّب المفتاح من زر التشغيل أو استخدم موضع الطوارئ المذكور في دليل السيارة.")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverAssistantApp() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1850)
        showSplash = false
    }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            secondary = Color(0xFF55C6B0),
            background = Background,
            surface = SurfaceDark,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 8 })
        ) {
            DarbakSplash()
        }
        if (!showSplash) DarbakMainContent()
    }
}

@Composable
private fun DarbakSplash() {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF10151D), Color(0xFF1B2B3D), Color(0xFF10151D))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Box(
                Modifier.size(112.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFFFFD77A), Color(0xFFB77B20))),
                        RoundedCornerShape(34.dp)
                    )
                    .border(1.dp, Color(0xFFFFE7AF), RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Color(0xFF17202B), modifier = Modifier.size(64.dp))
            }
            Text("دربك", color = Gold, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text("طريقك أأمن… وكل مشوار محسوب", color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { Box(Modifier.size(6.dp).background(Gold, RoundedCornerShape(50))) }
            }
        }
        Text(
            "مساعدك الذكي على الطريق",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 34.dp),
            color = Muted, fontSize = 11.sp, letterSpacing = 1.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DarbakMainContent() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("الرئيسية", "الصيانة", "الحاسبات", "الطوارئ", "السفر")
    val icons = listOf(Icons.Default.Home, Icons.Default.Build, Icons.Default.Calculate, Icons.Default.Phone, Icons.Default.DirectionsCar)

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.size(38.dp).background(
                                Brush.linearGradient(listOf(Color(0xFFFFD77A), Color(0xFFB77B20))),
                                RoundedCornerShape(12.dp)
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Background, modifier = Modifier.size(23.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text("دربك", color = Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("مساعد السائق العراقي", color = Muted, fontSize = 10.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF151E29), tonalElevation = 0.dp) {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icons[index], contentDescription = label, modifier = Modifier.size(21.dp)) },
                        label = { Text(label, fontSize = 10.sp, fontWeight = if (tab == index) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors()
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomeScreen(onOpenWarnings = { tab = 0 }, onOpenMaintenance = { tab = 1 }, onOpenEmergency = { tab = 3 })
                1 -> MaintenanceScreen()
                2 -> CalculatorsScreen()
                3 -> EmergencyScreen()
                else -> TripScreen()
            }
        }
    }
}

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10151D), Color(0xFF131D29)))).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
        if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = Muted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(onOpenWarnings: () -> Unit, onOpenMaintenance: () -> Unit, onOpenEmergency: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("driver_assistant", 0) }
    var query by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf<WarningInfo?>(null) }
    var showVehicleDialog by rememberSaveable { mutableStateOf(false) }
    var carMake by rememberSaveable { mutableStateOf(prefs.getString("car_make", "") ?: "") }
    var carModel by rememberSaveable { mutableStateOf(prefs.getString("car_model", "") ?: "") }
    var carYear by rememberSaveable { mutableStateOf(prefs.getString("car_year", "") ?: "") }
    var carPlate by rememberSaveable { mutableStateOf(prefs.getString("car_plate", "") ?: "") }
    val filtered = warningSigns.filter { it.title.contains(query, true) || it.meaning.contains(query, true) }
    val hasVehicle = carMake.isNotBlank() || carModel.isNotBlank() || carYear.isNotBlank()
    val vehicleSummary = listOf(carMake, carModel, carYear).filter { it.isNotBlank() }.joinToString(" ")
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val challengeKey = "${Calendar.getInstance().get(Calendar.YEAR)}-$dayOfYear"
    var challengeDone by rememberSaveable(challengeKey) { mutableStateOf(prefs.getBoolean("challenge_done_$challengeKey", false)) }
    var challengePoints by rememberSaveable { mutableIntStateOf(prefs.getInt("challenge_points", 0)) }
    val dailyChallenge = dailyChallenges[dayOfYear % dailyChallenges.size]

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF304B62), Color(0xFF1D2B3B), Color(0xFF202A36))
                        ),
                        RoundedCornerShape(26.dp)
                    )
                    .border(1.dp, Color(0xFF526B7E).copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(14.dp)
                        .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("DRIVE SMART  •  IRAQ", color = Color(0xFFFFD77A), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Column(Modifier.fillMaxWidth().padding(start = 18.dp, top = 58.dp, end = 18.dp, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("كل مشوار إله درب…\nوخلي دربك آمن", color = Color.White, fontSize = 25.sp, lineHeight = 32.sp, fontWeight = FontWeight.Black)
                    Text("معلومات سيارتك، صيانتها، ومساعدتك وقت الحاجة — كلها بمكان واحد.", color = Color(0xFFD3DEE8), fontSize = 13.sp, lineHeight = 20.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenMaintenance,
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Build, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("صيانة سيارتي", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenEmergency,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Default.Phone, null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مساعدة الطريق", color = Color.White)
                        }
                    }
                }
                Icon(
                    Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.07f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 8.dp).size(100.dp)
                )
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (hasVehicle) "سيارتي 🚘" else "أضف سيارتك 🚘", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (hasVehicle) vehicleSummary else "احفظ نوع سيارتك حتى تكون بياناتها جاهزة عند الحاجة.", color = Color.White, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showVehicleDialog = true }) { Text(if (hasVehicle) "تعديل البيانات" else "إضافة سيارة") }
                        if (hasVehicle) {
                            Button(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "بطاقة سيارتي - دربك")
                                        putExtra(Intent.EXTRA_TEXT, "🚘 بطاقة سيارتي من تطبيق دربك\nالسيارة: $vehicleSummary\nرقم اللوحة: ${carPlate.ifBlank { "غير مضاف" }}\n#دربك #مساعد_السائق")
                                    }
                                    context.startActivity(Intent.createChooser(share, "مشاركة بطاقة السيارة"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
                            ) { Text("مشاركة البطاقة") }
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF263B35)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("تحدي دربك اليوم 🎯", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Text("$challengePoints نقطة", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(dailyChallenge, color = Color.White, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                prefs.edit().putBoolean("challenge_done_$challengeKey", true)
                                    .putInt("challenge_points", challengePoints + 10).apply()
                                challengePoints += 10
                                challengeDone = true
                            },
                            enabled = !challengeDone,
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
                        ) { Text(if (challengeDone) "أكملت التحدي ✓" else "أنجزت التحدي +10") }
                        OutlinedButton(onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "🎯 تحدي دربك اليوم:\n$dailyChallenge\nخلّينا نسوق بأمان. #دربك")
                            }
                            context.startActivity(Intent.createChooser(share, "مشاركة تحدي اليوم"))
                        }) { Text("شارك التحدي") }
                    }
                    Text("النقاط تُحفظ على جهازك، والتحدي يتجدد يومياً.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item { SectionTitle("دليل علامات الطبلون", "ابحث عن العلامة واعرف شنو تسوي") }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("مثلاً: حرارة، زيت، بطارية...") },
                leadingIcon = { Icon(Icons.Default.Warning, null) }, singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        items(filtered) { sign ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                onClick = { selected = sign }
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(sign.color, RoundedCornerShape(50)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(sign.title, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(sign.level, color = sign.color, fontSize = 12.sp)
                    }
                    Text("التفاصيل ←", color = Gold, fontSize = 12.sp)
                }
            }
        }
        if (filtered.isEmpty()) item { Text("ما لكيت علامة بهالاسم. جرّب كلمة ثانية.", color = Muted) }
        item {
            Text("تنبيه: ألوان ومعاني العلامات قد تختلف حسب نوع السيارة وسنتها. دليل المالك والفحص الفني هما المرجع.", color = Muted, fontSize = 11.sp)
        }
    }

    if (showVehicleDialog) {
        AlertDialog(
            onDismissRequest = { showVehicleDialog = false },
            containerColor = SurfaceDark,
            title = { Text("بيانات سيارتي", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(carMake, { carMake = it }, label = { Text("الشركة (مثلاً Toyota)") }, singleLine = true)
                    OutlinedTextField(carModel, { carModel = it }, label = { Text("الموديل (مثلاً Camry)") }, singleLine = true)
                    OutlinedTextField(carYear, { carYear = it.filter(Char::isDigit).take(4) }, label = { Text("سنة الصنع") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(carPlate, { carPlate = it }, label = { Text("رقم اللوحة (اختياري)") }, singleLine = true)
                    Text("تبقى البيانات محفوظة على هذا الجهاز فقط، ورقم اللوحة اختياري.", color = Muted, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.edit().putString("car_make", carMake.trim()).putString("car_model", carModel.trim())
                        .putString("car_year", carYear.trim()).putString("car_plate", carPlate.trim()).apply()
                    showVehicleDialog = false
                }) { Text("حفظ", color = Gold) }
            },
            dismissButton = { TextButton(onClick = { showVehicleDialog = false }) { Text("إلغاء", color = Muted) } }
        )
    }

    selected?.let { sign ->
        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = SurfaceDark,
            title = { Text(sign.title, color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(sign.level, color = sign.color, fontWeight = FontWeight.Bold)
                    Text("شنو معناها؟\n${sign.meaning}", color = Color.White)
                    Text("شنو تسوي؟\n${sign.action}", color = Color.White)
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("فهمت", color = Gold) } }
        )
    }
}

@Composable
private fun MaintenanceScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("driver_assistant", 0) }
    var currentKm by rememberSaveable { mutableStateOf(prefs.getString("current_km", "") ?: "") }
    var lastKm by rememberSaveable { mutableStateOf(prefs.getString("last_oil_km", "") ?: "") }
    var interval by rememberSaveable { mutableStateOf(prefs.getString("oil_interval", "5000") ?: "5000") }
    var saved by rememberSaveable { mutableStateOf(false) }
    val current = currentKm.toIntOrNull()
    val last = lastKm.toIntOrNull()
    val every = interval.toIntOrNull()
    val valid = current != null && last != null && every != null && current >= 0 && last >= 0 && every > 0 && current >= last
    val next = if (valid) last!! + every!! else null
    val remaining = if (valid) next!! - current!! else null

    PageColumn {
        SectionTitle("دفتر صيانة سيارتك 🛠️", "تابع موعد تبديل الزيت ولا تعتمد على التخمين")
        OutlinedTextField(currentKm, { currentKm = it.filter(Char::isDigit); saved = false }, Modifier.fillMaxWidth(), label = { Text("عداد السيارة الحالي (كم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        OutlinedTextField(lastKm, { lastKm = it.filter(Char::isDigit); saved = false }, Modifier.fillMaxWidth(), label = { Text("العداد عند آخر تبديل زيت (كم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        OutlinedTextField(interval, { interval = it.filter(Char::isDigit); saved = false }, Modifier.fillMaxWidth(), label = { Text("فترة التبديل حسب دليل السيارة (كم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        if (valid) {
            Card(colors = CardDefaults.cardColors(containerColor = if (remaining!! <= 0) Color(0xFF512D2D) else Color(0xFF1D403B)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (remaining!! <= 0) "موعد التبديل وصل أو تجاوزته" else "موعد التبديل القادم", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${next} كم", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    Text(if (remaining!! <= 0) "متجاوز بمقدار ${-remaining} كم" else "باقي ${remaining} كم", color = Color.White)
                }
            }
        } else {
            Text("أدخل أرقاماً صحيحة، وتأكد أن العداد الحالي لا يقل عن قراءة آخر تبديل.", color = Muted, fontSize = 12.sp)
        }
        Button(
            onClick = {
                prefs.edit().putString("current_km", currentKm).putString("last_oil_km", lastKm).putString("oil_interval", interval).apply()
                saved = true
            },
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
        ) { Text("حفظ بيانات الصيانة", fontWeight = FontWeight.Bold) }
        if (saved) Text("تم حفظ بياناتك على هذا الجهاز ✓", color = Color(0xFF66D19E))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("مهم", color = Gold, fontWeight = FontWeight.Bold)
                Text("فترة تبديل الزيت تختلف حسب نوع المحرك والزيت وظروف القيادة. اعتمد توصية الشركة المصنعة، وغيّر الفترة أعلاه وفق دليل سيارتك.", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun CalculatorsScreen() {
    var distance by rememberSaveable { mutableStateOf("") }
    var litres by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    val km = distance.toDoubleOrNull()
    val fuel = litres.toDoubleOrNull()
    val unitPrice = price.toDoubleOrNull()
    val valid = km != null && fuel != null && unitPrice != null && km > 0 && fuel > 0 && unitPrice >= 0
    val consumption = if (valid) km!! / fuel!! * 100 else null
    val cost = if (valid) fuel!! * unitPrice!! else null

    PageColumn {
        SectionTitle("حاسبة صرفية البنزين ⛽", "احسب استهلاك سيارتك وتكلفة التعبئة")
        OutlinedTextField(distance, { distance = it }, Modifier.fillMaxWidth(), label = { Text("المسافة المقطوعة (كم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        OutlinedTextField(litres, { litres = it }, Modifier.fillMaxWidth(), label = { Text("كمية الوقود المستهلكة (لتر)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        OutlinedTextField(price, { price = it }, Modifier.fillMaxWidth(), label = { Text("سعر اللتر بالدينار العراقي") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        if (valid) {
            ResultCard("معدل الاستهلاك", String.format("%.1f لتر / 100 كم", consumption), "كلما قل الرقم غالباً كانت الصرفية أفضل، مع مراعاة نوع السيارة والظروف.")
            ResultCard("تكلفة الوقود", String.format("%,.0f د.ع", cost), "تكلفة الوقود المستخدم في المسافة المدخلة.")
        } else {
            Text("أدخل المسافة واللترات والسعر بأرقام صحيحة حتى تظهر النتيجة.", color = Muted, fontSize = 12.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("طريقة أدق للقياس", color = Gold, fontWeight = FontWeight.Bold)
                Text("املأ الخزان، صفّر عداد الرحلة، ثم قد السيارة بشكل طبيعي وأعد التعبئة. سجّل المسافة واللترات المضافة للحصول على تقدير عملي.", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ResultCard(title: String, value: String, note: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1D403B)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text(note, color = Color.White, fontSize = 11.sp)
        }
    }
}

private data class EmergencyContact(val name: String, val number: String, val note: String)

@Composable
private fun EmergencyScreen() {
    val context = LocalContext.current
    var roadIssue by rememberSaveable { mutableStateOf("") }
    val contacts = listOf(
        EmergencyContact("الشرطة", "104", "للحالات الأمنية والبلاغات"),
        EmergencyContact("الإسعاف", "122", "للحالات الطبية الطارئة"),
        EmergencyContact("الدفاع المدني", "115", "للحريق والإنقاذ")
    )
    PageColumn {
        SectionTitle("مساعدة على الطريق ☎️", "اتصل بالجهة المناسبة عند الحاجة")
        contacts.forEach { contact ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(contact.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(contact.note, color = Muted, fontSize = 12.sp)
                        Text(contact.number, color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.number}"))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
                    ) { Icon(Icons.Default.Phone, null); Spacer(Modifier.width(5.dp)); Text("اتصال") }
                }
            }
        }
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=ميكانيكي+قريب+مني"))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF315C79))
        ) { Icon(Icons.Default.Map, null); Spacer(Modifier.width(8.dp)); Text("ابحث عن ورشة قريبة") }
        Divider(color = SurfaceDark)
        SectionTitle("شارك تنبيهاً عن الطريق", "أنشئ رسالة جاهزة وأرسلها للمجموعات أو أصدقائك")
        OutlinedTextField(
            value = roadIssue, onValueChange = { roadIssue = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("اكتب وصف الحالة: حفرة، إغلاق، عطل...") }, minLines = 2
        )
        Button(
            onClick = {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "تنبيه طريق")
                    putExtra(Intent.EXTRA_TEXT, "⚠️ تنبيه طريق من دربك\n$roadIssue\nيرجى التأكد من الحالة قبل إعادة النشر. #دربك")
                }
                context.startActivity(Intent.createChooser(share, "مشاركة تنبيه الطريق"))
            },
            enabled = roadIssue.isNotBlank(), modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
        ) { Text("مشاركة التنبيه") }
        Text("المشاركة ترسل النص عبر التطبيقات الموجودة على جهازك؛ لا يوجد حالياً بث مباشر أو خريطة بلاغات مجتمعية داخل التطبيق.", color = Muted, fontSize = 11.sp)
        Text("ملاحظة: الأرقام أعلاه معلومات إرشادية؛ تحقق من توفرها وتحديثها في محافظتك. في الخطر المباشر استخدم رقم الطوارئ الرسمي المحلي.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun TripScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("driver_assistant", 0) }
    val tasks = listOf(
        "فحص ضغط الإطارات والإطار الاحتياطي",
        "فحص زيت المحرك وسائل التبريد",
        "التأكد من عمل الأضواء والإشارات",
        "فحص الفرامل ومسّاحات الزجاج",
        "شحن الهاتف وتجهيز كابل الشحن",
        "حمل رخصة القيادة وأوراق السيارة",
        "تجهيز ماء للشرب وحقيبة إسعافات أولية",
        "التأكد من الوقود قبل الانطلاق"
    )
    val checked = remember { mutableStateListOf<Boolean>().apply {
        tasks.indices.forEach { index -> add(prefs.getBoolean("trip_check_$index", false)) }
    } }
    val done = checked.count { it }
    PageColumn {
        SectionTitle("قائمة فحص قبل السفر 🧳", "علّم على كل خطوة بعد التأكد منها")
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF24364A)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("جاهزية الرحلة", color = Color.White, fontWeight = FontWeight.Bold)
                Text("$done من ${tasks.size} مكتمل", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
                LinearProgressIndicator(progress = done.toFloat() / tasks.size, modifier = Modifier.fillMaxWidth(), color = Gold, trackColor = SurfaceDark)
            }
        }
        tasks.forEachIndexed { index, task ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(13.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked[index], onCheckedChange = {
                        checked[index] = it
                        prefs.edit().putBoolean("trip_check_$index", it).apply()
                    }, colors = CheckboxDefaults.colors(checkedColor = Gold))
                    Text(task, color = if (checked[index]) Muted else Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                }
            }
        }
        OutlinedButton(onClick = {
            for (i in checked.indices) {
                checked[i] = false
                prefs.edit().putBoolean("trip_check_$i", false).apply()
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("إعادة ضبط القائمة")
        }
        Text("هذه القائمة تذكيرية ولا تغني عن الفحص الفني، خصوصاً قبل السفر لمسافات طويلة.", color = Muted, fontSize = 11.sp)
    }
}
