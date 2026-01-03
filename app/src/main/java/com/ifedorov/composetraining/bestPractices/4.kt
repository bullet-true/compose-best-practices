package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 4️⃣ Читай состояние как можно позже (defer reads)
 *🔹 Идея простыми словами
 *
 * Compose пересоздаёт (recompose) всё, где было прочитано состояние.
 *
 * 👉 Если ты читаешь состояние слишком рано и слишком высоко,
 * Compose будет пересоздавать много лишнего UI.
 *
 * Defer reads = читать состояние как можно ближе к месту, где оно реально используется.
 *
 *
 *❌ ПЛОХО: состояние читается слишком рано
 * Сценарий
 *
 * У нас есть экран:
 * сверху TopBar
 * снизу список
 * TopBar меняет прозрачность при скролле
 *
 * Код (НЕОПТИМАЛЬНЫЙ)
 */
@Composable
fun BadScrollScreen() {
    val scrollState = rememberScrollState()

    // ❌ ЧИТАЕМ СОСТОЯНИЕ СРАЗУ
    val alpha = if (scrollState.value > 100) 0.5f else 1f

    Column {
        TopBar(alpha = alpha)

        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .fillMaxSize()
        ) {
            repeat(100) {
                Text(
                    text = "Item $it",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun TopBar(alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.Blue.copy(alpha = alpha))
    ) {
        Text("TopBar", color = Color.White, modifier = Modifier.align(Alignment.Center))
    }
}

/**
 * ❌ Что здесь не так
 *
 * scrollState.value меняется каждый пиксель
 * Он читается в BadScrollScreen
 * Compose пересобирает ВЕСЬ Column:
 * TopBar
 * список
 * все Text
 * 📉 Производительность падает
 *
 *
 *
 * ✅ ХОРОШО: defer reads через лямбду
 * Мы откладываем чтение scrollState
 */

@Composable
fun GoodScrollScreen() {
    val scrollState = rememberScrollState()

    Column {
        // ✅ ПЕРЕДАЁМ ЛЯМБДУ
        TopBar(scrollProvider = { scrollState.value })

        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .fillMaxSize()
        ) {
            repeat(100) {
                Text(
                    text = "Item $it",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun TopBar(scrollProvider: () -> Int) {
    // ✅ СОСТОЯНИЕ ЧИТАЕТСЯ ТОЛЬКО ЗДЕСЬ
    val alpha = if (scrollProvider() > 100) 0.5f else 1f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color.Blue.copy(alpha = alpha))
    ) {
        Text("TopBar", color = Color.White, modifier = Modifier.align(Alignment.Center))
    }
}

/**
 * ✅ Что улучшилось
 *
 * scrollState.value читается ТОЛЬКО в TopBar
 * При скролле:
 * ❌ список НЕ пересобирается
 * ✅ пересобирается ТОЛЬКО TopBar
 * 📈 UI становится заметно плавнее
 */