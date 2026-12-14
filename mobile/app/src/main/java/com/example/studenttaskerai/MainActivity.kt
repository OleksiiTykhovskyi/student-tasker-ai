package com.example.studenttaskerai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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

data class AskRequest(val prompt: String)
data class AskResponse(val answer: String, val processing_time_sec: Double)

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
            ChatWithGeminiScreen()
        }
    }
}

@Composable
fun ChatWithGeminiScreen() {
    var promptText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var answerText by remember { mutableStateOf<String?>(null) }
    var timeText by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val bgDark = Color(0xFF0D1117)
    val headerDark = Color(0xFF1E232A)
    val inputDark = Color(0xFF262B33)
    val accentBlue = Color(0xFF2AB8FF)

    fun sendRequest() {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty()) {
            errorMessage = "Введіть текст запиту перед надсиланням"
            answerText = null
            return
        }

        isLoading = true
        errorMessage = null
        answerText = null

        coroutineScope.launch {
            try {
                val response = RetrofitClient.api.askGemini(AskRequest(trimmed))
                answerText = response.answer
                timeText = "Час обробки: ${response.processing_time_sec} с"
            } catch (e: IOException) {
                errorMessage = "Сервер недоступний. Перевірте, чи запущений backend."
            } catch (e: HttpException) {
                errorMessage = "Помилка сервера (код ${e.code()}). Перевірте дані запиту."
            } catch (e: Exception) {
                errorMessage = "Невідома помилка під час обробки відповіді."
            } finally {
                isLoading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerDark)
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            Text(
                text = "Chat with Gemini",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = promptText,
                onValueChange = { promptText = it },
                placeholder = { Text("Your request", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = inputDark,
                    unfocusedContainerColor = inputDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = accentBlue,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { sendRequest() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isLoading) "Завантаження..." else "ASK",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = accentBlue)
            }

            errorMessage?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1818))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = err, color = Color(0xFFFF8A80), fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { sendRequest() }) {
                            Text("Повторити запит", color = accentBlue)
                        }
                    }
                }
            }

            answerText?.let { ans ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = inputDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        timeText?.let {
                            Text(text = it, color = accentBlue, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(text = ans, color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
    }
}
