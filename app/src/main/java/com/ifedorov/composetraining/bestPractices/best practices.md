
---

# 🧠 Jetpack Compose — Best Practices

---

## 1️⃣ **Не считай лишнее — используй `remember`**

### ❌ Плохо

```kotlin
Text(items.sorted().joinToString())
```

Сортировка выполняется **при каждой перерисовке**

### ✅ Хорошо

```kotlin
val sortedItems = remember(items) {
    items.sorted()
}

Text(sortedItems.joinToString())
```

### 🧠 Формула в голове

> **Если вычисление дорогое — кэшируй**

---

## 2️⃣ **Всегда указывай `key` в LazyColumn**

### ❌ Плохо

```kotlin
items(items) { item -> ... }
```

Compose связывает состояние **по позиции**

### ✅ Хорошо

```kotlin
items(
    items = items,
    key = { it.id }
) { item -> ... }
```

### 🧠 Формула

> **Нет key → состояние прыгает**

---

## 3️⃣ **Используй `derivedStateOf`, если state часто меняется**

### ❌ Плохо

```kotlin
val showButton = listState.firstVisibleItemIndex > 0
```

Перерисовка **на каждый пиксель скролла**

### ✅ Хорошо

```kotlin
val showButton by remember {
    derivedStateOf {
        listState.firstVisibleItemIndex > 0
    }
}
```

### 🧠 Формула

> **Меняется часто → derivedStateOf**

---

## 4️⃣ **Читай state как можно ПОЗЖЕ (defer reads)**

### ❌ Плохо

```kotlin
Title(scroll.value)
```

Перерисовывается **всё**

### ✅ Хорошо

```kotlin
Title { scroll.value }
```

State читается **там, где реально нужен**

### 🧠 Формула

> **Не тащи state вверх — передай лямбду**

---

## 5️⃣ **Для часто меняющихся значений — lambda-модификаторы**

### ❌ Плохо

```kotlin
Modifier.offset(y = offset.dp)
```

Каждое изменение → recomposition

### ✅ Хорошо

```kotlin
Modifier.offset {
    IntOffset(0, offset)
}
```

Чтение в **layout / draw фазе**

### 🧠 Формула

> **Часто меняется → lambda-modifier**

---

## 6️⃣ **НИКОГДА не пиши в state во время composition**

### ❌ Плохо (backwards write)

```kotlin
Text("$count")
count++
```

🔥 бесконечная рекомпозиция

### ✅ Хорошо

```kotlin
Button(onClick = { count++ }) { ... }
```

### 🧠 Формула

> **UI читает state, события — меняют**

---

> **Compose — это однонаправленный поток данных:
> State → UI, а не наоборот.**

---


```
remember        — не считай лишнее
key             — состояние не прыгает
derivedStateOf  — меньше рекомпозиций
lambda          — читай state позже
lambda modifier — быстрее UI
no backwards    — никаких бесконечных циклов
```

---



---

# 1️⃣ `remember` — кешируем дорогие вычисления

## ❌ Плохой пример (частая ошибка)

```kotlin
@Composable
fun NumbersScreen(numbers: List<Int>) {
    Column {
        Text("Четные числа:")

        // ❌ сортировка и фильтрация при КАЖДОЙ рекомпозиции
        val evenSortedNumbers = numbers
            .filter { it % 2 == 0 }
            .sortedDescending()

        evenSortedNumbers.forEach {
            Text(text = it.toString())
        }
    }
}
```

### Что происходит под капотом

* Любая рекомпозиция (`State`, скролл, анимация)
* `filter + sortedDescending` выполняются заново
* Если список большой → **лаги**

---

## ✅ Правильный пример с `remember`

```kotlin
@Composable
fun NumbersScreen(numbers: List<Int>) {
    val evenSortedNumbers = remember(numbers) {
        numbers
            .filter { it % 2 == 0 }
            .sortedDescending()
    }

    Column {
        Text("Четные числа:")
        evenSortedNumbers.forEach {
            Text(text = it.toString())
        }
    }
}
```

### Почему это правильно

* `remember(numbers)` — ключ
* Пока `numbers` **не изменился**, вычисление не повторяется
* UI просто переиспользует результат

🧠 **Правило**

> Всё, что дороже `if`, — кандидат на `remember`

---

# 2️⃣ `key` в `LazyColumn` — чтобы элементы не «перепутались»

## ❌ Классическая проблема

```kotlin
@Composable
fun TodoList(todos: List<Todo>) {
    LazyColumn {
        items(todos) { todo ->
            TodoRow(todo)
        }
    }
}
```

```kotlin
data class Todo(
    val id: Long,
    val title: String
)
```

### Сценарий бага

1. Список отсортирован по дате
2. Нижний элемент обновился → стал первым
3. Все элементы сдвинулись
4. Compose думает:

   > «Это новые элементы»

➡ **Перерисовывается весь список**

---

## ✅ Правильный вариант с `key`

```kotlin
@Composable
fun TodoList(todos: List<Todo>) {
    LazyColumn {
        items(
            items = todos,
            key = { todo -> todo.id } // ✅ стабильный ключ
        ) { todo ->
            TodoRow(todo)
        }
    }
}
```

### Что изменилось

* Compose сравнивает `id`
* Понимает: элемент тот же, просто позиция другая
* **Нет лишних рекомпозиций**

---

## 💥 Классический баг без `key` (очень любят на собесе)

```kotlin
@Composable
fun EditableList(items: List<String>) {
    LazyColumn {
        items(items) { item ->
            var text by remember { mutableStateOf(item) }

            TextField(
                value = text,
                onValueChange = { text = it }
            )
        }
    }
}
```

🔴 Вводишь текст → список обновился → текст «переехал» в другую строку

### Исправление

```kotlin
items(
    items = items,
    key = { it } // или id
)
```

---

# 3️⃣ `derivedStateOf` — не реагируй на каждый пиксель

## ❌ Плохой пример

```kotlin
@Composable
fun ScrollScreen() {
    val listState = rememberLazyListState()

    val showButton = listState.firstVisibleItemIndex > 0

    Box {
        LazyColumn(state = listState) {
            items(100) {
                Text("Item $it")
            }
        }

        if (showButton) {
            Button(onClick = { /* scroll up */ }) {
                Text("Наверх")
            }
        }
    }
}
```

### В чём проблема

* `firstVisibleItemScrollOffset` меняется **каждый пиксель**
* `listState` дергается постоянно
* Рекомпозиция идёт **даже когда индекс не меняется**

---

## ✅ Правильный вариант

```kotlin
@Composable
fun ScrollScreen() {
    val listState = rememberLazyListState()

    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0
        }
    }

    Box {
        LazyColumn(state = listState) {
            items(100) {
                Text("Item $it")
            }
        }

        if (showButton) {
            Button(onClick = { /* scroll up */ }) {
                Text("Наверх")
            }
        }
    }
}
```

### Почему это работает

* Compose следит **за результатом**
* Пока `true/false` не изменился — **рекомпозиции нет**

🧠 **Правило**

> derivedStateOf — «анти-дребезг» для UI

---

# 4️⃣ Defer reads — откладываем чтение состояния

## ❌ Плохо: читаем state слишком рано

```kotlin
@Composable
fun ProfileScreen() {
    val scroll = rememberScrollState()

    Column {
        Header(scroll.value) // ❌ читаем тут
        Content(scroll)
    }
}
```

➡ любое изменение `scroll` → рекомпозируется **весь ProfileScreen**

---

## ✅ Хорошо: передаём лямбду

```kotlin
@Composable
fun ProfileScreen() {
    val scroll = rememberScrollState()

    Column {
        Header { scroll.value } // ✅
        Content(scroll)
    }
}
```

```kotlin
@Composable
fun Header(scrollProvider: () -> Int) {
    val offset = scrollProvider()
    Text(
        text = "Profile",
        modifier = Modifier.offset(y = offset.dp)
    )
}
```

### Результат

* Родитель **не читает состояние**
* Рекомпозируется только `Header`

---

# 5️⃣ Чтение state в layout / draw, а не в composition

## ❌ Плохо (composition)

```kotlin
val color by animateColorAsState(Color.Red)

Box(
    Modifier
        .size(100.dp)
        .background(color)
)
```

* цвет меняется каждый кадр
* рекомпозиция каждый кадр

---

## ✅ Хорошо (draw phase)

```kotlin
val color by animateColorAsState(Color.Red)

Box(
    Modifier
        .size(100.dp)
        .drawBehind {
            drawRect(color)
        }
)
```

### Что происходит

| Фаза        | Было | Стало |
| ----------- | ---- | ----- |
| Composition | ✅    | ❌     |
| Layout      | ✅    | ❌     |
| Draw        | ✅    | ✅     |

🔥 **Огромный прирост производительности**

---

# 6️⃣ Backwards write — бесконечная рекомпозиция

## ❌ Убийственный пример

```kotlin
@Composable
fun BadCounter() {
    var count by remember { mutableIntStateOf(0) }

    Text("Count: $count")

    count++ // ❌ запись после чтения
}
```

### Что произойдёт

* Compose читает `count`
* Потом ты его меняешь
* Compose думает, что state устарел
* Запускает новую рекомпозицию
* И так **бесконечно**

---

## ✅ Правильно

```kotlin
@Composable
fun GoodCounter() {
    var count by remember { mutableIntStateOf(0) }

    Button(onClick = { count++ }) {
        Text("Count: $count")
    }
}
```

🧠 **Железное правило**

> ❗ В composition — ТОЛЬКО чтение
> ❗ Запись — только в событиях

---

# 🧠 Финальная ментальная модель Compose

```text
Composable = декларация
State = триггер
remember = кеш
key = идентичность
derivedStateOf = фильтр
lambda modifier = оптимизация фаз
backwards write = смерть
```

---