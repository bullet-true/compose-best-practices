package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 *2️⃣ Ключи в списках (key) — оптимизация LazyColumn. Избегаем лишних recomposition
 * Используй ключи (key) в ленивых списках (LazyColumn)
 *
 *🧠 Главная идея (одним предложением)
 * key нужен, чтобы Compose понимал: “это тот же самый элемент, он просто переехал”,
 * а не пересоздавал всё подряд.
 */

@Composable
fun NotesScreen() {
    var notes by remember {
        mutableStateOf(
            listOf(
                Note(1, "A"),
                Note(2, "B"),
                Note(3, "C")
            )
        )
    }

    Column {
        Button(
            onClick = {
                // редактируем C и поднимаем вверх
                notes = notes
                    .map {
                        if (it.id == 3) it.copy(text = "C edited") else it
                    }
                    .sortedByDescending { it.id }
            },
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Edit C")
        }

        LazyColumn {
            items(
                items = notes,
                key = { it.id }
            ) { note ->
                Text(
                    note.text,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

/**
 * ✅ Для чего на самом деле нужен key в LazyColumn
 * key нужен, чтобы Jetpack Compose понимал:
 * какой элемент списка является тем же самым объектом при изменениях списка.
 *
 *
 * ✅ Когда ОБЯЗАТЕЛЬНО использовать key
 *
 * Используй key, если:
 * -список может меняться местами
 * -элементы добавляются / удаляются
 * -есть анимации
 * -внутри элемента есть remember, TextField, чекбоксы
 *
 * 🧠 Запомни правило
 * Если у элемента есть стабильный id — всегда передавай его в key

 */

data class Note(
    val id: Int,
    val text: String
)