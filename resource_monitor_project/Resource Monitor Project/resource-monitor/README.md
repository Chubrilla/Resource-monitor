# Resource Monitor

## Что тут есть

- вход по логину и паролю через MySQL
- проверка RAM
- проверка дисков
- настройка порогов
- порог можно выбрать в `%` или в `ГБ`
- логи
- сохранение сессии
- работа через трей

## Что использовал

- Java 17
- JavaFX 17
- Maven
- MySQL

## Как запустить готовую версию

Проект собран в `.exe`.

Файл лежит тут:

`dist/ResourceMonitor/ResourceMonitor.exe`

Но важно `.exe` нужна вся папка `dist/ResourceMonitor`.

## Как запустить проект из кода

Сначала надо проверить, что у вас именно Java 17.

Проверить можно так:

```powershell
java -version
javac -version
```

Если у вас другая версия JDK то можно временно переключиться на 17.

Дальше сборка:

```powershell
mvn -DskipTests package
```

Запуск:

```powershell
mvn javafx:run
```


## База данных

Сейчас подключение к базе в коде прописано так:

- URL: `jdbc:mysql://localhost:3306/resource_monitor_db`
- user: `root`
- password: `root`

SQL файлы лежат тут:

- `sql/create_database.sql`
- `sql/insert_test_user.sql`

Что надо сделать:

1. Запустить `sql/create_database.sql`
2. Потом запустить `sql/insert_test_user.sql`

Тестовый пользователь:

- login: `test`
- password: `test`

## Где лежат настройки и логи

Приложение создаёт папку:

`%USERPROFILE%\resource-monitor-data`

Там лежат:

- `settings.properties` - настройки
- `session.properties` - сессия
- `logs\YYYY-MM-DD.log` - логи по дням

## Как работает программа

- сначала открывается окно входа
- если сессия уже была сохранена, приложение это увидит
- потом можно открыть настройки и задать пороги
- после запуска программа может работать через трей
- фоновый мониторинг работает по будням с `07:00` до `20:00`
- если нажать кнопку ручной проверки, проверка идёт сразу

## Структура проекта

- `src/main/java` - основной код
- `src/main/resources/fxml` - fxml формы
- `sql` - sql скрипты
- `target` - то, что собирает maven
- `dist` - готовая версия приложения
