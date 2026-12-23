package com.example.asparthouse

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray

@Composable
fun ProfileScreen(
    name: String,
    role: String,
    email: String,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(email) {
        context.getSharedPreferences("profile_" + email.trim().lowercase(), 0)
    }
    var age by remember(email) { mutableStateOf(prefs.getString("age", "") ?: "") }
    var sport by remember(email) { mutableStateOf(prefs.getString("sport", "") ?: "") }
    var experience by remember(email) { mutableStateOf(prefs.getString("experience", "") ?: "") }
    var about by remember(email) { mutableStateOf(prefs.getString("about", "") ?: "") }
    var achievements by remember(email) { mutableStateOf(prefs.getString("achievements", "") ?: "") }
    var photo by remember(email) { mutableStateOf(prefs.getString("photo", "") ?: "") }
    var docs by remember(email) {
        mutableStateOf(runCatching {
            val a = JSONArray(prefs.getString("docs", "[]"))
            (0 until a.length()).map { a.getString(it) }
        }.getOrDefault(emptyList<String>()))
    }
    var score by remember(email) { mutableIntStateOf(prefs.getInt("score", -1)) }
    var testOpen by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun save() {
        prefs.edit().putString("age", age).putString("sport", sport)
            .putString("experience", experience).putString("about", about)
            .putString("achievements", achievements).putString("photo", photo)
            .putString("docs", JSONArray(docs).toString()).putInt("score", score).apply()
    }
    fun keep(uri: Uri): Boolean = try {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        true
    } catch (e: Exception) { false }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (keep(uri)) { photo = uri.toString(); save(); message = "Фото прикреплено" }
            else message = "Не удалось сохранить доступ к фото"
        }
    }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val accepted = uris.filter { keep(it) }.map { it.toString() }
        docs = (docs + accepted).distinct()
        save()
        message = if (accepted.size < uris.size) "Не все файлы удалось прикрепить" else "Документы прикреплены"
    }
    if (testOpen) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { testOpen = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            TrainerQualificationTest(
                onBack = { testOpen = false },
                onPassed = { result -> score = result; save(); testOpen = false; message = "Тест пройден" }
            )
        }
    }
    val roleTitle = when (role) {
        "TRAINER" -> "Тренер"
        "VENUE" -> "Владелец площадки"
        else -> "Клиент"
    }
    Column(Modifier.fillMaxWidth()) {
        Text("Мой профиль", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        InfoCard("Имя", name)
        InfoCard("Электронная почта", email)
        InfoCard("Тип аккаунта", roleTitle)
        Spacer(Modifier.height(16.dp))
        Text("Спортивная информация", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        AppInput(age, { age = it }, "Возраст")
        Spacer(Modifier.height(8.dp))
        AppInput(sport, { sport = it }, "Категория спорта")
        Spacer(Modifier.height(8.dp))
        AppInput(experience, { experience = it }, "Опыт занятий (лет)")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(about, { about = it }, label = { Text("О себе") },
            modifier = Modifier.fillMaxWidth(), minLines = 3)
        if (role == "TRAINER") {
            Spacer(Modifier.height(20.dp))
            Text("Заслуги", color = Color.White, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(achievements, { achievements = it },
                label = { Text("Награды, разряды, достижения") },
                modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(16.dp))
            AppButton("Выбрать фото") { photoPicker.launch(arrayOf("image/*")) }
            if (photo.isNotBlank()) {
                Text("Фото прикреплено", color = Color.White)
                TextButton(onClick = { photo = ""; save() }) { Text("Убрать фото") }
            }
            AppButton("Прикрепить дипломы и документы") {
                docPicker.launch(arrayOf("application/pdf", "image/*"))
            }
            docs.forEachIndexed { index, uri ->
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Документ ${index + 1}", Modifier.weight(1f), color = Color.White)
                    TextButton(onClick = { docs = docs.filterNot { it == uri }; save() }) { Text("Убрать") }
                }
            }
            Spacer(Modifier.height(16.dp))
            InfoCard("Тест квалификации", if (score >= 8) "Пройден: $score из 10" else "Не пройден")
            AppButton(if (score >= 8) "Пройти тест повторно" else "Начать тест") { testOpen = true }
            if (score >= 8) {
                InfoCard("Статус", "Ожидает проверки администратором")
            }
        }
        Spacer(Modifier.height(16.dp))
        AppButton("Сохранить изменения") { save(); message = "Профиль сохранён на устройстве" }
        if (message.isNotBlank()) Text(message, color = Color(0xFF45C8FF))
        Spacer(Modifier.height(16.dp))
        AppButton("Выйти из аккаунта", onLogout)
    }
}
