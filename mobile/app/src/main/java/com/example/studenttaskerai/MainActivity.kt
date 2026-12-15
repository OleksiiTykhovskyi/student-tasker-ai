package com.example.studenttaskerai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AskRequest(
    val prompt: String,
    val mode: String = "detailed",
    val context_material: String? = null
)

data class AskResponse(
    val answer: String,
    val mode: String,
    val response_time_sec: Double,
    val provider: String,
    val used_context: Boolean = false,
    val context_status: String = "not_provided"
)

interface StudentTaskerApi {
    @POST("ask-gemini")
    suspend fun askGemini(@Body request: AskRequest): AskResponse
}

object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:8000/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: StudentTaskerApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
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
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).historyDao() }
    val historyList by dao.getAllHistory().collectAsState(initial = emptyList())

    var promptText by remember { mutableStateOf("") }
    var contextMaterialText by remember { mutableStateOf("") }
    var useContextOnly by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf("detailed") }
    var isLoading by remember { mutableStateOf(false) }
    var responseData by remember { mutableStateOf<AskResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedRecordForDetails by remember { mutableStateOf<HistoryEntity?>(null) }
    var recordToDelete by remember { mutableStateOf<HistoryEntity?>(null) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    fun buildSummary(text: String, maxLen: Int): String {
        val clean = text.trim().replace("\n", " ")
        return if (clean.length <= maxLen) clean else clean.take(maxLen) + "..."
    }

    fun sendRequest() {
        if (isLoading) return
        val trimmedPrompt = promptText.trim()
        val trimmedContext = contextMaterialText.trim()

        if (trimmedPrompt.isEmpty()) {
            errorMessage = "Введіть текст запиту перед надсиланням"
            responseData = null
            return
        }
        if (useContextOnly && trimmedContext.isEmpty()) {
            errorMessage = "Додайте текст конспекту або вимкніть режим відповіді за матеріалом"
            responseData = null
            return
        }
        if (useContextOnly && trimmedContext.length > 6000) {
            errorMessage = "Обсяг конспекту перевищує 6000 символів (зараз: ${trimmedContext.length}). Скоротіть текст."
            responseData = null
            return
        }

        val payloadContext = if (useContextOnly && trimmedContext.isNotEmpty()) trimmedContext else null

        coroutineScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val res = RetrofitClient.api.askGemini(
                    AskRequest(
                        prompt = trimmedPrompt,
                        mode = selectedMode,
                        context_material = payloadContext
                    )
                )
                responseData = res

                val nowFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    .format(Date())
                val statusLabel = when (res.context_status) {
                    "used" -> "за конспектом"
                    "not_found_in_context" -> "не знайдено в матеріалі"
                    else -> "готово"
                }

                dao.insertRecord(
                    HistoryEntity(
                        createdAt = nowFormatted,
                        mode = res.mode,
                        inputSummary = buildSummary(trimmedPrompt, 60),
                        fullPrompt = trimmedPrompt,
                        resultSummary = buildSummary(res.answer, 95),
                        fullAnswer = res.answer,
                        status = statusLabel,
                        usedContext = res.used_context,
                        contextSummary = if (payloadContext != null) buildSummary(payloadContext, 80) else ""
                    )
                )
            } catch (e: SocketTimeoutException) {
                errorMessage = "Перевищено час очікування відповіді сервера. Спробуйте повторити запит."
                responseData = null
            } catch (e: IOException) {
                errorMessage = "Немає з'єднання з сервером. Перевірте мережу та запуск backend."
                responseData = null
            } catch (e: HttpException) {
                errorMessage = "Сервер повернув помилку (${e.code()}). Перевірте введені дані та спробуйте ще раз."
                responseData = null
            } catch (e: Exception) {
                errorMessage = "Не вдалося обробити запит. Спробуйте повторити пізніше."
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "StudentTasker AI",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        OutlinedTextField(
            value = promptText,
            onValueChange = { promptText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Навчальний запит") },
            placeholder = { Text("Наприклад: Поясни основні принципи з мого конспекту") },
            enabled = !isLoading
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2027))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Власний конспект / нотатки",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF29B6F6)
                    )
                    if (contextMaterialText.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                contextMaterialText = ""
                                useContextOnly = false
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Очистити", fontSize = 12.sp, color = Color(0xFFFF8A80))
                        }
                    }
                }

                OutlinedTextField(
                    value = contextMaterialText,
                    onValueChange = {
                        contextMaterialText = it
                        if (it.trim().isNotEmpty() && !useContextOnly) {
                            useContextOnly = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 160.dp),
                    placeholder = { Text("Вставте фрагмент лекції або навчальних нотаток...") },
                    enabled = !isLoading
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Відповідати з опорою на конспект",
                        fontSize = 13.sp,
                        color = Color(0xFFE0E0E0)
                    )
                    Switch(
                        checked = useContextOnly,
                        onCheckedChange = { useContextOnly = it },
                        enabled = !isLoading
                    )
                }
            }
        }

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
                text = if (isLoading) "ОБРОБКА..." else "НАДІСЛАТИ ЗАПИТ",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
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
            val contextBadgeText = when (data.context_status) {
                "used" -> "Джерело: власний навчальний матеріал"
                "not_found_in_context" -> "Увага: у наданому матеріалі відповідь відсутня"
                else -> "Джерело: загальні знання AI"
            }
            val badgeColor = when (data.context_status) {
                "used" -> Color(0xFF66BB6A)
                "not_found_in_context" -> Color(0xFFFFB74D)
                else -> Color(0xFF29B6F6)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = contextBadgeText,
                        color = badgeColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Режим: $modeLabel • Час: ${data.response_time_sec} с • ${data.provider}",
                        color = Color(0xFF90A4AE),
                        fontSize = 12.sp
                    )
                    Text(
                        text = data.answer,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    TextButton(
                        onClick = {
                            promptText = ""
                            responseData = null
                            errorMessage = null
                        },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                    ) {
                        Text("Новий запит", color = Color(0xFF29B6F6), fontSize = 13.sp)
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 6.dp),
            color = Color(0xFF2A323D)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Історія запитів (${historyList.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (historyList.isNotEmpty()) {
                TextButton(onClick = { showClearAllDialog = true }) {
                    Text("Очистити все", color = Color(0xFFFF8A80))
                }
            }
        }

        if (historyList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
            ) {
                Text(
                    text = "Історія запитів порожня. Надішліть перший запит, щоб зберегти результат локально.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = Color(0xFFB0BEC5)
                )
            }
        } else {
            historyList.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedRecordForDetails = item },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${item.id} • ${item.createdAt} • ${item.status}",
                                fontSize = 12.sp,
                                color = if (item.usedContext) Color(0xFF66BB6A) else Color(0xFF29B6F6),
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = { recordToDelete = item },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "Видалити",
                                    fontSize = 12.sp,
                                    color = Color(0xFFFF8A80)
                                )
                            }
                        }
                        Text(
                            text = "Запит: ${item.inputSummary}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.contextSummary.isNotEmpty()) {
                            Text(
                                text = "Конспект: ${item.contextSummary}",
                                fontSize = 12.sp,
                                color = Color(0xFF81C784),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.resultSummary,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = Color(0xFFB0BEC5)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Натисніть, щоб відкрити деталі",
                            fontSize = 11.sp,
                            color = Color(0xFF29B6F6)
                        )
                    }
                }
            }
        }
    }

    selectedRecordForDetails?.let { record ->
        val modeLabel = if (record.mode == "short") "Коротко" else "Детально"
        AlertDialog(
            onDismissRequest = { selectedRecordForDetails = null },
            containerColor = Color(0xFF1E242B),
            title = {
                Text(
                    text = "Запис #${record.id} (${record.status})",
                    color = Color.White
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Час: ${record.createdAt} • Режим: $modeLabel",
                        fontSize = 12.sp,
                        color = Color(0xFF29B6F6)
                    )
                    if (record.contextSummary.isNotEmpty()) {
                        Text(
                            text = "Контекст: ${record.contextSummary}",
                            fontSize = 12.sp,
                            color = Color(0xFF66BB6A)
                        )
                    }
                    Text(
                        text = "Запит:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = record.fullPrompt,
                        fontSize = 14.sp,
                        color = Color(0xFFE0E0E0)
                    )
                    HorizontalDivider(color = Color(0xFF2A323D))
                    Text(
                        text = "Відповідь AI:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = record.fullAnswer,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFFE0E0E0)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedRecordForDetails = null }) {
                    Text("Закрити", color = Color(0xFF29B6F6))
                }
            }
        )
    }

    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = Color(0xFF1E242B),
            title = { Text("Підтвердження видалення", color = Color.White) },
            text = {
                Text(
                    text = "Видалити запис #${record.id} з локальної історії?",
                    color = Color(0xFFE0E0E0)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idToRemove = record.id
                        recordToDelete = null
                        coroutineScope.launch {
                            dao.deleteById(idToRemove)
                        }
                    }
                ) {
                    Text("Видалити", color = Color(0xFFFF8A80))
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Скасувати", color = Color(0xFF29B6F6))
                }
            }
        )
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = Color(0xFF1E242B),
            title = { Text("Очистити всю історію?", color = Color.White) },
            text = {
                Text(
                    text = "Усі збережені записи будуть видалені з локальної бази даних пристрою.",
                    color = Color(0xFFE0E0E0)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllDialog = false
                        coroutineScope.launch {
                            dao.clearAll()
                        }
                    }
                ) {
                    Text("Очистити", color = Color(0xFFFF8A80))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Скасувати", color = Color(0xFF29B6F6))
                }
            }
        )
    }
}
