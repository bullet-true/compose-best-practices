
---

# 1. Сначала главное: как Compose вообще думает

Compose решает **один вопрос**:

> ❓ *Нужно ли мне заново выполнять этот composable или можно его пропустить?*

Чтобы ответить, Compose проверяет:

1. **Изменилось ли состояние?**
2. **Можно ли доверять параметрам composable?**

Вся статья — именно про **доверие к параметрам**.

---

# 2. Recomposition — что это НА САМОМ ДЕЛЕ

### Простыми словами

**Recomposition** — это:

> повторный запуск composable-функции, потому что *что-то могло измениться*

Важно:

* Compose **не знает**, что изменилось
* он действует **осторожно**

> Лучше перерисовать лишний раз, чем не перерисовать когда нужно

---

# 3. Skippable — «можно ли ПРОПУСТИТЬ функцию»

### Простое определение

**Skippable composable** — это функция, которую Compose **может НЕ вызывать**, если:

* все её параметры **точно такие же**, как в прошлый раз

---

## Пример без Compose

```kotlin
fun drawUser(name: String) {
    println(name)
}
```

Если `name` не изменился — **нет смысла** снова вызывать `drawUser`.

Compose делает то же самое, но:

* только если **уверен**, что `name` не изменился

---

## В Compose

```kotlin
@Composable
fun UserName(name: String) {
    Text(name)
}
```

Если `name` не менялся → `UserName` **можно пропустить**

✔️ **Skippable**

---

## Когда composable НЕ skippable

```kotlin
@Composable
fun User(user: User) {
    Text(user.name)
}
```

Если Compose **не уверен**, что `user` не изменился →
❌ он **всегда будет вызывать** `User`

---

# 4. Почему Compose «не уверен»

Compose **НЕ смотрит внутрь объектов во время работы**
Он решает это **на этапе компиляции**

Он спрашивает:

> «Может ли этот объект измениться так, что я об этом не узнаю?»

Если ответ «да» → **нельзя пропускать**

---

# 5. Immutable — «это НИКОГДА не меняется»

### Самое простое и важное понятие

**Immutable** значит:

> Объект **не может измениться после создания**

### Пример

```kotlin
data class User(
    val name: String,
    val age: Int
)
```

* все поля `val`
* все типы (`String`, `Int`) тоже immutable

✔️ **Immutable**

Compose думает так:

> «Если ссылка та же — значит данные те же»

---

## Почему immutable = безопасно

```kotlin
val user1 = User("Igor", 30)
val user2 = user1.copy(age = 31)
```

Ты **не меняешь объект**, ты создаёшь новый.

Compose это обожает ❤️

---

# 6. Mutable объект = опасность

```kotlin
data class User(
    var name: String,
    var age: Int
)
```

Теперь возможно:

```kotlin
user.age = 40
```

❌ ссылка та же
❌ данные изменились
❌ Compose НЕ УЗНАЛ

👉 **Нельзя пропускать composable**

---

# 7. Stable — «может меняться, НО Compose знает об этом»

### Это самый сложный термин, но логика простая

**Stable** значит:

> Объект может изменяться,
> НО при каждом изменении Compose получает уведомление

---

## Пример Stable

```kotlin
class Counter {
    var value by mutableStateOf(0)
}
```

Почему это stable:

* `mutableStateOf` — часть Compose
* любое изменение → Compose знает

---

## Почему это важно

```kotlin
@Composable
fun CounterView(counter: Counter) {
    Text(counter.value.toString())
}
```

Compose:

* знает, **когда value меняется**
* может корректно перерисовать UI

✔️ **Stable**

---

# 8. Итог по типам (очень важно)

| Тип       | Что это значит                       |
| --------- | ------------------------------------ |
| Immutable | Никогда не меняется                  |
| Stable    | Может меняться, но Compose уведомлён |
| Unstable  | Может меняться, Compose НЕ знает     |

---

# 9. Restartable — «откуда начать рекомпозицию»

### Очень простая идея

Compose не перерисовывает **всё приложение**
Он ищет:

> «Где ближайшее место, откуда можно начать заново?»

Это и есть **restartable composable**

---

## Пример

```kotlin
@Composable
fun Screen() {
    Column {
        Header()
        Content()
        Footer()
    }
}
```

Если `Content` читает state:

* Compose **перезапустит Screen**
* но будет пытаться **пропускать** Header / Footer

---

## Почему `Row`, `Column` не restartable

Потому что они `inline`

После компиляции:

* это **не функции**
* туда нельзя «прыгнуть» при рекомпозиции

---

# 10. Как всё связано (ключевая схема)

```
State изменился
   ↓
Compose ищет restartable composable
   ↓
Он перезапускается
   ↓
Каждый вложенный composable:
   ├─ skippable + stable → ПРОПУСК
   └─ unstable → ПЕРЕРИСОВКА
```

---

# 11. Почему List / Set / Map — всегда unstable

```kotlin
val users: List<User>
```

Даже если:

* `val`
* ты не меняешь список

Compose думает:

> «А вдруг это mutableList под интерфейсом List?»

❌ нельзя доверять
❌ unstable

---

# 12. Почему это вообще сделано ТАК СТРОГО

Потому что:

* ошибка рекомпозиции = **невоспроизводимые баги**
* пропущенная перерисовка хуже лишней перерисовки

Compose выбирает:

> **Корректность > производительность**

---

# 13. Главное, что тебе нужно запомнить

### Если коротко:

1. **Skippable** — можно ли пропустить вызов функции
2. **Restartable** — откуда начать рекомпозицию
3. **Immutable** — объект никогда не меняется
4. **Stable** — объект меняется, но Compose знает
5. **List / var / внешние модули** → unstable

---


# Ниже — **самые типичные и реально встречающиеся ошибки в Jetpack Compose-проектах**, из-за которых:

* растёт количество рекомпозиций
* composable не пропускаются (not skipped)
* появляются «странные» лаги без очевидной причины

Я буду показывать **❌ как делают часто** → **✅ как правильно** → **почему это важно**.

---

# 1. `var` в параметрах composable

## ❌ Ошибка

```kotlin
data class User(
    var name: String,
    var age: Int
)

@Composable
fun UserCard(user: User) {
    Text(user.name)
}
```

### Что происходит

* `User` → **unstable**
* `UserCard` → **никогда не skippable**
* любая рекомпозиция родителя → перерисовка

---

## ✅ Правильно

```kotlin
data class User(
    val name: String,
    val age: Int
)
```

или если нужна мутабельность:

```kotlin
class User(
    val name: String,
    var age by mutableStateOf(0)
)
```

### Почему

Compose **видит изменения** через `mutableStateOf`

---

# 2. Передача `List / Set / Map` напрямую

## ❌ Ошибка №1 по популярности

```kotlin
@Composable
fun UserList(users: List<User>) {
    LazyColumn {
        items(users) { user ->
            UserItem(user)
        }
    }
}
```

### Даже если:

* `List` не меняется
* `User` immutable

❌ `users` = unstable
❌ `UserList` не skippable

---

## ✅ Варианты решения

### ✔️ Лучший вариант — immutable collections

```kotlin
fun UserList(users: ImmutableList<User>)
```

---

### ✔️ UI-wrapper

```kotlin
@Immutable
class UserListUiModel(
    val users: List<User>
)
```

---

### ❌ Плохая идея (но часто делают)

```kotlin
@Composable
fun UserList(users: List<User>) // unstable
```

---

# 3. Лямбды, создаваемые на каждой рекомпозиции

## ❌ Ошибка

```kotlin
Button(
    onClick = { viewModel.onUserClick(user.id) }
) {
    Text("Click")
}
```

### Что происходит

* новая лямбда **каждую рекомпозицию**
* параметр меняется → composable не skippable

---

## ✅ Правильно

```kotlin
val onClick = remember(user.id) {
    { viewModel.onUserClick(user.id) }
}

Button(onClick = onClick) {
    Text("Click")
}
```

---

## Почему

Compose сравнивает **ссылки**, а не код лямбды

---

# 4. Чтение State слишком высоко в дереве

## ❌ Ошибка

```kotlin
@Composable
fun Screen(viewModel: VM) {
    val state by viewModel.state.collectAsState()

    Column {
        Header()
        Content(state)
        Footer()
    }
}
```

### Проблема

* любое изменение state →
* **перерисовывается всё**: Header, Footer

---

## ✅ Правильно

```kotlin
@Composable
fun Screen(viewModel: VM) {
    Column {
        Header()
        ContentContainer(viewModel)
        Footer()
    }
}

@Composable
fun ContentContainer(viewModel: VM) {
    val state by viewModel.state.collectAsState()
    Content(state)
}
```

---

## Почему

Чем **ниже читается State**, тем **меньше рекомпозиций**

---

# 5. Отсутствие `key` в списках

## ❌ Ошибка

```kotlin
LazyColumn {
    items(users) { user ->
        UserItem(user)
    }
}
```

### Что может случиться

* элементы «прыгают»
* состояние теряется
* лишние рекомпозиции

---

## ✅ Правильно

```kotlin
LazyColumn {
    items(
        items = users,
        key = { it.id }
    ) { user ->
        UserItem(user)
    }
}
```

---

# 6. Побочные эффекты прямо в composable

## ❌ Критическая ошибка

```kotlin
@Composable
fun Screen() {
    viewModel.loadData() // ❌
}
```

### Почему плохо

* вызывается **при каждой рекомпозиции**
* может вызвать бесконечный цикл

---

## ✅ Правильно

```kotlin
@Composable
fun Screen() {
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }
}
```

---

# 7. `remember` без ключей

## ❌ Ошибка

```kotlin
val filtered = remember {
    users.filter { it.isActive }
}
```

### Проблема

* `users` меняется
* `filtered` — нет

---

## ✅ Правильно

```kotlin
val filtered = remember(users) {
    users.filter { it.isActive }
}
```

---

# 8. Mutable объекты без Compose state

## ❌ Ошибка

```kotlin
class Counter {
    var value = 0
}
```

```kotlin
@Composable
fun CounterView(counter: Counter) {
    Text(counter.value.toString())
}
```

### Проблема

* Compose **не узнает** об изменении

---

## ✅ Правильно

```kotlin
class Counter {
    var value by mutableStateOf(0)
}
```

---

# 9. Попытка сделать skippable всё подряд

## ❌ Ошибка мышления

> «Надо чтобы все composable были skippable»

---

## ✅ Реальность

Не нужно оптимизировать:

* маленькие composable
* статический UI
* composable-контейнеры

> **Сначала измеряй → потом оптимизируй**

---

# 10. Игнорирование Compiler Reports

## ❌ Ошибка

* «UI лагает, но почему — не ясно»

---

## ✅ Правильно

```bash
./gradlew assembleRelease -PcomposeCompilerReports=true
```

Смотри:

* `unstable параметры`
* `not skippable composable`

---

# Краткая таблица

| Ошибка                     | Последствие          |
| -------------------------- | -------------------- |
| `var` в моделях            | unstable             |
| `List<T>` в параметрах     | not skippable        |
| Лямбды без remember        | лишние рекомпозиции  |
| State читается высоко      | перерисовывается всё |
| Нет key в списках          | баги UI              |
| Эффекты без LaunchedEffect | циклы                |
| Нет compiler reports       | слепая отладка       |

---