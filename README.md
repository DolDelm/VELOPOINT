# VELOPOINT — прокат велосипедов

Продолжение проекта Java 17 / Swing / MySQL / JDBC с консольной и графической версиями.

## Требования
- JDK 17+; Maven 3.9+; MySQL Server.
- Нужна база `bicycle_rental` и таблицы `customers`, `bicycles`, `rentals`.

## Первый запуск MySQL
В MySQL Workbench выполните **database.sql** один раз. Если база уже создана из предыдущей версии, **не запускайте его повторно** — схема не изменена. Файл `update_existing_database.sql` поясняет отсутствие миграции.

## Запуск (macOS / Linux)
В терминале в папке проекта:
```bash
export DB_PASSWORD='ваш_пароль_mysql'
mvn clean compile
mvn exec:java
```
Пароль указывается только в переменной окружения; не храните его в Java и GitHub. Дополнительно можно задать `DB_URL`, `DB_USER`.

Для запуска прежней консольной версии:
```bash
mvn exec:java -Dexec.mainClass=velopoint.ConsoleMain
```
Если Maven игнорирует переопределение mainClass, используйте:
```bash
mvn exec:java -Dexec.mainClass=velopoint.ConsoleMain
```

## Возможности
- CRUD велосипедов, фильтрация, статистика, аренда/возврат, регистрация клиентов и история аренд в GUI; авторизация и консольная история сохранены в ConsoleMain.
- `List` + `Map` + `Set` в `Station`: список, индекс по ID, уникальные типы.
- `BicycleLoader implements Runnable`: MySQL SELECT выполняется в фоновом Thread, таблица обновляется на Swing EDT.
- Strategy (`PricingStrategy`, `StandardPricing`, `DiscountPricing`) используется при аренде через GUI. Стандарт и скидка 10%. Итоговая сумма хранится в `rentals.cost`.
- GUI с `Dashboard`, `ComponentsPanel`, `AppStyle`, `Controller`.

## Структура
`model` — сущности; `dao` — SQL; `service` — бизнес-логика; `view` — Swing; `controller` — действия GUI; `strategy` — расчёт; `thread` — загрузка; `Main` и `ConsoleMain` — два запуска.

## Проверка
1. Запустите GUI, проверьте таблицу и поиск.
2. Добавьте, измените, удалите велосипед без истории аренды.
3. В GUI нажмите «Регистрация», создайте клиента; затем оформите аренду на выбранном тарифе.
4. Через «История аренд» проверьте запись, верните велосипед, затем проверьте `rentals` и `bicycles` через MySQL Workbench.
5. Проверьте страницу «Компоненты».

## SQL-проверка
```sql
USE bicycle_rental;
SELECT * FROM bicycles;
SELECT * FROM rentals ORDER BY id DESC;
```

Важно: исходная учебная авторизация сохраняет пароли пользователей в открытом виде; для реальной эксплуатации необходимо внедрить хеширование и проверку прав доступа.
