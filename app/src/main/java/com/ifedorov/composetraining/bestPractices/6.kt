package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * 6️⃣ Никогда не делай backwards writes
 *
 * 🧠 Что такое backwards write (простыми словами)
 * Backwards write — это когда ты
 * изменяешь состояние ПОСЛЕ того, как оно уже было прочитано в этом же composable.
 *
 * Compose:
 * -читает состояние
 * -строит UI
 * а ты в конце вдруг меняешь это состояние
 *
 * ➡️ Compose думает, что UI устарел
 * ➡️ запускает recomposition
 * ➡️ снова доходит до изменения
 * ➡️ бесконечный цикл
 *
 */

/**
 * ❌ ПЛОХО: классический баг (полный код)
 */

@Composable
fun BadBackwardsWriteExample() {
    var count by remember { mutableStateOf(0) }

    Button(
        onClick = { count++ }
    ) {
        Text("Нажми")
    }

    Text("Count = $count") // 👈 ЧТЕНИЕ state
    count++ // ❌ BACKWARDS WRITE
}

/**
 * 💥 Что происходит
 *
 * -UI впервые отрисовался → count = 0
 * -Нажимаешь кнопку → count = 1
 *
 * Compose пересобирает:
 * -читает count → Text("Count = 1")
 * -доходит до count++
 * -count = 2
 *
 * Compose видит изменение state → снова recomposition
 * пункт 3 повторяется…
 * 🔥 приложение зависает / ANR / 100% CPU
 */

/**
 * ✅ ПРАВИЛЬНО: state меняется ТОЛЬКО по событию
 *
 */
@Composable
fun GoodExample6() {
    var count by remember { mutableStateOf(0) }

    Column {
        Button(
            onClick = { count++ } // ✅ изменение по событию
        ) {
            Text("Увеличить")
        }

        Text("Count = $count") // безопасное чтение
    }
}