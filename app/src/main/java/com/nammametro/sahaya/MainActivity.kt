package com.nammametro.sahaya

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.util.Locale

private val DeepPurple = Color(0xFF4A235A)
private val DarkPurple = Color(0xFF330B43)
private val MetroGreen = Color(0xFF2E7D32)
private val MetroYellow = Color(0xFFFFD600)
private val AlertOrange = Color(0xFFE65100)
private val HighlightYellow = Color(0xFFFFEB3B)
private val SurfacePink = Color(0xFFFFF7FB)
private val Ink = Color(0xFF1E1A1E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NammaMetroSahayaApp() }
    }
}

@Composable
fun NammaMetroSahayaApp() {
    MaterialTheme {
        Surface(color = SurfacePink, modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()
            val context = LocalContext.current
            val repository = remember { MetroRepository.get(context) }
            var userLang by remember { mutableStateOf(context.getLanguage()) }
            val stations by repository.stations.collectAsState(initial = emptyList())

            NavHost(navController = navController, startDestination = "landing") {
                composable("landing") {
                    LandingScreen(
                        onLangSelected = { lang ->
                            userLang = lang
                        },
                        onContinue = {
                            navController.navigate("home") { popUpTo("landing") { inclusive = true } }
                        }
                    )
                }
                composable("home") {
                    HomeScreen(repository, userLang) { route ->
                        navController.navigate("summary/${Uri.encode(route.toWireString())}")
                    }
                }
                composable(
                    route = "summary/{route}",
                    arguments = listOf(navArgument("route") { type = NavType.StringType })
                ) { entry ->
                    val routeWire = entry.arguments?.getString("route") ?: ""
                    val route = remember(stations, routeWire) {
                        if (stations.isNotEmpty()) {
                            RoutePlan.fromWireString(Uri.decode(routeWire), stations)
                        } else null
                    }

                    if (route != null) {
                        RouteSummaryScreen(
                            route = route,
                            stations = stations,
                            userLang = userLang,
                            onStart = { navController.navigate("guide/${Uri.encode(route.toWireString())}") }
                        )
                    } else {
                        LoadingState()
                    }
                }
                composable(
                    route = "guide/{route}",
                    arguments = listOf(navArgument("route") { type = NavType.StringType })
                ) { entry ->
                    val routeWire = entry.arguments?.getString("route") ?: ""
                    val route = remember(stations, routeWire) {
                        if (stations.isNotEmpty()) {
                            RoutePlan.fromWireString(Uri.decode(routeWire), stations)
                        } else null
                    }

                    if (route != null) {
                        GuideScreen(route, userLang) {
                            navController.navigate("arrival/${Uri.encode(route.toWireString())}")
                        }
                    } else {
                        LoadingState()
                    }
                }
                composable(
                    route = "arrival/{route}",
                    arguments = listOf(navArgument("route") { type = NavType.StringType })
                ) { entry ->
                    val routeWire = entry.arguments?.getString("route") ?: ""
                    val route = remember(stations, routeWire) {
                        if (stations.isNotEmpty()) {
                            RoutePlan.fromWireString(Uri.decode(routeWire), stations)
                        } else null
                    }

                    if (route != null) {
                        ArrivalScreen(
                            route = route,
                            destinationStation = stations.find { it.id == route.destinationId },
                            userLang = userLang,
                            onHome = {
                                navController.navigate("home") { popUpTo("home") { inclusive = true } }
                            }
                        )
                    } else {
                        LoadingState()
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = DeepPurple)
    }
}

@Composable
private fun LandingScreen(onLangSelected: (String) -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onContinue()
    }

    Column(
        modifier = Modifier.fillMaxSize().background(SurfacePink),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header()
        Column(
            modifier = Modifier.weight(1f).padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "ಭಾಷೆ ಆಯ್ಕೆಮಾಡಿ / Choose Language",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LanguageCard("ಕನ್ನಡ", Modifier.weight(1f)) {
                    context.saveLanguage("kn")
                    onLangSelected("kn")
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                LanguageCard("English", Modifier.weight(1f)) {
                    context.saveLanguage("en")
                    onLangSelected("en")
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
        }
        MetroIllustration()
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth().height(92.dp).background(DeepPurple).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(56.dp).border(3.dp, Color.White, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(16.dp))
        Text("Namma-Metro Sahaya", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LanguageCard(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.height(180.dp)
            .border(3.dp, Ink, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = DarkPurple, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MetroIllustration() {
    Canvas(Modifier.fillMaxWidth().height(190.dp).background(Color.White)) {
        drawRect(Color(0xFFE9E0E6), topLeft = Offset(0f, size.height * .58f), size = size.copy(height = size.height * .18f))
        drawRect(DeepPurple, topLeft = Offset(size.width * .12f, size.height * .38f), size = size.copy(width = size.width * .76f, height = size.height * .22f))
        drawRect(MetroGreen, topLeft = Offset(size.width * .16f, size.height * .43f), size = size.copy(width = size.width * .68f, height = size.height * .07f))
        repeat(4) { drawCircle(Color.White, 16f, Offset(size.width * (.26f + it * .15f), size.height * .51f)) }
        repeat(3) {
            val x = size.width * (.08f + it * .42f)
            drawRect(Color(0xFF7B4B2A), topLeft = Offset(x, size.height * .37f), size = androidx.compose.ui.geometry.Size(10f, 58f))
            drawCircle(MetroGreen, 34f, Offset(x + 5f, size.height * .31f))
        }
    }
}

@Composable
private fun HomeScreen(repository: MetroRepository, userLang: String, onRouteReady: (RoutePlan) -> Unit) {
    val context = LocalContext.current
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val scope = rememberCoroutineScope()
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsState()
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(if (userLang == "kn") "ನಿಮ್ಮ ಪ್ರಯಾಣ" else "Your Journey", color = DarkPurple, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        StationPicker(
            icon = "📍",
            label = if (userLang == "kn") "ನಿಮ್ಮ ನಿಲ್ದಾಣ" else "Your Station",
            query = state.sourceQuery,
            suggestions = state.sourceSuggestions,
            userLang = userLang,
            onQuery = viewModel::updateSourceQuery,
            onSelect = viewModel::selectSource
        )
        StationPicker(
            icon = "📌",
            label = if (userLang == "kn") "ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?" else "Where to go?",
            query = state.destinationQuery,
            suggestions = state.destinationSuggestions,
            userLang = userLang,
            onQuery = viewModel::updateDestinationQuery,
            onSelect = viewModel::selectDestination
        )
        ActionButton(if (userLang == "kn") "ಹತ್ತಿರದ ನಿಲ್ದಾಣ ಹುಡುಕಿ" else "Find Nearest", DeepPurple) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) viewModel.selectNearest(location.latitude, location.longitude)
                    else error = if (userLang == "kn") "ಸ್ಥಳ ಲಭ್ಯವಿಲ್ಲ" else "Location not available yet."
                }
            } else {
                error = if (userLang == "kn") "ಅನುಮತಿ ಅಗತ್ಯವಿದೆ" else "Location permission is needed."
            }
        }
        error?.let { Text(it, color = AlertOrange, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.weight(1f))
        ActionButton(if (userLang == "kn") "ದಾರಿ ತೋರಿಸಿ" else "Find Route", MetroGreen) {
            val source = state.source
            val destination = state.destination
            if (source == null || destination == null) {
                error = if (userLang == "kn") "ಎರಡೂ ನಿಲ್ದಾಣಗಳನ್ನು ಆರಿಸಿ" else "Select both stations."
            } else {
                scope.launch { onRouteReady(repository.buildRoute(source.id, destination.id)) }
            }
        }
    }
}

@Composable
private fun StationPicker(
    icon: String,
    label: String,
    query: String,
    suggestions: List<StationEntity>,
    userLang: String,
    onQuery: (String) -> Unit,
    onSelect: (StationEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            label = { Text("$icon  $label", fontSize = 20.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier.fillMaxWidth().height(76.dp)
        )
        LazyColumn(modifier = Modifier.height(132.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(suggestions) { station ->
                val name = if (userLang == "kn") station.nameKn else station.nameEn
                Text(
                    name,
                    modifier = Modifier.fillMaxWidth()
                        .height(40.dp)
                        .border(2.dp, DeepPurple, RoundedCornerShape(8.dp))
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .clickable { onSelect(station) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RouteSummaryScreen(route: RoutePlan, stations: List<StationEntity>, userLang: String, onStart: () -> Unit) {
    var showTokenHelp by remember { mutableStateOf(false) }

    if (showTokenHelp) {
        TokenHelpDialog(userLang) { showTokenHelp = false }
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(if (userLang == "kn") "ಪ್ರಯಾಣ ಯೋಜನೆ" else "Route Plan", color = DarkPurple, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SummaryTile("₹${route.fare}", if (userLang == "kn") "ದರ" else "Fare", MetroGreen, Modifier.weight(1f))
            SummaryTile("${route.durationMinutes} min", if (userLang == "kn") "ಸಮಯ" else "Time", DeepPurple, Modifier.weight(1f))
        }
        if (route.interchanges.isNotEmpty()) {
            val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
                initialValue = .96f,
                targetValue = 1.03f,
                animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "scale"
            )
            val interchangeText = route.interchanges.joinToString("\n") { interchangeId ->
                interchangeInstruction(interchangeId, route, stations, userLang)
            }
            Text(
                interchangeText,
                modifier = Modifier.fillMaxWidth().scale(pulse).background(AlertOrange, RoundedCornerShape(8.dp)).padding(18.dp),
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }
        RouteGraphic(route, stations, userLang)
        Button(
            onClick = { showTokenHelp = true },
            modifier = Modifier.height(56.dp).fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = HighlightYellow, contentColor = Ink),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(if (userLang == "kn") "ಟೋಕನ್ ಹೇಗೆ?" else "Token Help", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        ActionButton(if (userLang == "kn") "ಪ್ರಯಾಣ ಪ್ರಾರಂಭಿಸಿ" else "Start Guided Journey", MetroGreen, onClick = onStart)
    }
}

@Composable
private fun TokenHelpDialog(userLang: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (userLang == "kn") "ಟೋಕನ್ ಬಳಸುವುದು ಹೇಗೆ" else "How to use Token") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (userLang == "kn") "1. ಕೌಂಟರ್‌ನಲ್ಲಿ ಅಥವಾ ಆ್ಯಪ್‌ನಲ್ಲಿ ಟೋಕನ್/ಕ್ಯೂಆರ್ ಕೋಡ್ ಪಡೆಯಿರಿ." else "1. Get a token or QR code at the counter or app.")
                Text(if (userLang == "kn") "2. ಪ್ರವೇಶ ಗೇಟ್‌ನ ಸೆನ್ಸಾರ್ ಮೇಲೆ ಟ್ಯಾಪ್ ಮಾಡಿ." else "2. Tap the token on the entry gate sensor.")
                Text(if (userLang == "kn") "3. ಪ್ರಯಾಣದ ಕೊನೆಯಲ್ಲಿ ನಿರ್ಗಮನ ಗೇಟ್‌ನ ರಂಧ್ರಕ್ಕೆ ಟೋಕನ್ ಹಾಕಿ." else "3. Drop the token into the exit gate slot at the end.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (userLang == "kn") "ಸರಿ" else "OK")
            }
        }
    )
}

@Composable
private fun SummaryTile(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier.height(132.dp).border(3.dp, Ink, RoundedCornerShape(12.dp)).background(Color.White, RoundedCornerShape(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, color = color, fontSize = 42.sp, fontWeight = FontWeight.Black)
        Text(label, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RouteGraphic(route: RoutePlan, stations: List<StationEntity>, userLang: String) {
    val byId = remember(stations) { stations.associateBy { it.id } }
    Column(Modifier.fillMaxWidth().border(3.dp, DeepPurple, RoundedCornerShape(12.dp)).background(Color.White, RoundedCornerShape(12.dp)).padding(16.dp)) {
        val displayIds = if (route.stationIds.size > 8) {
            listOf(route.stationIds.first()) + "..." + route.stationIds.last()
        } else route.stationIds
        
        displayIds.forEachIndexed { index, id ->
            if (id == "...") {
                 Box(Modifier.padding(start = 8.dp).height(12.dp).width(3.dp).background(Ink))
                 Text("...", Modifier.padding(start = 24.dp))
                 Box(Modifier.padding(start = 8.dp).height(12.dp).width(3.dp).background(Ink))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val color = when {
                        id.startsWith("P") -> DeepPurple
                        id.startsWith("G") -> MetroGreen
                        id.startsWith("Y") -> MetroYellow
                        else -> Ink
                    }
                    Box(Modifier.size(18.dp).background(color, RoundedCornerShape(50)))
                    Spacer(Modifier.width(12.dp))
                    val station = byId[id]
                    Text(
                        if (station == null) id else if (userLang == "kn") station.nameKn else station.nameEn,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (index < displayIds.lastIndex && displayIds[index+1] != "...") {
                    Box(Modifier.padding(start = 8.dp).height(18.dp).width(3.dp).background(Ink))
                }
            }
        }
    }
}

private fun interchangeInstruction(
    interchangeId: String,
    route: RoutePlan,
    stations: List<StationEntity>,
    userLang: String
): String {
    val byId = stations.associateBy { it.id }
    val index = route.stationIds.indexOf(interchangeId)
    val from = byId[interchangeId]
    val to = route.stationIds.getOrNull(index + 1)?.let(byId::get)
    val stationName = from?.let { if (userLang == "kn") it.nameKn else it.nameEn } ?: interchangeId
    val fromLine = from?.line?.displayName(userLang).orEmpty()
    val toLine = to?.line?.displayName(userLang).orEmpty()
    return if (userLang == "kn") {
        "$stationName ನಲ್ಲಿ ರೈಲು ಬದಲಾಯಿಸಿ\n$fromLine ಲೈನ್‌ನಿಂದ $toLine ಲೈನ್‌ಗೆ ಹೋಗಿ"
    } else {
        "Change at $stationName\nGo from $fromLine Line to $toLine Line"
    }
}

private fun MetroLine.displayName(userLang: String): String = when (this) {
    MetroLine.PURPLE -> if (userLang == "kn") "ನೇರಳೆ" else "Purple"
    MetroLine.GREEN -> if (userLang == "kn") "ಹಸಿರು" else "Green"
    MetroLine.YELLOW -> if (userLang == "kn") "ಹಳದಿ" else "Yellow"
}

@Composable
private fun GuideScreen(route: RoutePlan, userLang: String, onComplete: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    val step = route.steps.getOrNull(index) ?: return
    val context = LocalContext.current
    val tts = remember {
        TextToSpeech(context) { }.apply { language = if (userLang == "kn") Locale("kn", "IN") else Locale.US }
    }
    DisposableEffect(Unit) { onDispose { tts.shutdown() } }
    LaunchedEffect(index) {
        val text = if (userLang == "kn") step.instructionKn else step.instructionEn
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "step-$index")
    }
    BackHandler(enabled = index > 0) {
        index--
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (userLang == "kn") "ಹಂತ ${index + 1}/${route.steps.size}" else "Step ${index + 1}/${route.steps.size}", color = DarkPurple, fontSize = 24.sp, fontWeight = FontWeight.Black)
        LinearProgressIndicator(
            progress = { (index + 1).toFloat() / route.steps.size },
            modifier = Modifier.fillMaxWidth().height(14.dp),
            color = MetroGreen,
            trackColor = Color(0xFFE9E0E6)
        )
        Box(Modifier.fillMaxWidth().fillMaxHeight(.52f).border(3.dp, Ink, RoundedCornerShape(12.dp))) {
            OfflineMetroImage(step.photoPath, step.stationId, Modifier.fillMaxSize())
            YellowArrow(step.arrowDirection, Modifier.align(Alignment.Center))
        }
        val instruction = if (userLang == "kn") step.instructionKn else step.instructionEn
        Text(instruction, color = Ink, fontSize = 32.sp, fontWeight = FontWeight.Black, lineHeight = 42.sp)
        
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionButton(if (userLang == "kn") "ಹಿಂದಕ್ಕೆ" else "Back", DeepPurple, Modifier.weight(1f)) { if (index > 0) index-- }
            ActionButton(
                label = if (index == route.steps.lastIndex) (if (userLang == "kn") "ಮುಕ್ತಾಯ" else "Finish") else (if (userLang == "kn") "ಮುಂದೆ" else "Next"),
                color = MetroGreen,
                modifier = Modifier.weight(1f)
            ) {
                if (index == route.steps.lastIndex) onComplete() else index++
            }
        }
    }
}

@Composable
private fun OfflineMetroImage(photoPath: String, stationId: String, modifier: Modifier = Modifier) {
    val bgColor = when {
        stationId.startsWith("P") -> Color(0xFFE7B5F7)
        stationId.startsWith("G") -> Color(0xFFA3F69C)
        stationId.startsWith("Y") -> Color(0xFFFFF176)
        else -> Color.LightGray
    }
    Box(modifier.background(bgColor)) {
        AsyncImage(
            model = "file:///android_asset/${photoPath.removePrefix("assets/")}",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun YellowArrow(direction: Int, modifier: Modifier = Modifier) {
    val rotation = when (direction) {
        1 -> 180f
        2 -> 270f
        3 -> 90f
        else -> 0f
    }
    val bounce by rememberInfiniteTransition(label = "arrow").animateFloat(
        initialValue = .88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "bounce"
    )
    Canvas(modifier.size(150.dp).scale(bounce)) {
        rotate(rotation) {
            val path = Path().apply {
                moveTo(size.width / 2, 0f)
                lineTo(size.width, size.height * .48f)
                lineTo(size.width * .68f, size.height * .48f)
                lineTo(size.width * .68f, size.height)
                lineTo(size.width * .32f, size.height)
                lineTo(size.width * .32f, size.height * .48f)
                lineTo(0f, size.height * .48f)
                close()
            }
            drawPath(path, Color(0xFFFFEB3B))
            drawPath(path, Color.Black, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
        }
    }
}

@Composable
private fun ArrivalScreen(
    route: RoutePlan,
    destinationStation: StationEntity?,
    userLang: String,
    onHome: () -> Unit
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.JsonString(successLottie))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    val gateText = destinationStation?.exitGate ?: "Gate 2"
    val exitPhoto = "assets/img/ai_exit_token_qr.png"

    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.size(160.dp))
        Text(if (userLang == "kn") "ಪ್ರಯಾಣ ಪೂರ್ಣಗೊಂಡಿದೆ" else "Journey Complete", color = MetroGreen, fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Text(if (userLang == "kn") "$gateText ಬಳಸಿ" else "Use $gateText", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth().weight(1f).border(3.dp, Ink, RoundedCornerShape(12.dp))) {
            OfflineMetroImage(exitPhoto, route.destinationId, Modifier.fillMaxSize())
        }
        ActionButton(if (userLang == "kn") "ಮನೆಗೆ ಮರಳಿ" else "Return Home", MetroGreen, onClick = onHome)
    }
}

@Composable
private fun ActionButton(label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
    }
}

private fun Context.saveLanguage(code: String) {
    getSharedPreferences("namma_metro_sahaya", Context.MODE_PRIVATE)
        .edit()
        .putString("user_lang", code)
        .apply()
}

private fun Context.getLanguage(): String {
    return getSharedPreferences("namma_metro_sahaya", Context.MODE_PRIVATE)
        .getString("user_lang", "kn") ?: "kn"
}

private val successLottie = """
{
  "v":"5.7.4","fr":30,"ip":0,"op":60,"w":256,"h":256,"nm":"success","ddd":0,
  "assets":[],"layers":[
    {"ddd":0,"ind":1,"ty":4,"nm":"circle","sr":1,"ks":{"o":{"a":0,"k":100},"r":{"a":0,"k":0},"p":{"a":0,"k":[128,128,0]},"a":{"a":0,"k":[0,0,0]},"s":{"a":0,"k":[100,100,100]}},"ao":0,"shapes":[{"ty":"el","p":{"a":0,"k":[0,0]},"s":{"a":0,"k":[160,160]}},{"ty":"fl","c":{"a":0,"k":[0.18,0.49,0.2,1]},"o":{"a":0,"k":100}}],"ip":0,"op":60,"st":0,"bm":0}
  ]
}
""".trimIndent()
