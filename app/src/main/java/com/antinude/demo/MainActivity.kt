package com.antinude.demo

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.an.sdk.ANClient
import com.an.sdk.ANException
import com.an.sdk.Detection
import com.an.sdk.ScanResult
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DemoScreen()
                }
            }
        }
    }
}

@Composable
fun DemoScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    // `remember {}` so the Detector inside ANClient (320n.onnx, ~12 MB) is
    // loaded once per composition, not per recomposition. May fail if the
    // SDK asset is missing — surface as `initError` instead of crashing.
    var initError by remember { mutableStateOf<String?>(null) }
    val client = remember {
        try {
            ANClient.create(
                context = context,
                apiKey = BuildConfig.AN_API_KEY.ifBlank { "demo" },
                baseUrl = BuildConfig.AN_BASE_URL,
                reportToServer = BuildConfig.AN_API_KEY.isNotBlank(),
            )
        } catch (e: ANException) {
            initError = "SDK init failed (${e.code.raw}): ${e.message}"
            null
        } catch (e: Throwable) {
            initError = "SDK init failed: ${e.message}"
            null
        }
    }
    val scope = rememberCoroutineScope()

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var result by remember { mutableStateOf<ScanResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            imageUri = uri
            imageBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            result = null
            error = null
        }
    }

    val keyConfigured = BuildConfig.AN_API_KEY.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("AntiNude SDK Demo", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Base URL: ${BuildConfig.AN_BASE_URL}",
            style = MaterialTheme.typography.bodySmall,
        )

        initError?.let { msg ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2))) {
                Text(msg, modifier = Modifier.padding(12.dp))
            }
        }
        if (!keyConfigured) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0B2)),
            ) {
                Text(
                    "No API key configured. Scans run on-device but telemetry is disabled. Add AN_API_KEY=ak_live_… to local.properties to report verdicts.",
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        Button(onClick = { pickImage.launch("image/*") }) {
            Text(if (imageUri == null) "Pick an image" else "Pick another image")
        }

        val bytes = imageBytes
        if (bytes != null) {
            val bitmap = remember(bytes) {
                runCatching {
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }.getOrNull()
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }
            Text("Size: ${bytes.size / 1024} KB", style = MaterialTheme.typography.bodySmall)
        }

        Button(
            enabled = !loading && imageBytes != null && client != null,
            onClick = {
                val data = imageBytes ?: return@Button
                val c = client ?: return@Button
                scope.launch {
                    loading = true
                    error = null
                    result = null
                    try {
                        result = c.scanImage(data)
                    } catch (e: ANException) {
                        error = "${e.code.raw} (HTTP ${e.statusCode}): ${e.message}"
                    } catch (e: Exception) {
                        error = e.message ?: e.javaClass.simpleName
                    } finally {
                        loading = false
                    }
                }
            },
        ) { Text(if (loading) "Scanning…" else "Scan") }

        result?.let { r ->
            ResultCard(r)
        }

        error?.let { e ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFCDD2))) {
                Text(e, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
private fun ResultCard(r: ScanResult) {
    val safe = r.verdict == "safe"
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = r.verdict.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (safe) Color(0xFF2E7D32) else Color(0xFFC62828),
                )
            }
            r.topCategory?.let { Text("Top category: $it") }
            r.topScore?.let { Text("Score: ${"%.2f".format(it)}") }
            r.detections?.takeIf { it.isNotEmpty() }?.let { dets ->
                HorizontalDivider()
                Text("Detections (${dets.size})", style = MaterialTheme.typography.titleSmall)
                dets.forEach { d ->
                    Text(
                        "  ${"%.2f".format(d.score)}  ${d.category}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            r.requestId?.let { Text("Request: $it", style = MaterialTheme.typography.bodySmall) }
            Text("Latency: ${r.latencyMs} ms", style = MaterialTheme.typography.bodySmall)
            Text("Model: ${r.modelVersion}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
