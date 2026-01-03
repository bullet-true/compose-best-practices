package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * 3️⃣ derivedStateOf — меньше пересозданий при часто меняющемся состоянии
 *
 * Что делает derivedStateOf:
 * derivedStateOf используется, когда у нас есть сложное состояние, которое зависит от другого состояния,
 * и мы не хотим, чтобы вся UI пересоздавалась при каждом изменении исходного состояния.
 *
 * Проще говоря:
 * Есть быстро меняющееся состояние (например, скролл, анимация).
 * Нам нужна производная информация, но не хочется, чтобы UI пересоздавался каждую миллисекунду.
 * derivedStateOf кэширует результат и пересчитывает его только когда изменяется зависимость.
 */

@Composable
fun MessagesScreen(paddingValues: PaddingValues) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // ✅ derivedStateOf следит за состоянием firstVisibleItemIndex
    val showButton by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Box(modifier = Modifier.padding(paddingValues)) {
        LazyColumn(state = listState) {
            items(100) { index ->
                Text("Message #$index", modifier = Modifier.padding(8.dp), fontSize = 30.sp)
            }
        }

        // Кнопка появляется только когда scroll > 0
        if (showButton) {
            Button(
                onClick = {
                    // Прокрутка наверх
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Text("Scroll to Top")
            }
        }
    }
}

/**
 *
 *🔹 Что происходит:
 *
 * listState.firstVisibleItemIndex меняется каждый пиксель прокрутки.
 *
 * Если мы просто написали бы:
 * val showButton = listState.firstVisibleItemIndex > 0
 * → Compose будет пересоздавать все элементы Box на каждый пиксель прокрутки → плохо для производительности.
 *
 * С derivedStateOf:
 * Compose понимает, что UI нужно пересоздавать только когда firstVisibleItemIndex пересек границу 0.
 * Мелкие изменения скролла не вызывают лишнего пересоздания.
 *
 * ✅ Результат: UI плавный, меньше работы для Compose.
 *
 *
 *
 */