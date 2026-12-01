# Добавляем обработку ошибок в Catsgram

Проект Catsgram растёт, и к нему появилось ещё одно требование — сообщения об ошибках должны отображаться в едином формате:

```json
{
    "error": "описание ошибки"
}
```

## Исключение `ParameterNotValidException`

Откройте проект и создайте исключение `ParameterNotValidException`, унаследовав его от `IllegalArgumentException`. В исключение добавьте строковые поля `parameter` и `reason`. Также добавьте конструктор с параметрами `parameter` и `reason`.

## Проверка параметров в `PostController`

Доработайте метод `findAll` в `PostController`. Добавьте проверку параметров строки запроса:

* параметр `sort` должен содержать корректное значение;
* параметр `size` должен быть больше нуля;
* параметр `from` не может быть меньше нуля.

Если какой-либо из параметров не соответствует условиям, необходимо генерировать исключение `ParameterNotValidException` с названием ошибочного поля и причиной ошибки.

Например, если значение `size` меньше нуля, должно быть проброшено исключение, в котором поле `parameter` содержит значение `"size"`, а поле `reason` — значение `"Некорректный размер выборки. Размер должен быть больше нуля"`.

## Обработчик ошибок `ErrorHandler`

В пакет `ru.yandex.practicum.catsgram.controller` добавьте класс `ErrorHandler` — обработчик ошибок. При ошибках должен возвращаться объект `ErrorResponse`.

Добавьте логику по обработке исключений:

| Исключение | Код ответа | Поле `error` |
|---|---|---|
| `NotFoundException` | `404 Not Found` | сообщение из исключения |
| `DuplicatedDataException` | `409 Conflict` | сообщение из исключения |
| `ConditionsNotMetException` | `422 Unprocessable Entity` | сообщение из исключения |
| `ParameterNotValidException` | `400 Bad Request` | `Некорректное значение параметра <parameter>: <reason>` |
| любое другое (`Throwable`) | `500 Internal Server Error` | `"Произошла непредвиденная ошибка."` |

Для `ParameterNotValidException` вместо `<parameter>` и `<reason>` подставляются соответствующие значения из исключения.

## Подсказки

* Чтобы возвращать указанный формат ошибки, можно завести отдельный класс `ErrorResponse` с полем `error`. А в методах по обработке ошибки указать `ErrorResponse` в качестве возвращаемого типа.
* В классе `ErrorHandler` не забудьте поставить аннотацию `@RestControllerAdvice`.
* Над методом по обработке ошибок необходимо поставить аннотацию `@ExceptionHandler`.
* Вернуть код ответа можно с помощью аннотации `@ResponseStatus(код ответа)` над методом-обработчиком исключения.
* Выбрасывание исключений с соответствующим полем можно сделать, например, следующим образом:

```java
  SortOrder sortOrder = SortOrder.from(sort);
  if (sortOrder == null) {
      throw new ParameterNotValidException("sort", "Получено: " + sort + " должно быть: ask или desc");
  }
  if (size <= 0) {
      throw new ParameterNotValidException("size", "Размер должен быть больше нуля");
  }
  
  if (from < 0) {
      throw new ParameterNotValidException("from", "Начало выборки должно быть положительным числом");
  }
  