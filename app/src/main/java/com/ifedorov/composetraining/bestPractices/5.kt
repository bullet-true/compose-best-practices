package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * 5️⃣ Используй lambda-версии модификаторов для часто меняющихся состояний
 * Если значение меняется очень часто (каждый кадр),
 * передавай его в модификатор через lambda —
 * тогда Compose пропустит composition и layout и сделает только draw.
 *
 *
 *❌ Пример ПЛОХО (частые recomposition)
 * Что делаем
 *
 * Двигаем блок вниз при скролле
 */

@Composable
fun BadExample() {
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Spacer(Modifier.height(300.dp))

        val offsetDp = with(LocalDensity.current) {
            scrollState.value.toDp() // ❌ читаем state в composition
        }

        Box(
            Modifier
                .size(100.dp)
                .offset(y = offsetDp) // ❌ обычный offset
                .background(Color.Red)
        )

        Spacer(Modifier.height(1000.dp))
    }
}

/**
 * ❌ Что происходит
 *
 * scrollState.value меняется на каждом пикселе
 *
 * Compose:
 * пересобирает composable
 * пересчитывает layout
 * перерисовывает
 * 📉 дорого по производительности
 *
 *
 *✅ Пример ХОРОШО (lambda-модификатор)
 * Тот же UI, но правильно
 */

@Composable
fun GoodExample() {
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Spacer(Modifier.height(300.dp))

        Box(
            Modifier
                .size(100.dp)
                .offset {
                    // ✅ читаем scroll ТОЛЬКО в layout-фазе
                    IntOffset(
                        x = 0,
                        y = scrollState.value
                    )
                }
                .background(Color.Green)
        )

        Spacer(Modifier.height(1000.dp))
    }
}

/**
 * “Lambda-версии модификаторов позволяют читать часто меняющееся состояние на стадии
 * layout или draw, избегая лишних recomposition.”
 *
 * 📌 Когда ОБЯЗАТЕЛЬНО использовать lambda-модификаторы
 * скролл
 * анимации
 * жесты
 * offset / translation
 * alpha
 * rotation
 * scale
 * цвет
 */