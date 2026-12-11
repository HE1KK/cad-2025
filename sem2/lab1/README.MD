# Лабораторная работа №1. Введение в Spring Boot

**Цель работы:** получить практические навыки работы с фреймворком Spring Boot и разработать простое RESTful веб-приложение для хранения и обработки текстовых сообщений.

---

## 1. Создание и настройка проекта

Заготовка проекта была создана с помощью веб-сервиса [Spring Initializr](https://start.spring.io/) со следующими параметрами:

* **Project:** Maven
* **Language:** Java
* **Spring Boot:** 4.2.0
* **Group:** `com.example`
* **Artifact:** `demo`
* **Package name:** `com.example.demo`
* **Packaging:** Jar
* **Configuration:** Properties
* **Java:** 21
* **Dependencies:** Spring Web (`spring-boot-starter-webmvc`)

![Конфигурация проекта на сайте Spring Initializr](img/1.png)  
*Рисунок 1 - Конфигурация проекта на сайте Spring Initializr*

После генерации архив проекта был распакован и открыт в среде разработки IntelliJ IDEA. Главный класс приложения `DemoApplication.java` с аннотацией `@SpringBootApplication` и точкой входа `main` оставлен без изменений. После добавления контроллера и запуска приложение успешно развернулось на встроенном сервере Apache Tomcat на порту `8080`: корневой адрес `http://localhost:8080` возвращает приветствие `"Hello, World!"`, а маршрут `http://localhost:8080/messages` изначально возвращает пустой JSON-массив `[]`.

![Структура проекта и успешный запуск приложения](img/2.png)  
*Рисунок 2 - Структура проекта, успешный запуск Spring Boot на порту 8080 и ответ корневого маршрута (`GET /`)*

![Пустой список сообщений до добавления заметок](img/3.png)  
*Рисунок 3 - Пустой список сообщений (`[]`) по маршруту `GET /messages` на вкладке «Необработанные данные»*

---

## 2. Реализация базового контроллера и проверка CRUD-операций

В пакете `com.example.demo` был создан REST-контроллер `MessageController.java` с аннотацией `@RestController` и списком `ArrayList<String> userMessages` для хранения заметок в памяти.

В базовой части работы реализованы следующие обработчики HTTP-запросов:
* `GET /` (`helloWorld`) - возвращает приветственное сообщение `"Hello, World!"`;
* `GET /messages` (`getAllMessages`) - возвращает список всех сохраненных сообщений;
* `POST /messages` (`publishMessage`) - добавляет новое сообщение в список;
* `PUT /messages/{index}` (`updateMessage`) - обновляет текст сообщения по его индексу;
* `DELETE /messages/{index}` (`deleteMessage`) - удаляет сообщение по указанному индексу.

![Базовая реализация класса MessageController.java](img/4.png)  
*Рисунок 4 - Базовая реализация класса `MessageController.java`*

Для проверки работы API использовались запросы `Invoke-RestMethod` в терминале PowerShell и просмотр результата в браузере по адресу `http://localhost:8080/messages`.

**Добавление сообщения (`POST /messages`):**
```powershell
$message = "Your message here"
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body $message -ContentType "application/json"
```

![Добавление сообщения через POST-запрос](img/5.png)  
*Рисунок 5 - Добавление сообщения через POST-запрос (`POST /messages`) и проверка результата в браузере*

**Обновление сообщения по индексу (`PUT /messages/0`):**
```powershell
$index = 0
$message = "Updated message"
Invoke-RestMethod -Uri "http://localhost:8080/messages/$index" -Method Put -Body $message -ContentType "application/json"
```

![Изменение сообщения через PUT-запрос](img/6.png)  
*Рисунок 6 - Изменение сообщения по индексу через PUT-запрос (`PUT /messages/0`)*

**Удаление сообщения по индексу (`DELETE /messages/0`):**
```powershell
$index = 0
Invoke-RestMethod -Uri "http://localhost:8080/messages/$index" -Method Delete
```

![Удаление сообщения через DELETE-запрос](img/7.png)  
*Рисунок 7 - Удаление сообщения по индексу через DELETE-запрос (`DELETE /messages/0`)*

---

## 3. Выполнение дополнительного задания (Вариант №4)

**Задание:** добавить возможность ограничения количества сообщений, которые могут храниться в списке. Если список превышает заданный предел, старые сообщения должны удаляться.

**Реализация:**
1. В класс `MessageController` добавлено поле `private int maxMessages = 3;`, задающее начальный предел количества хранимых сообщений.
2. В метод `publishMessage` добавлена проверка: если размер списка `userMessages.size()` достигает или превышает `maxMessages`, перед добавлением новой заметки удаляется самый старый элемент с индексом `0` (`userMessages.remove(0)`).
3. Добавлены два новых метода для управления лимитом во время работы сервера:
   * `getMaxMessages()` (`GET /messages/limit`) - возвращает текущее значение лимита;
   * `setMaxMessages(int limit)` (`PUT /messages/limit/{limit}`) - проверяет, что новый лимит больше нуля, обновляет значение `maxMessages` и в цикле `while` удаляет лишние старые сообщения, если текущий размер списка превышает новый предел.

### Итоговый код `MessageController.java`

```java
package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

    private List<String> userMessages = new ArrayList<>();
    private int maxMessages = 3;

    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public List<String> getAllMessages() {
        return userMessages;
    }

    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        if (userMessages.size() >= maxMessages) {
            userMessages.remove(0);
        }
        userMessages.add(message);
        return "Message published successfully!";
    }

    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    @GetMapping("/messages/limit")
    public int getMaxMessages() {
        return maxMessages;
    }

    @PutMapping("/messages/limit/{limit}")
    public String setMaxMessages(@PathVariable int limit) {
        if (limit <= 0) {
            return "Limit must be greater than 0!";
        }
        maxMessages = limit;
        while (userMessages.size() > maxMessages) {
            userMessages.remove(0);
        }
        return "Limit updated to " + maxMessages;
    }
}
```

### Проверка работы дополнительного задания

При установленном лимите `3` были последовательно отправлены 4 сообщения (`Message 1` – `Message 4`):

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "Message 1" -ContentType "application/json"
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "Message 2" -ContentType "application/json"
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "Message 3" -ContentType "application/json"
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "Message 4" -ContentType "application/json"
```

В результате самое старое сообщение `"Message 1"` было автоматически удалено, а в списке остались три последних сообщения.

![Проверка автоматического удаления старого сообщения при превышении лимита](img/8.png)  
*Рисунок 8 - Проверка ограничения количества сообщений: автоматическое удаление самого старого сообщения при превышении лимита (3 сообщения)*

Затем лимит был уменьшен до `2` через PUT-запрос, после чего новое значение проверено по маршруту `GET /messages/limit`:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/messages/limit/2" -Method Put
```

![Изменение и проверка нового лимита сообщений](img/9.png)  
*Рисунок 9 - Изменение лимита сообщений до 2 (`PUT /messages/limit/2`) и проверка нового значения (`GET /messages/limit`)*

После обновления страницы `http://localhost:8080/messages` в списке остались только два последних сообщения (`"Message 3"` и `"Message 4"`), а `"Message 2"` удалилось автоматически.

![Обновленный список сообщений после уменьшения лимита](img/10.png)  
*Рисунок 10 - Обновленный список сообщений после уменьшения лимита до 2*

---

## 4. Вывод

В ходе лабораторной работы было создано и запущено базовое веб-приложение на базе Spring Boot и Maven. Изучены структура проекта, работа встроенного сервера Tomcat, аннотации контроллера (`@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`) и тестирование REST API через PowerShell и браузер. Реализованы базовые операции CRUD над списком сообщений, а также выполнен 4-й вариант дополнительного задания - механизм ограничения количества хранимых сообщений с автоматическим удалением устаревших записей и возможностью управления лимитом через API.