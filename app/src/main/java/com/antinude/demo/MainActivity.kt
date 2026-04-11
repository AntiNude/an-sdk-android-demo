package com.antinude.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.an.sdk.ANClient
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen() {
    val client = remember { ANClient(apiKey = "demo") }
    val scope = rememberCoroutineScope()

    var prompt by remember { mutableStateOf("Привет, AN!") }
    var reply by remember { mutableStateOf("") }
    var streamMode by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("AN SDK Demo v0.1", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Промпт") },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Switch(checked = streamMode, onCheckedChange = { streamMode = it })
            Spacer(Modifier.width(8.dp))
            Text(if (streamMode) "stream" else "once")
        }

        Button(
            enabled = !loading,
            onClick = {
                scope.launch {
                    loading = true
                    reply = ""
                    if (streamMode) {
                        client.stream(prompt).collect { chunk -> reply += chunk }
                    } else {
                        reply = client.send(prompt)
                    }
                    loading = false
                }
            },
        ) { Text(if (loading) "..." else "Send") }

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = reply.ifEmpty { "Ответ появится здесь" },
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}
