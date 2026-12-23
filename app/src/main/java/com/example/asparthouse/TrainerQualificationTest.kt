package com.example.asparthouse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class QualificationQuestion(val question: String, val answers: List<String>, val correct: Int)

@Composable
fun TrainerQualificationTest(onBack: () -> Unit, onPassed: (Int) -> Unit) {
    val questions = remember { listOf(
        QualificationQuestion("С чего начать первую тренировку?", listOf("С максимального веса", "С опроса о здоровье и целях", "С соревнования"), 1),
        QualificationQuestion("Что помогает подготовиться к нагрузке?", listOf("Разминка", "Задержка дыхания", "Отказ от воды"), 0),
        QualificationQuestion("Что делать при резкой боли во время упражнения?", listOf("Увеличить нагрузку", "Игнорировать", "Остановить упражнение"), 2),
        QualificationQuestion("Как увеличивать нагрузку новичку?", listOf("Постепенно", "Сразу до максимума", "Без учёта техники"), 0),
        QualificationQuestion("Что важнее количества повторений?", listOf("Скорость любой ценой", "Правильная техника", "Громкая музыка"), 1),
        QualificationQuestion("Как поддерживать водный баланс?", listOf("Не пить весь день", "Пить только сладкую газировку", "Пить воду по потребности"), 2),
        QualificationQuestion("Что делать при головокружении?", listOf("Прекратить нагрузку и оценить состояние", "Продолжить быстрее", "Добавить вес"), 0),
        QualificationQuestion("Как планировать занятия?", listOf("Одинаково для всех", "С учётом подготовки и целей", "Без отдыха"), 1),
        QualificationQuestion("Зачем нужен отдых между тренировками?", listOf("Чтобы заменить питание", "Чтобы исключить разминку", "Для восстановления"), 2),
        QualificationQuestion("Как тренеру общаться с клиентом?", listOf("Уважительно и понятно", "Игнорируя вопросы", "Давая гарантии результата"), 0)
    ) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    val purple = Color(0xFF9C4DFF)
    Column(Modifier.fillMaxSize().background(Color(0xFF100B1A)).systemBarsPadding().padding(16.dp)) {
        if (index >= questions.size) {
            Text("Результат: $score из ${questions.size}", color = Color.White, fontSize = 24.sp)
            Spacer(Modifier.height(16.dp))
            Text(if (score >= 8) "Тест пройден" else "Нужно минимум 8 правильных ответов", color = Color.LightGray)
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                if (score >= 8) onPassed(score)
                else { index = 0; score = 0; selected = -1 }
            }) { Text(if (score >= 8) "Продолжить" else "Пройти заново") }
        } else {
            val q = questions[index]
            Text("Вопрос ${index + 1} из ${questions.size}", color = purple, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(q.question, color = Color.White, fontSize = 22.sp)
                Spacer(Modifier.height(16.dp))
                q.answers.forEachIndexed { i, answer ->
                    OutlinedButton(onClick = { selected = i }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected == i) purple else Color(0xFF251832),
                            contentColor = Color.White)) { Text(answer) }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Button(onClick = {
                if (selected == q.correct) score++
                index++
                selected = -1
            }, enabled = selected >= 0, modifier = Modifier.fillMaxWidth()) {
                Text(if (index == questions.lastIndex) "Завершить тест" else "Далее")
            }
        }
        TextButton(onClick = onBack) { Text("Назад", color = Color.LightGray) }
    }
}
