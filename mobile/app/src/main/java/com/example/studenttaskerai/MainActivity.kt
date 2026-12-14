package com.example.studenttaskerai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException

data class AskRequest(
    val prompt: String,
    val mode: String = "detailed"
)

data class AskResponse(
    val answer: String,
    val processing_time_sec: Double,
    val mode: String? = null
)

interface StudentTaskerApi {
    @POST("ask-gemini")
    suspend fun askGemini(@Body request: AskRequest): AskResponse
}

object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8000/"

    val api: StudentTaskerApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StudentTaskerApi::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121519)
                ) {
                    ChatWithGeminiScreen()
                }
            }
        }
    }
}

@Composable
fun ChatWithGeminiScreen() {
    var promptText by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("detailed") }
    var isLoading by remember { mutableStateOf(false) }
    var responseData by remember { mutableStateOf<AskResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    fun sendRequest() {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty()) {
            errorMessage = "Введіть текст запиту перед надсиланням"
            responseData = null
            return
        }

        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val res = RetrofitClient.api.askGemini(
                    AskRequest(prompt = trimmed, mode = selectedMode)
                )
                responseData = res
            } catch (e: IOException) {
                errorMessage = "Сервер недоступний. Перевірте, чи запущений backend."
                responseData = null
            } catch (e: HttpException) {
                errorMessage = "Помилка сервера (HTTP ${e.code()}). Перевірте коректність запиту."
                responseData = null
            } catch (e: Exception) {
                errorMessage = "Неочікувана помилка: ${e.localizedMessage ?: "невідома помилка"}"
                responseData = null
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Chat with Gemini",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        OutlinedTextField(
            value = promptText,
            onValueChange = { promptText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Your request") },
            enabled = !isLoading
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = selectedMode == "short",
                onClick = { selectedMode = "short" },
                label = { Text("Коротко") },
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = selectedMode == "detailed",
                onClick = { selectedMode = "detailed" },
                label = { Text("Детально") },
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = { sendRequest() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF29B6F6))
        ) {
            Text(
                text = if (isLoading) "LOADING..." else "ASK",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF29B6F6))
            }
        }

        errorMessage?.let { err ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1818))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = err, color = Color(0xFFFF8A80))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { sendRequest() }) {
                        Text("Повторити запит", color = Color(0xFF29B6F6))
                    }
                }
            }
        }

        responseData?.let { data ->
            val modeLabel = if (data.mode == "short") "Коротко" else "Детально"
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Режим: $modeLabel • Час обробки: ${data.processing_time_sec} с",
                        color = Color(0xFF29B6F6),
                        fontSize = 13.sp
                    )
                    Text(
                        text = data.answer,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}
