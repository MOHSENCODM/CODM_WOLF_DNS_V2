package com.codmwolf.dns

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WolfDNSApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WolfDNSApp() {

    var domain by remember { mutableStateOf("example.com") }

    var dnsServer by remember {
        mutableStateOf("https://cloudflare-dns.com/dns-query")
    }

    var config by remember { mutableStateOf("") }

    var dnsResult by remember {
        mutableStateOf("آماده تست DNS")
    }

    var configResult by remember {
        mutableStateOf("هنوز کانفیگی وارد نشده است")
    }

    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    MaterialTheme {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),

                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "CODM WOLF DNS",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "DNS & V2Ray Manager",
                    style = MaterialTheme.typography.titleMedium
                )

                HorizontalDivider()

                Text(
                    text = "DNS SETTINGS",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("Domain") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dnsServer,
                    onValueChange = { dnsServer = it },
                    label = { Text("DNS over HTTPS Server") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = {

                        if (domain.isBlank() ||
                            !dnsServer.startsWith("https://")
                        ) {
                            dnsResult = "آدرس DNS یا دامنه نامعتبر است"
                            return@Button
                        }

                        scope.launch {

                            loading = true
                            dnsResult = "در حال تست DNS..."

                            dnsResult = withContext(Dispatchers.IO) {

                                try {

                                    val url = URL(
                                        "${dnsServer.trimEnd('/')}" +
                                        "?name=${java.net.URLEncoder.encode(domain, "UTF-8")}" +
                                        "&type=A"
                                    )

                                    val connection =
                                        url.openConnection() as HttpURLConnection

                                    connection.requestMethod = "GET"
                                    connection.setRequestProperty(
                                        "Accept",
                                        "application/dns-json"
                                    )

                                    connection.connectTimeout = 10000
                                    connection.readTimeout = 10000

                                    val response =
                                        connection.inputStream
                                            .bufferedReader()
                                            .use { it.readText() }

                                    connection.disconnect()

                                    val json = JSONObject(response)

                                    val answers = json.optJSONArray("Answer")

                                    if (answers != null && answers.length() > 0) {

                                        val result = buildString {

                                            append("DNS Connected\n")

                                            for (i in 0 until answers.length()) {

                                                val answer =
                                                    answers.getJSONObject(i)

                                                append(
                                                    answer.optString("data")
                                                )

                                                append("\n")
                                            }
                                        }

                                        result

                                    } else {
                                        "DNS پاسخ معتبری برنگرداند"
                                    }

                                } catch (e: Exception) {

                                    "DNS Error: ${e.message}"

                                }
                            }

                            loading = false
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading
                ) {

                    Text(
                        if (loading) "Testing..."
                        else "TEST DNS"
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = dnsResult,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                HorizontalDivider()

                Text(
                    text = "V2RAY CONFIGURATION",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = config,
                    onValueChange = { config = it },
                    label = { Text("Paste V2Ray Config") },
                    placeholder = {
                        Text("vless://  vmess://  trojan://")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )

                Button(
                    onClick = {

                        val supported = listOf(
                            "vless://",
                            "vmess://",
                            "trojan://",
                            "ss://"
                        )

                        val valid = supported.any {
                            config.trim().startsWith(it, ignoreCase = true)
                        }

                        configResult = if (valid) {
                            "فرمت اولیه کانفیگ شناسایی شد.\n" +
                            "برای اتصال باید هسته V2Ray فعال شود."
                        } else {
                            "فرمت کانفیگ معتبر نیست."
                        }
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("CHECK CONFIG")
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = configResult,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                HorizontalDivider()

                Text(
                    text = "CODM WOLF DNS V2",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "DNS & V2Ray Connection Manager"
                )
            }
        }
    }
}
