package com.example.asparthouse

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class TrainerRegistration(
    val name: String,
    val specialty: String,
    val experience: String,
    val price: String,
    val photoUri: String,
    val documentUris: List<String>,
    val testScore: Int,
    val verificationStatus: String
)

@Composable
fun TrainerScreen(
    onBack: () -> Unit,
    onRegister: (TrainerRegistration) -> Unit
) {
    val context = LocalContext.current

    val background = Color(0xFF100B1A)
    val cardColor = Color(0xFF251832)
    val purple = Color(0xFF9C4DFF)

    var name by rememberSaveable { mutableStateOf("") }
    var specialty by rememberSaveable { mutableStateOf("") }
    var experience by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }

    var photoUri by rememberSaveable { mutableStateOf("") }

    var documents by remember {
        mutableStateOf(listOf<String>())
    }

    var showTest by rememberSaveable { mutableStateOf(false) }
    var testScore by rememberSaveable { mutableStateOf(-1) }
    var step by rememberSaveable { mutableStateOf(1) }
    var fileError by remember { mutableStateOf("") }

    fun keepFileAccess(uri: Uri): Boolean {
        return try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            if (keepFileAccess(uri)) {
                photoUri = uri.toString()
                fileError = ""
            } else {
                fileError = "Не удалось сохранить доступ к фото."
            }
        }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val accepted = uris.filter { keepFileAccess(it) }
            .map { it.toString() }

        documents = (documents + accepted).distinct()

        fileError = if (accepted.size < uris.size) {
            "Некоторые документы не удалось прикрепить."
        } else {
            ""
        }
    }

    if (showTest) {
        TrainerQualificationTest(
            onBack = {
                showTest = false
            },
            onPassed = { score: Int ->
                testScore = score
                showTest = false
                step = 3
            }
        )
        return
    }

    val formValid = name.isNotBlank() &&
            specialty.isNotBlank() &&
            experience.isNotBlank() &&
            price.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .systemBarsPadding()
            .imePadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Регистрация тренера",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Этап $step из 3",
                color = purple,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { step / 3f },
                modifier = Modifier.fillMaxWidth(),
                color = purple
            )

            Spacer(Modifier.height(20.dp))

            when (step) {
                1 -> {
                    Text(
                        "Личная информация",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    TrainerInput(
                        "Имя и фамилия",
                        name
                    ) { name = it }

                    TrainerInput(
                        "Специализация",
                        specialty
                    ) { specialty = it }

                    TrainerInput(
                        "Опыт работы",
                        experience
                    ) { experience = it }

                    TrainerInput(
                        "Цена за тренировку",
                        price
                    ) { price = it }
                }

                2 -> {
                    Text(
                        "Фото и документы",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = cardColor
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Фотография тренера",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                if (photoUri.isBlank())
                                    "Фото не прикреплено"
                                else
                                    "Фото прикреплено",
                                color = Color.LightGray
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        arrayOf("image/*")
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = purple
                                )
                            ) {
                                Text("Выбрать фотографию")
                            }

                            if (photoUri.isNotBlank()) {
                                TextButton(
                                    onClick = { photoUri = "" }
                                ) {
                                    Text("Удалить фото")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = cardColor
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "Подтверждение опыта",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Прикрепи дипломы, сертификаты " +
                                        "или документы о стаже работы.",
                                color = Color.LightGray
                            )

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    documentPicker.launch(
                                        arrayOf(
                                            "application/pdf",
                                            "image/*"
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = purple
                                )
                            ) {
                                Text("Прикрепить документы")
                            }

                            documents.forEachIndexed { index, uri ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Документ ${index + 1}",
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )

                                    TextButton(
                                        onClick = {
                                            documents = documents
                                                .filterNot { it == uri }
                                        }
                                    ) {
                                        Text("Удалить")
                                    }
                                }
                            }
                        }
                    }

                    if (fileError.isNotBlank()) {
                        Text(
                            fileError,
                            color = Color(0xFFFFB74D)
                        )
                    }
                }

                3 -> {
                    Text(
                        "Проверка квалификации",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Результат теста: $testScore из 10",
                        color = Color(0xFF81C784),
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Тест пройден. Документы будут ожидать " +
                                "проверки администратором.",
                        color = Color.LightGray
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Имя: $name\n" +
                                "Специализация: $specialty\n" +
                                "Опыт: $experience\n" +
                                "Цена: $price\n" +
                                "Документов: ${documents.size}",
                        color = Color.White,
                        lineHeight = 26.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        Button(
            onClick = {
                when (step) {
                    1 -> step = 2

                    2 -> showTest = true

                    3 -> {
                        onRegister(
                            TrainerRegistration(
                                name = name.trim(),
                                specialty = specialty.trim(),
                                experience = experience.trim(),
                                price = price.trim(),
                                photoUri = photoUri,
                                documentUris = documents,
                                testScore = testScore,
                                verificationStatus =
                                    "Ожидает проверки"
                            )
                        )
                    }
                }
            },
            enabled = when (step) {
                1 -> formValid
                2 -> photoUri.isNotBlank() &&
                        documents.isNotEmpty()
                3 -> testScore >= 8
                else -> false
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {
            Text(
                text = when (step) {
                    1 -> "Далее"
                    2 -> "Начать тест"
                    else -> "Завершить регистрацию"
                },
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = {
                if (step > 1) {
                    step--
                } else {
                    onBack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Назад", color = Color.LightGray)
        }
    }
}

@Composable
private fun TrainerInput(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF9C4DFF),
            unfocusedBorderColor = Color.Gray,
            focusedLabelColor = Color(0xFF9C4DFF),
            unfocusedLabelColor = Color.LightGray
        )
    )

    Spacer(Modifier.height(12.dp))
}
