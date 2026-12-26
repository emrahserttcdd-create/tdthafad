package com.tdth.spectrum

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    TdthScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TdthScreen(viewModel: SpectrumViewModel = viewModel()) {
    val context = LocalContext.current
    var latText by remember { mutableStateOf("40.305105") }
    var lonText by remember { mutableStateOf("37.433516") }
    var selectedSoil by remember { mutableStateOf("ZC") }
    var selectedLevel by remember { mutableStateOf("DD2") }
    var gpsMessage by remember { mutableStateOf<String?>(null) }

    val soilClasses = listOf("ZA", "ZB", "ZC", "ZD", "ZE")
    val eqLevels = listOf("DD1", "DD2", "DD3", "DD4")
    val uiState by viewModel.uiState.collectAsState()

    val fetchGps = {
        getLastLocation(context) { lat, lon, err ->
            if (lat != null && lon != null) {
                latText = String.format(Locale.US, "%.6f", lat)
                lonText = String.format(Locale.US, "%.6f", lon)
                gpsMessage = "GPS konumu alindi."
            } else {
                gpsMessage = err ?: "Konum alinamadi."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchGps() else gpsMessage = "Konum izni reddedildi."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "TBDY 2018 Deprem Tehlike & Spektrum",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = latText,
                onValueChange = { latText = it },
                label = { Text("Enlem (Lat)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = lonText,
                onValueChange = { lonText = it },
                label = { Text("Boylam (Lon)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        OutlinedButton(
            onClick = {
                val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                if (hasFine || hasCoarse) {
                    fetchGps()
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mevcut GPS Konumunu Al", color = Color.Black)
        }

        gpsMessage?.let {
            Text(it, fontSize = 12.sp, color = Color.DarkGray)
        }

        Text("Yerel Zemin Sinifi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            soilClasses.forEach { soil ->
                FilterChip(
                    selected = selectedSoil == soil,
                    onClick = { selectedSoil = soil },
                    label = { Text(soil) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("Deprem Yer Hareketi Duzeyi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            eqLevels.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    label = { Text(level) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = {
                val lat = latText.replace(",", ".").toDoubleOrNull()
                val lon = lonText.replace(",", ".").toDoubleOrNull()
                if (lat != null && lon != null) {
                    viewModel.fetchSpectrum(lat, lon, selectedSoil, selectedLevel)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("Hesapla", color = Color.White)
        }

        HorizontalDivider(color = Color.LightGray)

        when (val state = uiState) {
            is UiState.Idle -> {
                Text("Koordinat ve parametreleri girip Hesapla'ya basin.", color = Color.Gray, fontSize = 13.sp)
            }
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }
            is UiState.Error -> {
                Text(state.message, color = Color(0xFFB00020), fontSize = 13.sp)
            }
            is UiState.Success -> {
                ParametersTable(state.data.parameters)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Yatay Elastik Tasarim Spektrumu - Sae(T) [g]",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                SpectrumChart(points = state.data.spectrum)
                OutlinedButton(
                    onClick = { exportAndShareCsv(context, state) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Spektrum Verisini CSV Olarak Paylas", color = Color.Black)
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getLastLocation(context: Context, onResult: (Double?, Double?, String?) -> Unit) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.lastLocation
        .addOnSuccessListener { loc ->
            if (loc != null) onResult(loc.latitude, loc.longitude, null)
            else onResult(null, null, "Son konum bulunamadi. GPS acik mi?")
        }
        .addOnFailureListener { e ->
            onResult(null, null, "GPS hatasi: ${e.localizedMessage}")
        }
}

private fun exportAndShareCsv(context: Context, state: UiState.Success) {
    val p = state.data.parameters
    val sb = StringBuilder()
    sb.appendLine("# TDTH TBDY 2018 Spektrum Raporu")
    sb.appendLine("# Lat,${state.lat},Lon,${state.lon},Soil,${state.soil},Level,${state.level}")
    sb.appendLine("# Ss,${p.ss},S1,${p.s1},PGA,${p.pga},PGV,${p.pgv},Fs,${p.fs},F1,${p.f1},SDs,${p.sds},SD1,${p.sd1},TA,${p.ta},TB,${p.tb},TL,${p.tl}")
    sb.appendLine("T(s),Sae(g)")
    state.data.spectrum.forEach { pt ->
        sb.appendLine("${pt.t},${pt.sa}")
    }

    val file = File(context.cacheDir, "tdth_spectrum_${state.soil}_${state.level}.csv")
    file.writeText(sb.toString())

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "CSV Paylas"))
}

@Composable
fun ParametersTable(p: SeismicParameters) {
    val rows = listOf(
        "SS" to p.ss.toString(), "S1" to p.s1.toString(),
        "PGA (g)" to p.pga.toString(), "PGV (cm/s)" to p.pgv.toString(),
        "FS" to p.fs.toString(), "F1" to p.f1.toString(),
        "SDS" to p.sds.toString(), "SD1" to p.sd1.toString(),
        "TA (s)" to p.ta.toString(), "TB (s)" to p.tb.toString(),
        "TL (s)" to p.tl.toString()
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray)
    ) {
        rows.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth().border(0.5.dp, Color(0xFFE0E0E0))) {
                pair.forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun SpectrumChart(points: List<SpectrumPoint>) {
    if (points.isEmpty()) return

    val maxT = (points.maxOfOrNull { it.t } ?: 6.0).coerceAtLeast(1.0)
    val maxSa = (points.maxOfOrNull { it.sa } ?: 1.0).coerceAtLeast(0.1) * 1.15

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(Color(0xFFFAFAFA))
            .border(1.dp, Color.LightGray)
            .padding(start = 36.dp, top = 16.dp, end = 16.dp, bottom = 28.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val labelPaint = Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 26f
                isAntiAlias = true
            }

            val gridSteps = 5
            for (i in 0..gridSteps) {
                val y = h - (h / gridSteps) * i
                val x = (w / gridSteps) * i
                drawLine(Color(0xFFE0E0E0), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                drawLine(Color(0xFFE0E0E0), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)

                val saVal = String.format(Locale.US, "%.2f", (maxSa / gridSteps) * i)
                drawContext.canvas.nativeCanvas.drawText(saVal, -82f, y + 8f, labelPaint)

                val tVal = String.format(Locale.US, "%.1f", (maxT / gridSteps) * i)
                drawContext.canvas.nativeCanvas.drawText(tVal, x - 16f, h + 38f, labelPaint)
            }

            drawLine(Color.Black, Offset(0f, h), Offset(w, h), strokeWidth = 3f)
            drawLine(Color.Black, Offset(0f, 0f), Offset(0f, h), strokeWidth = 3f)

            val path = Path()
            points.forEachIndexed { index, pt ->
                val x = (pt.t / maxT).toFloat() * w
                val y = h - ((pt.sa / maxSa).toFloat() * h)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path = path, color = Color.Black, style = Stroke(width = 5f))
        }
    }
}
