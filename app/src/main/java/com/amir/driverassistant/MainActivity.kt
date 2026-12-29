package com.amir.driverassistant

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.graphics.BitmapFactory
import java.io.File
import java.util.Locale

private val Ink = Color(0xFF07111E)
private val Deep = Color(0xFF0C1B2B)
private val Panel = Color(0xFF13263A)
private val Panel2 = Color(0xFF1A3047)
private val Cyan = Color(0xFF36D6E7)
private val Mint = Color(0xFF59E0B7)
private val Amber = Color(0xFFFFC45C)
private val Soft = Color(0xFFB8C8D8)
private val Danger = Color(0xFFFF626D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 17, 30)
        window.navigationBarColor = android.graphics.Color.rgb(7, 17, 30)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DarbakApp()
            }
        }
    }
}

private data class Warning(
    val name: String,
    val symbol: String,
    val color: Color,
    val level: String,
    val meaning: String,
    val causes: String,
    val action: String,
    val category: String
)

private val warnings = listOf(
    Warning("ضغط زيت المحرك", "🛢️", Danger, "خطر شديد", "انخفاض ضغط زيت المحرك، وليس مجرد تذكير بتبديل الزيت.", "نقص الزيت، تهريب، مضخة الزيت، أو خلل حساس الضغط.", "أوقف السيارة بمكان آمن وأطفئ المحرك فوراً. لا تعاود تشغيله قبل فحص الضغط ومستوى الزيت.", "المحرك"),
    Warning("ارتفاع حرارة المحرك", "🌡️", Danger, "خطر شديد", "حرارة سائل التبريد أعلى من الحد الطبيعي.", "نقص سائل التبريد، مروحة، ثرموستات، رديتر أو مضخة الماء.", "توقف بأمان وأطفئ المحرك واتركه يبرد. لا تفتح غطاء الرديتر وهو حار.", "المحرك"),
    Warning("تحذير الفرامل", "⭕", Danger, "خطر شديد", "قد يشير إلى فرامل اليد أو انخفاض سائل الفرامل أو خلل بالنظام.", "فرامل اليد مرفوعة، نقص سائل الفرامل، تهريب أو خلل هيدروليكي.", "إذا بقي التحذير بعد تحرير فرامل اليد، توقف ولا تقد السيارة حتى يفحصها فني.", "الفرامل"),
    Warning("لمبة البطارية", "🔋", Danger, "عالٍ", "خلل محتمل في نظام شحن البطارية.", "الدينمو، السير، البطارية أو التوصيلات الكهربائية.", "خفف الأحمال الكهربائية وتوجه إلى مكان آمن للصيانة؛ قد تتوقف السيارة بعد نفاد الشحن.", "الكهرباء"),
    Warning("فحص المحرك", "⚙️", Amber, "متوسط إلى عالٍ", "سجل كمبيوتر السيارة خللاً بالمحرك أو الانبعاثات.", "حساسات، إشعال، وقود أو نظام الانبعاثات.", "افحص السيارة بجهاز OBD2. إذا كانت اللمبة تومض أو المحرك يهتز، توقف بأمان.", "المحرك"),
    Warning("نظام ABS", "ABS", Amber, "متوسط", "قد يكون نظام منع انغلاق المكابح لا يعمل بصورة صحيحة.", "حساس سرعة عجلة، أسلاك أو وحدة ABS.", "قد يتأثر ABS عند الفرملة القوية. خفف السرعة واترك مسافة أكبر وافحص النظام.", "الفرامل"),
    Warning("مانع الانزلاق", "🚘", Amber, "متوسط", "قد يكون النظام يتدخل بسبب انزلاق أو يوجد خلل إذا بقي الضوء ثابتاً.", "طريق زلق، حساس عجلة أو خلل بنظام الثبات.", "خفف السرعة. راجع دليل السيارة إذا بقي الضوء ثابتاً بعد استقرار الطريق.", "السلامة"),
    Warning("ضغط الإطارات TPMS", "🛞", Amber, "متوسط", "ضغط أحد الإطارات منخفض أو يوجد خلل بحساس الضغط.", "ثقب، تغير حرارة الجو أو حساس تالف.", "افحص ضغط الإطارات وهي باردة وفق ملصق باب السيارة وتأكد من عدم وجود ثقب.", "الإطارات"),
    Warning("الوسادة الهوائية", "🎈", Danger, "عالٍ", "قد لا تعمل الوسائد الهوائية أو شدادات الأحزمة كما ينبغي.", "حساس تصادم، توصيلات أو وحدة SRS.", "افحص النظام لدى فني مختص بأقرب وقت. لا تعبث بتوصيلات الوسائد الهوائية.", "السلامة"),
    Warning("الوقود منخفض", "⛽", Amber, "تنبيه", "وصل الوقود إلى مستوى الاحتياطي.", "انخفاض مستوى الوقود أو خلل عوامة القياس.", "خطط للتزود بالوقود ولا تعتمد على المسافة التقديرية وحدها.", "المحرك"),
    Warning("حرارة ناقل الحركة", "⚙️", Danger, "عالٍ", "حرارة ناقل الحركة أعلى من المجال الطبيعي.", "حمل زائد، نقص زيت القير أو خلل تبريد.", "توقف بمكان آمن واتبع دليل السيارة. اطلب فحصاً إذا استمر التحذير.", "ناقل الحركة"),
    Warning("فلتر جسيمات الديزل", "♨️", Amber, "متوسط", "قد يحتاج فلتر DPF إلى دورة تنظيف أو يوجد خلل بالنظام.", "تراكم السخام أو حساس ضغط/حرارة.", "راجع دليل السيارة ولا تنفذ تجديداً قسرياً دون معرفة الإجراء الصحيح.", "المحرك"),
    Warning("حزام الأمان", "🧍", Amber, "تنبيه", "أحد الركاب لا يستخدم حزام الأمان أو يوجد حمل على المقعد.", "حزام غير مربوط أو حساس المقعد.", "اربط أحزمة جميع الركاب قبل التحرك.", "السلامة"),
    Warning("المفتاح غير موجود", "🔑", Amber, "تنبيه", "السيارة لا تتعرف على المفتاح الذكي.", "بطارية المفتاح ضعيفة أو المفتاح خارج نطاق الاستقبال.", "قرّب المفتاح من زر التشغيل أو استخدم موضع الطوارئ المذكور بدليل السيارة.", "الكهرباء")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DarbakApp() {
    var splash by rememberSaveable { mutableStateOf(true) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedWarning by remember { mutableStateOf<Warning?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(4700); splash = false }
    BackHandler(enabled = !splash && (drawerState.isOpen || selectedWarning != null || tab != 0)) {
        scope.launch {
            when {
                drawerState.isOpen -> drawerState.close()
                selectedWarning != null -> selectedWarning = null
                else -> tab = 0
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan, secondary = Mint, background = Ink, surface = Panel,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        AnimatedVisibility(visible = splash, enter = fadeIn(), exit = fadeOut()) { SplashScreen() }
        if (!splash) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = true,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Deep,
                        drawerContentColor = Color.White,
                        modifier = Modifier.width(310.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                BrandMark(54)
                                Column {
                                    Text("دربك", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                                    Text("مساعدك الذكي على الطريق", color = Mint, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("القائمة الرئيسية", color = Soft, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        NavigationDrawerItem(
                            label = { Text("اكتشف دربك", fontWeight = FontWeight.Bold) },
                            selected = tab == 5,
                            onClick = { tab = 5; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.Explore, null) },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = Color(0xFF16445A),
                                selectedIconColor = Mint, selectedTextColor = Color.White,
                                unselectedIconColor = Cyan, unselectedTextColor = Soft
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("الرئيسية") }, selected = tab == 0,
                            onClick = { tab = 0; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.Home, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("دلّيني – خدمات قريبة") }, selected = tab == 6,
                            onClick = { tab = 6; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.Place, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("موسوعة علامات الطبلون") }, selected = tab == 1,
                            onClick = { tab = 1; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.Warning, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("التشخيص بالصور والصوت") }, selected = tab == 2,
                            onClick = { tab = 2; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.Mic, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("كراج سيارتي") }, selected = tab == 3,
                            onClick = { tab = 3; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.DirectionsCar, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        NavigationDrawerItem(
                            label = { Text("المزيد والاختبارات") }, selected = tab == 4,
                            onClick = { tab = 4; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.GridView, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(color = Panel2, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
                        NavigationDrawerItem(
                            label = { Text("رجوع للرئيسية") }, selected = false,
                            onClick = { tab = 0; selectedWarning = null; scope.launch { drawerState.close() } },
                            icon = { Icon(Icons.Default.ArrowBack, null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Spacer(Modifier.weight(1f))
                        Text("دربك • مساعد السائق العراقي", color = Soft, fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(18.dp))
                    }
                }
            ) {
                Scaffold(
                    containerColor = Ink,
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "فتح القائمة", tint = Cyan)
                                }
                            },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    BrandMark(36)
                                    Column {
                                        Text("دربك", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                        Text("مساعدك على الطريق", color = Soft, fontSize = 10.sp)
                                    }
                                }
                            },
                            actions = {
                                if (tab != 0 || selectedWarning != null) {
                                    IconButton(onClick = { selectedWarning = null; tab = 0 }) {
                                        Icon(Icons.Default.ArrowBack, "رجوع", tint = Mint)
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
                        )
                    }
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding)) {
                        when {
                            selectedWarning != null -> WarningDetails(selectedWarning!!) { selectedWarning = null }
                            tab == 0 -> HomeScreen(
                                onWarnings = { tab = 1 },
                                onDiagnosis = { tab = 2 },
                                onGarage = { tab = 3 },
                                onMore = { tab = 4 },
                                onGuide = { tab = 6 },
                                onDiscover = { tab = 5 }
                            )
                            tab == 1 -> WarningLibrary { selectedWarning = it }
                            tab == 2 -> DiagnosisScreen()
                            tab == 3 -> GarageScreen()
                            tab == 4 -> MoreScreen(onOpenWarnings = { tab = 1 }, onOpenQuiz = { tab = 4 })
                            tab == 5 -> DiscoverDarbakScreen(
                                onHome = { tab = 0 }, onWarnings = { tab = 1 },
                                onDiagnosis = { tab = 2 }, onGarage = { tab = 3 },
                                onGuide = { tab = 6 }
                            )
                            else -> GuideMeScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandMark(size: Int) {
    Image(
        painter = painterResource(id = R.drawable.darbak_mark),
        contentDescription = "شعار دربك",
        modifier = Modifier.size(size.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun SplashScreen() {
    val reveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 4300, easing = LinearEasing),
        label = "cinematic-logo-reveal"
    )
    val glow = rememberInfiniteTransition(label = "logo-glow")
    val pulse by glow.animateFloat(
        initialValue = 0.72f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "logo-pulse"
    )
    val titleAlpha = ((reveal - 0.58f) / 0.42f).coerceIn(0f, 1f)
    Box(
        Modifier.fillMaxSize().background(Color(0xFF020306)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxWidth().height(238.dp).padding(horizontal = 8.dp)) {
            val sx = size.width / 320f
            val sy = size.height / 210f
            scale(sx, sy, pivot = Offset.Zero) {
                val t = reveal.coerceIn(0f, 1f)
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF17212B).copy(alpha = .82f), Color(0xFF05070B), Color.Black),
                        center = Offset(160f, 103f), radius = 190f
                    ),
                    size = androidx.compose.ui.geometry.Size(320f, 210f)
                )
                val electric = Path().apply {
                    moveTo(-12f, 132f); lineTo(17f, 121f); lineTo(31f, 126f)
                    lineTo(43f, 111f); lineTo(57f, 115f); lineTo(70f, 96f)
                    lineTo(86f, 101f); lineTo(98f, 88f)
                }
                val electricRight = Path().apply {
                    moveTo(224f, 102f); lineTo(244f, 89f); lineTo(258f, 97f)
                    lineTo(273f, 77f); lineTo(286f, 84f); lineTo(303f, 63f); lineTo(332f, 72f)
                }
                val boltAlpha = (.18f + .82f * t) * pulse
                listOf(electric, electricRight).forEach { path ->
                    drawPath(path, Color(0xFF79CFFF).copy(alpha = boltAlpha * .16f), style = Stroke(12f, cap = StrokeCap.Round))
                    drawPath(path, Color(0xFF8EDBFF).copy(alpha = boltAlpha * .55f), style = Stroke(4f, cap = StrokeCap.Round))
                    drawPath(path, Color.White.copy(alpha = boltAlpha), style = Stroke(1.25f, cap = StrokeCap.Round))
                }
                // Precision gear ring behind the car.
                val gearCenter = Offset(93f, 105f)
                for (i in 0 until 12) {
                    val a = Math.toRadians((i * 30).toDouble())
                    val x1 = gearCenter.x + kotlin.math.cos(a).toFloat() * 39f
                    val y1 = gearCenter.y + kotlin.math.sin(a).toFloat() * 39f
                    val x2 = gearCenter.x + kotlin.math.cos(a).toFloat() * 49f
                    val y2 = gearCenter.y + kotlin.math.sin(a).toFloat() * 49f
                    drawLine(Color(0xFFD8E0E8).copy(alpha = .72f * t), Offset(x1,y1), Offset(x2,y2), 5f, cap = StrokeCap.Square)
                }
                drawCircle(Color(0xFFB7C4D2).copy(alpha = .12f * t), 43f, gearCenter, style = Stroke(3.5f))
                drawCircle(Color(0xFFFFC66E).copy(alpha = .75f * t), 35f, gearCenter, style = Stroke(1.5f))
                // Car outline with a premium brushed-metal highlight.
                val car = Path().apply {
                    moveTo(39f, 126f); lineTo(49f, 105f); quadraticTo(53f, 96f, 66f, 94f)
                    lineTo(102f, 90f); lineTo(123f, 69f); quadraticTo(129f, 62f, 141f, 62f)
                    lineTo(178f, 62f); quadraticTo(189f, 62f, 196f, 72f)
                    lineTo(212f, 92f); lineTo(244f, 96f); quadraticTo(257f, 98f, 264f, 111f)
                    lineTo(272f, 126f); lineTo(272f, 137f); lineTo(249f, 137f)
                    quadraticTo(244f, 119f, 229f, 119f; quadraticTo(213f, 119f, 208f, 137f)
                    lineTo(101f, 137f); quadraticTo(96f, 119f, 80f, 119f)
                    quadraticTo(64f, 119f, 59f, 137f); lineTo(39f, 137f); close()
                }
                drawPath(car, Color(0xFFB6C5D3).copy(alpha = .22f * t), style = Stroke(11f, cap = StrokeCap.Round))
                drawPath(car, Brush.linearGradient(listOf(Color(0xFF6D7B89), Color.White, Color(0xFFFFD18A), Color(0xFF8797A7))), style = Stroke(3.2f * t, cap = StrokeCap.Round))
                val window = Path().apply {
                    moveTo(112f, 91f); lineTo(129f, 72f); quadraticTo(132f, 69f, 141f, 69f)
                    lineTo(176f, 69f); quadraticTo(184f, 69f, 190f, 78f); lineTo(200f, 92f); close()
                }
                drawPath(window, Color(0xFFB6D7E8).copy(alpha = .22f * t), style = Stroke(2f, cap = StrokeCap.Round))
                drawCircle(Color(0xFF080B10), 12f, Offset(80f, 137f))
                drawCircle(Color(0xFF080B10), 12f, Offset(229f, 137f))
                drawCircle(Color(0xFFDCE5ED).copy(alpha = t), 8f, Offset(80f, 137f), style = Stroke(2f))
                drawCircle(Color(0xFFDCE5ED).copy(alpha = t), 8f, Offset(229f, 137f), style = Stroke(2f))
                // Circuit traces extending from the rear of the car.
                for (i in 0..2) {
                    val y = 77f + i * 13f
                    val circuit = Path().apply {
                        moveTo(207f, y); lineTo(242f, y); lineTo(254f, y - 7f); lineTo(286f, y - 7f)
                    }
                    drawPath(circuit, Color(0xFFFFCB7A).copy(alpha = .78f * t), style = Stroke(1.5f, cap = StrokeCap.Round))
                    drawCircle(Color.White.copy(alpha = t), 2.3f, Offset(288f, y - 7f))
                }
                // Traveling spark across the center line.
                val sparkX = -25f + 370f * t
                drawLine(Color.White.copy(alpha = .85f * pulse), Offset(sparkX, 154f), Offset(sparkX + 34f, 154f), 1.5f)
            }
        }
        Column(
            Modifier.align(Alignment.Center).padding(top = 214.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                "دربك",
                color = Color(0xFFF4F6F8),
                fontSize = 39.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha; scaleX = .88f + .12f * titleAlpha; scaleY = .88f + .12f * titleAlpha }
            )
            Text(
                "مساعد السائق العراقي",
                color = Color(0xFFFFC978),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha }
            )
            Text(
                "رفيقك على الطريق",
                color = Color(0xFF8997A6),
                fontSize = 11.sp,
                modifier = Modifier.graphicsLayer { alpha = titleAlpha }
            )
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Soft, fontSize = 12.sp)
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color = Cyan, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(color.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(25.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = Soft, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = Soft)
        }
    }
}

@Composable
private fun HomeScreen(onWarnings: () -> Unit, onDiagnosis: () -> Unit, onGarage: () -> Unit, onMore: () -> Unit, onGuide: () -> Unit, onDiscover: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("darbak", Context.MODE_PRIVATE) }
    val car = remember { mutableStateOf(prefs.getString("car_name", "") ?: "") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF17415A), Color(0xFF102438), Panel))).padding(20.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("هلا بيك بدربك 👋", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("كل ما تحتاجه لسيارتك… بمكان واحد", color = Soft, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = onWarnings, label = { Text("علامات الطبلون") }, leadingIcon = { Icon(Icons.Default.Warning, null) })
                            AssistChip(onClick = onDiagnosis, label = { Text("افحص عطل") }, leadingIcon = { Icon(Icons.Default.Bolt, null) })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.DirectionsCar, null, tint = Mint)
                            Text(if (car.value.isBlank()) "أضف سيارتك حتى ترتب صيانتها" else "سيارتك: " + car.value, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item { PageTitle("شنو تحتاج اليوم؟", "خدمات دربك السريعة") }
        item { FeatureCard("تشخيص بالصور والصوت", "صوّر العلامة أو سجّل صوت السيارة", Icons.Default.Mic, Mint, onDiagnosis) }
        item { FeatureCard("موسوعة علامات الطبلون", "صور ورموز ومعنى كل تحذير وطريقة التصرف", Icons.Default.Warning, Amber, onWarnings) }
        item { FeatureCard("كراج سيارتي", "بيانات السيارة والصيانة والتذكيرات", Icons.Default.DirectionsCar, Cyan, onGarage) }
        item { FeatureCard("دلّيني", "شرطة، مستشفى، بنچرجي، وقود وورش قريبة", Icons.Default.Place, Mint, onGuide) }
        item { FeatureCard("عن دربك", "تعرف على فكرة التطبيق وحدود خدماته", Icons.Default.Explore, Cyan, onDiscover) }
        item { FeatureCard("مساعد الطريق", "الطوارئ، فحص قبل السفر، وإرشادات السلامة", Icons.Default.Route, Mint, onMore) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF10283A)), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نصيحة دربك", color = Mint, fontWeight = FontWeight.Bold)
                    Text("إذا ظهرت لمبة الزيت الحمراء أو ارتفعت حرارة المحرك، توقف بمكان آمن وأطفئ المحرك. لا تكمل القيادة.", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun WarningLibrary(onSelect: (Warning) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("الكل") }
    val categories = listOf("الكل", "المحرك", "الفرامل", "الكهرباء", "الإطارات", "السلامة", "ناقل الحركة")
    val filtered = warnings.filter {
        (category == "الكل" || it.category == category) &&
            (it.name.contains(query, true) || it.meaning.contains(query, true) || it.category.contains(query, true))
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        PageTitle("موسوعة علامات الطبلون", "اختار الرمز حتى تشوف معناه وأسبابه والتصرف الصحيح")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("ابحث عن علامة…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            categories.forEach { item ->
                FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filtered) { warning ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(warning) },
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(17.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(54.dp).clip(RoundedCornerShape(15.dp)).background(warning.color.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                            Text(warning.symbol, color = warning.color, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(warning.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(warning.level, color = warning.color, fontSize = 11.sp)
                            Text(warning.category, color = Soft, fontSize = 10.sp)
                        }
                        Icon(Icons.Default.ChevronLeft, null, tint = Soft)
                    }
                }
            }
            if (filtered.isEmpty()) item { Text("ما لكيت علامة بهالبحث.", color = Soft, modifier = Modifier.padding(20.dp)) }
        }
    }
}

@Composable
private fun WarningDetails(warning: Warning, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, null); Text("رجوع للموسوعة") }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(warning.symbol, fontSize = 58.sp, color = warning.color)
                Text(warning.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Surface(color = warning.color.copy(alpha = .15f), shape = CircleShape) {
                    Text(warning.level, color = warning.color, modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp), fontWeight = FontWeight.Bold)
                }
            }
        }
        InfoBlock("شنو معناها؟", warning.meaning, Icons.Default.Info, Cyan)
        InfoBlock("الأسباب المحتملة", warning.causes, Icons.Default.Search, Amber)
        InfoBlock("شنو تسوي؟", warning.action, Icons.Default.HealthAndSafety, if (warning.level.contains("شديد") || warning.level.contains("عالٍ")) Danger else Mint)
        Text("ملاحظة: شكل الرمز ومكانه يختلف حسب الشركة والموديل. راجع دليل سيارتك، وهذه المعلومات إرشادية وليست بديلاً عن الفحص الفني.", color = Soft, fontSize = 11.sp)
    }
}

@Composable
private fun InfoBlock(title: String, body: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = tint)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = tint, fontWeight = FontWeight.Bold)
                Text(body, color = Color.White, fontSize = 13.sp, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun DiagnosisScreen() {
    val context = LocalContext.current
    var recording by remember { mutableStateOf(false) }
    var audioPath by remember { mutableStateOf<String?>(null) }
    var seconds by remember { mutableIntStateOf(0) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var photoNote by remember { mutableStateOf("") }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var status by remember { mutableStateOf("اختار صورة أو سجّل صوت حتى تبدأ") }
    var permissionGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permissionGranted = it }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selectedUri = it; if (it != null) status = "تم اختيار الصورة. قارن الرمز بموسوعة الطبلون." }

    fun startRecording() {
        try {
            val file = File(context.cacheDir, "darbak-audio-" + System.currentTimeMillis() + ".m4a")
            val media = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setAudioEncodingBitRate(96000)
            media.setAudioSamplingRate(44100)
            media.setOutputFile(file.absolutePath)
            media.prepare()
            media.start()
            recorder = media
            audioPath = file.absolutePath
            seconds = 0
            recording = true
            status = "جاري تسجيل الصوت… خَلّي الهاتف بعيد عن الأجزاء المتحركة والحارة."
        } catch (e: Exception) {
            status = "تعذر بدء التسجيل. تأكد من صلاحية المايكروفون."
            recording = false
        }
    }

    fun stopRecording() {
        try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            recording = false
            status = "انحفظ التسجيل. تگدر تسمعه أو تحفظ ملاحظاتك."
        } catch (e: Exception) {
            recorder?.release()
            recorder = null
            recording = false
            status = "التسجيل قصير أو لم يكتمل. جرّب مرة ثانية."
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            kotlinx.coroutines.delay(1000)
            seconds++
            if (seconds >= 30) stopRecording()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        PageTitle("مركز التشخيص", "صورة للعلامة أو تسجيل لصوت السيارة")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.CameraAlt, null, tint = Cyan, modifier = Modifier.size(25.dp))
                    Text("تشخيص بالصورة", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Text("صوّر لمبة الطبلون أو اختار صورة من المعرض. إذا الرمز واضح، افتح الموسوعة وابحث عن اسمه.", color = Soft, fontSize = 12.sp, lineHeight = 18.sp)
                Button(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text("اختيار صورة من المعرض")
                }
                selectedUri?.let { uri ->
                    Text("تم اختيار صورة بنجاح: " + (uri.lastPathSegment ?: "صورة"), color = Mint, fontSize = 11.sp)
                    val preview = remember(uri) {
                        try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } }
                        catch (_: Exception) { null }
                    }
                    preview?.let { bitmap ->
                        Image(bitmap.asImageBitmap(), contentDescription = "صورة علامة التحذير", modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                    }
                }
                OutlinedTextField(value = photoNote, onValueChange = { photoNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات عن العلامة (اختياري)") })
                Text("حالياً لا يوجد محرك ذكاء اصطناعي متصل لتحليل الصورة تلقائياً؛ لا نعرض نتيجة وهمية. استخدم الموسوعة للتأكد من الرمز.", color = Amber, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.GraphicEq, null, tint = Mint, modifier = Modifier.size(25.dp))
                    Text("تسجيل صوت السيارة", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Text("سجّل صوت المحرك أو الطقطقة أو الصفير أو الفرامل أو المكيف. الحد الأقصى 30 ثانية.", color = Soft, fontSize = 12.sp, lineHeight = 18.sp)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0B1A29)).padding(18.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (recording) Icons.Default.FiberManualRecord else Icons.Default.Mic, null, tint = if (recording) Danger else Mint, modifier = Modifier.size(40.dp))
                        Text(if (recording) "جاري التسجيل • " + seconds + " ثانية" else "جاهز للتسجيل", color = Color.White, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            repeat(15) { i -> Box(Modifier.width(4.dp).height((8 + ((i * 7 + seconds * 3) % 25)).dp).clip(CircleShape).background(if (recording) Mint else Cyan.copy(alpha = .45f))) }
                        }
                    }
                }
                Button(
                    onClick = {
                        if (recording) stopRecording()
                        else if (permissionGranted) startRecording()
                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (recording) Danger else Mint, contentColor = Ink)
                ) {
                    Icon(if (recording) Icons.Default.Stop else Icons.Default.Mic, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (recording) "إيقاف التسجيل" else "ابدأ تسجيل الصوت")
                }
                if (audioPath != null && !recording) {
                    OutlinedButton(onClick = {
                        try {
                            val player = MediaPlayer()
                            audioPath?.let { player.setDataSource(it) }
                            player.setOnCompletionListener { it.release() }
                            player.prepare()
                            player.start()
                        } catch (_: Exception) { status = "تعذر تشغيل التسجيل." }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.PlayArrow, null); Text("استمع إلى التسجيل")
                    }
                }
                Text(status, color = Mint, fontSize = 11.sp)
                OutlinedTextField(value = photoNote, onValueChange = { photoNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("شنو نوع الصوت؟ (مثلاً: طقطقة عند التشغيل)") })
                Text("التسجيل يحفظ مؤقتاً على الجهاز. التطبيق لا يملك حالياً نموذجاً صوتياً مدرّباً؛ لا يمكنه تحديد القطعة التالفة من الصوت وحده.", color = Amber, fontSize = 11.sp, lineHeight = 17.sp)
                Text("إذا ظهر صوت قوي مفاجئ أو تحذير زيت/حرارة أو مشكلة بالفرامل، توقف بمكان آمن واطلب فحصاً مختصاً.", color = Danger, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun GarageScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("darbak", Context.MODE_PRIVATE) }
    var car by rememberSaveable { mutableStateOf(prefs.getString("car_name", "") ?: "") }
    var year by rememberSaveable { mutableStateOf(prefs.getString("car_year", "") ?: "") }
    var currentKm by rememberSaveable { mutableStateOf(prefs.getString("current_km", "") ?: "") }
    var lastOil by rememberSaveable { mutableStateOf(prefs.getString("last_oil", "") ?: "") }
    var interval by rememberSaveable { mutableStateOf(prefs.getString("oil_interval", "5000") ?: "5000") }
    val remaining = (lastOil.toIntOrNull() ?: 0) + (interval.toIntOrNull() ?: 5000) - (currentKm.toIntOrNull() ?: 0)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("كراج سيارتي", "بياناتك وسجل الصيانة يبقون على جهازك")
        OutlinedTextField(value = car, onValueChange = { car = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الشركة والموديل") }, placeholder = { Text("مثلاً: تويوتا كامري") })
        OutlinedTextField(value = year, onValueChange = { year = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سنة الصنع") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(value = currentKm, onValueChange = { currentKm = it }, modifier = Modifier.fillMaxWidth(), label = { Text("عداد السيارة الحالي (كم)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Divider(color = Panel2)
        Text("تذكير زيت المحرك", color = Mint, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = lastOil, onValueChange = { lastOil = it }, modifier = Modifier.fillMaxWidth(), label = { Text("قراءة العداد عند آخر تبديل") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(value = interval, onValueChange = { interval = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الفاصل المقترح بالكيلومتر") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (remaining >= 0) "المتبقي للتبديل: " + remaining + " كم" else "تجاوز موعد التبديل بمقدار " + (-remaining) + " كم", color = if (remaining >= 0) Mint else Danger, fontWeight = FontWeight.Bold)
                Text("اتبع مواصفات الزيت وفترة التبديل المحددة من الشركة المصنعة لسيارتك.", color = Soft, fontSize = 11.sp)
            }
        }
        Button(onClick = {
            prefs.edit().putString("car_name", car).putString("car_year", year).putString("current_km", currentKm).putString("last_oil", lastOil).putString("oil_interval", interval).apply()
        }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp)); Text("حفظ بيانات السيارة") }
        Text("البيانات محفوظة محلياً على هذا الهاتف، ولا يتم رفعها إلى خادم.", color = Soft, fontSize = 11.sp)
    }
}


@Composable
private fun DiscoverDarbakScreen(
    onHome: () -> Unit, onWarnings: () -> Unit, onDiagnosis: () -> Unit,
    onGarage: () -> Unit, onGuide: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF0B4058), Color(0xFF102438), Color(0xFF13263A))))
                    .padding(22.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandMark(94)
                    Text("عن تطبيق دربك", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text(
                        "مساعد رقمي للسائق العراقي يجمع معلومات السيارة وأدوات السلامة وخدمات الطريق في مكان واحد.",
                        color = Soft, fontSize = 13.sp, lineHeight = 21.sp, textAlign = TextAlign.Center
                    )
                }
            }
        }
        PageTitle("فكرة دربك", "خلّينا مشوارك أوضح وأكثر أماناً")
        Card(colors = CardDefaults.cardColors(containerColor = Deep), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Route, null, tint = Mint, modifier = Modifier.size(25.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("من الاستعداد إلى الوصول", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("يساعدك دربك على فهم إشارات لوحة القيادة، الاحتفاظ ببيانات سيارتك، الوصول إلى الخدمات القريبة، والاستعداد قبل السفر.", color = Soft, fontSize = 12.sp, lineHeight = 19.sp)
            }
        }
        PageTitle("شلون تستخدمه؟", "ثلاث خطوات بسيطة")
        listOf(
            Triple("١", "اختار الخدمة", "من القائمة الجانبية افتح القسم الذي تحتاجه."),
            Triple("٢", "راجع المعلومات", "اقرأ الإرشادات والتنبيهات قبل اتخاذ القرار."),
            Triple("٣", "تحرك بأمان", "استخدم الخرائط للخدمات القريبة ولا تهمل فحص المختص.")
        ).forEach { step ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF16445A)), contentAlignment = Alignment.Center) {
                        Text(step.first, color = Mint, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(step.second, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(step.third, color = Soft, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
        PageTitle("أقسام التطبيق", "انتقل مباشرة إلى القسم الذي تحتاجه")
        FeatureCard("دلّيني", "البحث عن الوقود والطوارئ والورش والمتاجر", Icons.Default.Place, Mint, onGuide)
        FeatureCard("علامات الطبلون", "معاني التحذيرات والتصرف المناسب", Icons.Default.Warning, Amber, onWarnings)
        FeatureCard("التشخيص", "احتفظ بصورة أو تسجيل صوت للمراجعة", Icons.Default.Mic, Cyan, onDiagnosis)
        FeatureCard("كراج سيارتي", "بيانات السيارة وتذكير الصيانة", Icons.Default.DirectionsCar, Mint, onGarage)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2516)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("معلومة مهمة", color = Amber, fontWeight = FontWeight.Bold)
                Text("دربك لا يشخّص الأعطال آلياً من الصور أو الأصوات حالياً، ونتائج الخرائط تعتمد على بيانات Google Maps المتاحة. عند وجود خطر مباشر، توقف بأمان واطلب المساعدة المختصة.", color = Soft, fontSize = 11.sp, lineHeight = 18.sp)
            }
        }
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Home, null); Spacer(Modifier.width(8.dp)); Text("العودة إلى الرئيسية")
        }
    }
}

private data class RoadService(val title: String, val query: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)

@Composable
private fun GuideMeScreen() {
    val context = LocalContext.current
    val services = listOf(
        RoadService("مركز شرطة قريب", "police station near me", "للوصول إلى مراكز الشرطة القريبة", Icons.Default.LocalPolice, Cyan),
        RoadService("إطفاء ودفاع مدني", "civil defense fire station near me", "للطوارئ والحوادث والحرائق", Icons.Default.FireTruck, Danger),
        RoadService("مستشفى وطوارئ", "hospital emergency near me", "اعثر على أقرب مستشفى أو طوارئ", Icons.Default.LocalHospital, Danger),
        RoadService("محطة وقود", "محطات تعبئة وقود سيارات بنزين petrol gas station fuel station", "محطات البنزين والوقود فقط", Icons.Default.LocalGasStation, Amber),
        RoadService("بنچرجي وتصليح إطارات", "محلات بنچرجي تصليح إطارات سيارات tire repair tyre shop", "للبنچر وتبديل الإطارات فقط", Icons.Default.Build, Mint),
        RoadService("قطع غيار وكماليات", "محل كماليات سيارات اكسسوارات سيارات car accessories store auto accessories shop", "محلات كماليات وإكسسوارات السيارات فقط", Icons.Default.CarRepair, Cyan),
        RoadService("ميكانيكي وكهربائي سيارات", "car mechanic auto electrician near me", "ورش الصيانة والكهرباء", Icons.Default.Handyman, Mint),
        RoadService("صيدلية قريبة", "pharmacy near me", "للوصول إلى الصيدليات القريبة", Icons.Default.LocalPharmacy, Amber)
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("دلّيني", "اختار الخدمة حتى نفتح نتائج الأماكن القريبة منك على الخريطة")
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF12354A)), shape = RoundedCornerShape(20.dp)) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.MyLocation, null, tint = Mint, modifier = Modifier.size(30.dp))
                Column(Modifier.weight(1f)) {
                    Text("حسب موقعك الحالي", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("تأكد من تشغيل الموقع GPS والإنترنت حتى تعرض الخرائط الأماكن الأقرب.", color = Soft, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        services.forEach { service ->
            FeatureCard(service.title, service.subtitle, service.icon, service.color) {
                val encoded = Uri.encode(service.query)
                val mapUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded")
                val mapIntent = Intent(Intent.ACTION_VIEW, mapUri).setPackage("com.google.android.apps.maps")
                try {
                    context.startActivity(mapIntent)
                } catch (_: Exception) {
                    try { context.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) }
                    catch (_: Exception) { android.widget.Toast.makeText(context, "تعذر فتح الخرائط. تأكد من توفر تطبيق خرائط.", android.widget.Toast.LENGTH_LONG).show() }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("ملاحظة مهمة عن الأسعار والطوارئ", color = Amber, fontWeight = FontWeight.Bold)
                Text("أسعار الوقود أو توفر القطع قد لا تظهر في الخرائط، لذلك لا نعرض أسعاراً غير مؤكدة. في الحالات الخطرة اتصل بالطوارئ المحلية مباشرة ولا تعتمد على التطبيق وحده.", color = Soft, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun MoreScreen(onOpenWarnings: () -> Unit, onOpenQuiz: () -> Unit) {
    val context = LocalContext.current
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var checked by rememberSaveable { mutableStateOf(false) }
    val emergencyNumbers = listOf("الإسعاف" to "122", "الشرطة" to "104", "الدفاع المدني" to "115")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle("المزيد من دربك", "معلومات وأدوات تساعدك بالطريق")
        FeatureCard("اختبر معلوماتك المرورية", "سؤال سريع عن السلامة", Icons.Default.Quiz, Amber) { checked = false; answer = -1 }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("تحدي السلامة", color = Amber, fontWeight = FontWeight.Bold)
                Text("إذا أضاءت لمبة ضغط الزيت الحمراء أثناء القيادة، شنو التصرف الصحيح؟", color = Color.White, fontWeight = FontWeight.SemiBold)
                listOf("أزيد سرعة السيارة", "أتوقف بأمان وأطفئ المحرك", "أكمل إلى البيت").forEachIndexed { index, option ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (answer == index) Panel2 else Deep).clickable { answer = index; checked = false }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = answer == index, onClick = { answer = index; checked = false })
                        Text(option, color = Color.White, fontSize = 13.sp)
                    }
                }
                Button(onClick = { checked = true }, enabled = answer >= 0, modifier = Modifier.fillMaxWidth()) { Text("تحقق من الإجابة") }
                if (checked) Text(if (answer == 1) "إجابة صحيحة! سلامتك أولاً." else "مو صحيح. لمبة ضغط الزيت الحمراء تستوجب التوقف وإطفاء المحرك.", color = if (answer == 1) Mint else Danger, fontWeight = FontWeight.Bold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("أرقام الطوارئ في العراق", color = Cyan, fontWeight = FontWeight.Bold)
                emergencyNumbers.forEach { pair ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(pair.first, color = Color.White, modifier = Modifier.weight(1f))
                        Text(pair.second, color = Mint, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + pair.second))
                            context.startActivity(intent)
                        }) { Icon(Icons.Default.Call, null, tint = Mint) }
                    }
                }
                Text("تحقق من الأرقام المحلية قبل الاعتماد عليها في الطوارئ.", color = Soft, fontSize = 10.sp)
            }
        }
        FeatureCard("موسوعة علامات الطبلون", "ارجع لكل الرموز والتفاصيل", Icons.Default.Warning, Amber, onOpenWarnings)
        FeatureCard("قائمة فحص قبل السفر", "الإطارات، السوائل، الأنوار، والفرامل", Icons.Default.Checklist, Mint) {
            android.widget.Toast.makeText(context, "افحص الإطارات والسوائل والأنوار والفرامل وأحزمة الأمان قبل السفر.", android.widget.Toast.LENGTH_LONG).show()
        }
        FeatureCard("اسأل دربك بالصوت", "إملاء السؤال باستخدام التعرف على الكلام", Icons.Default.Mic, Cyan) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-IQ")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "احچي سؤالك عن السيارة")
            }
            try { context.startActivity(intent) } catch (_: Exception) {
                android.widget.Toast.makeText(context, "خدمة التعرف على الكلام غير متوفرة على هذا الجهاز.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
}
