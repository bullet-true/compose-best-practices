package com.ifedorov.composetraining.bestPractices

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.sp

/**
 * 1️⃣ remember — кеширование результатов вычислений
 *
 * 🔹 Что делает remember:
 * remember позволяет запомнить результат вычисления между пересозданиями Composable,
 * чтобы не выполнять дорогие операции каждый раз.
 *
 * Composable может вызываться много раз, например, при каждой анимации или обновлении состояния.
 *
 * Всё, что ты пишешь внутри функции, по умолчанию будет пересчитано на каждый recomposition.
 *
 * Если операция дорогая, это снижает производительность.
 *
 * remember решает эту проблему: вычисление происходит только один раз, пока Composable жив.
 */

@Composable
fun ContactListWithRemember(contacts: List<Contact>, paddingValues: PaddingValues) {
    // ✅ сортируем список только если contacts изменились
    val sortedContacts = remember(contacts) {
        println("Sorting contacts...") // для наглядности
        contacts.sortedBy { it.name }
    }

    LazyColumn(modifier = Modifier.padding(paddingValues)) {
        items(sortedContacts) { contact ->
            Text("${contact.name}, ${contact.age}", fontSize = 30.sp)
        }
    }
}

/**
 * Что происходит:
 *
 * При первом вызове ContactListWithRemember выполняется сортировка.
 * Пока contacts не изменяются, Compose использует cached список, пересортировки нет.
 * Это экономит ресурсы, особенно если список большой или Composable часто пересоздаётся.
 */

//--------------------------------------------------------------------------------------------------

// ❌ Composable без remember (плохо)
//@Composable
//fun ContactListWithoutRemember(contacts: List<Contact>) {
//    LazyColumn {
//        // ❌ сортировка выполняется при каждом recomposition!
//        val sortedContacts = contacts.sortedBy { it.name }
//        items(sortedContacts) { contact ->
//            Text("${contact.name}, ${contact.age}")
//        }
//    }
//}

/**
 * Что происходит:
 * Composable пересоздаётся при любом изменении состояния выше по дереву.
 * Список снова сортируется заново.
 * Если список большой → лишние вычисления → тормозит UI.
 */

//--------------------------------------------------------------------------------------------------

// ✅ Пример с интерактивностью (меняем список)
@Composable
fun ContactScreen() {
    var contacts by remember {
        mutableStateOf(
            listOf(
                Contact("Alice", 25),
                Contact("Bob", 30),
                Contact("Charlie", 20),
                Contact("David", 28)
            )
        )
    }

    Column {
        // Кнопка добавляет нового человека
        Button(onClick = {
            contacts = contacts + Contact("Zara", 22)
        }, modifier = Modifier.padding(8.dp)) {
            Text("Add Zara")
        }

        // Показываем отсортированный список
        ContactListWithRemember(
            contacts, paddingValues = PaddingValues(),
        )
    }
}

/**
 * Что происходит:
 *
 * При клике на "Add Zara":
 * contacts изменился → remember пересчитает сортировку.
 * При других recomposition (например, прокрутка списка) → сортировка не выполняется лишний раз.
 */

//--------------------------------------------------------------------------------------------------
data class Contact(val name: String, val age: Int)

//--------------------------------------------------------------------------------------------------

/**
 * 💡 Вывод:
 *
 * remember помогает кэшировать дорогие вычисления.
 *
 * Использовать его стоит для:
 * сортировок, фильтров;
 * больших списков данных;
 * любых вычислений, которые не зависят от каждого пересоздания UI.
 */