# Системы голосования на одних бюллетенях (вариант 40) — второй этап (механика)

Консольное приложение, которое проводит голосование по рангированным
(один бюллетень — упорядоченные предпочтения) бюллетеням с помощью пяти
методов подсчёта и выстраивает **сравнительную таблицу**: один и тот же
набор голосов по разным методам даёт разных победителей — это главный
результат работы.

Второй этап (аттестация) содержит только механику: модель предметной области
и правила (состояние, ходы, события, условия завершения). Сохранение/загрузка
состояния, JSON, боты-турниры и параллельность — задача третьего этапа,
он ложится сверху этой механики, так как правила отделены от вывода.

## Модель

| Класс | Роль |
| --- | --- |
| `Kandidat` | кандидат (имя, іммутабельный) |
| `Bulleten` | бюллетень с упорядоченными предпочтениями (ранговая балка) |
| `Izberatel` | избиратель — носитель бюллетеня |
| `Okrug` | округ: кандидаты + бюллетени, валидируется при создании |
| `TurResult` | результат одного тура (очки, исключённые, продолжающие, победитель) |
| `Protokol` | протокол голосования — журнал происходящего: тур за туром + итог |
| `Metod` | интерфейс метода подсчёта (паттерн **Стратегия**) |
| `OtnositelnoeBolshinstvo` | относительное большинство (первые предпочтения, один тур) |
| `DvaTura` | два тура (строгое большинство → решающий тур между двумя лидерами) |
| `MetodBorda` | метод Борда (очки по рангам: первое место — N-1 очков и т. д.) |
| `MetodKondorsa` | метод Кондорсе (попарные сравнения, строгое большинство в каждом) |
| `PeredavaemyjGolos` | передаваемый голос / ИРВ (исключение худшего, перенос голосов) |
| `Dvigatel` | движок: проводит голосование всеми методами, собирает таблицу |
| `SravnitelnayaTablica` | сравнительная таблица: метод → протокол, число различных победителей |
| `GeneratorOkruga` | генератор округов с задаваемым зерном (воспроизводимость) |
| `Main` | консольный слой вывода (единственный класс, который печатает) |

## Правила и граничные ситуации

- **Отделение правил от вывода.** Механика (модель + методы) ничего не
  печатает: она возвращает состояние и события — протоколы. Все печать
  находится в `Main`. Тесты гоняют голосование целиком без единой строки
  в консоли.
- **Воспроизводимость.** Все случайные величины берутся из одного генератора
  `Random` с задаваемым зерном. Один посев → один и тот же округ и одинаковые
  протоколы.
- **Недопустимые ходы — исключения.** Пустой бюллетень, дубли кандидатов в
  бюллетене, кандидат в бюллетене, не входящий в округ, пустой округ —
  `IllegalArgumentException` при создании объектов, до начала подсчёта.
- **Ничьи.** Финальные ничьи разрешаются по алфавиту (детерминированно,
  чтобы результат зависел только от бюллетеней). В методе Кондорсе
  ничья/цикл означает отсутствие победителя — протокол фиксирует это,
  в описании тура выводится обнаруженный цикл (парадокс Кондорсе).
- **Исключение в ИРВ.** Исключаются все кандидаты с минимальным результатом
  среди оставшихся; при полной ничьё оставляются только первый по алфавиту.
  Бюллетени без предпочтений среди оставшихся истощаются (не идут в сумму
  большинства).

## Что проверяется (где это работает)

- **Потоки данных** — группировка/агрегация первых предпочтений
  (`Metod.podschitPervyhPredpochteniy`, `OtnositelnoeBolshinstvo`),
  партиционирование бюллетеней на «с переносом»/«истощённые»
  (`PeredavaemyjGolos`), агрегация очков Борда и попарной таблицы Кондорсе.
- **Компараторы и их композиция** — сортировка кандидатов по очкам с
  обратным порядком и тире по алфавиту
  (`Comparator.comparingInt(...).reversed().thenComparing(...)`),
  лямбды-компараторы при разборе ничьих.
- **Паттерн Стратегия** — `Metod` и его пять реализаций; новый метод
  подсчёта добавляется без изменения движка и модели.
- **Обобщённые типы и коллекции** — карты очков `Map<Kandidat, Integer>`,
  неизменяемые коллекции, интерфейс с генерическим поведением по контракту.
- **Тесты** — JUnit 5: 29 сценариев, включая граничные ситуации (пустой
  округ, один кандидат, ничьи, истощение бюллетеней, цикл Кондорсе),
  полную партию из зафиксированного посева и недопустимые ходы (исключения).

## Запуск

Требуются JDK 17+ и Maven.

```bash
mvn test              # запуск всех тестов
mvn compile exec:java # запуск консольного приложения
```

### Меню приложения

1. создать округ вручную (кандидаты и ранжированные бюллетеня с консоли);
2. сгенерировать округ случайно (посев, число кандидатов, число избирателей);
3. провести голосование по всем методам и вывести протоколы с туами;
4. вывести сравнительную таблицу победителей;
5. демонстрация парадокса Кондорсе.

## Структура

```
voting-system/
├── pom.xml
├── README.md
└── src
    ├── main/java/com/example/voting
    │   ├── Main.java                    # консольный слой вывода
    │   └── model/                       # механика (правила, без вывода)
    │       ├── Kandidat.java, Bulleten.java, Izberatel.java, Okrug.java
    │       ├── TurResult.java, Protokol.java
    │       ├── Metod.java
    │       ├── OtnositelnoeBolshinstvo.java, DvaTura.java, MetodBorda.java,
    │       │   MetodKondorsa.java, PeredavaemyjGolos.java
    │       ├── Dvigatel.java, SravnitelnayaTablica.java
    │       └── GeneratorOkruga.java
    └── test/java/com/example/voting/model   # JUnit 5, 29 сценариев
```

## Предложение по коммитам (не менее восьми)

1. `pom.xml`, `.gitignore`, README-каркас
2. Модель: `Kandidat`, `Bulleten`
3. Модель: `Izberatel`, `Okrug` (валидация)
4. Протокол: `TurResult`, `Protokol`, интерфейс `Metod`
5. Методы: `OtnositelnoeBolshinstvo`, `DvaTura`
6. Методы: `MetodBorda`, `MetodKondorsa`
7. Методы: `PeredavaemyjGolos`
8. `Dvigatel`, `SravnitelnayaTablica`
9. `GeneratorOkruga` (посев) + консольное приложение `Main`
10. Тесты по классам (фикстуры, граничные случаи, посев, исключения)

## Перенос в Git

Версия 1 — быстрый путь (один крупный коммит):

```bash
cd voting-system
git init
git add .
git commit -m "Vtoraya attestaciya: sistema glasovaniya na odnykh bulletenov (mekhanika)"
git branch -M main
# Создать репозиторий на GitHub, затем:
git remote add origin https://github.com/ВАШ_USER/voting-system.git
git push -u origin main
```

Версия 2 — осмысленная история (не менее восьми коммитов, как в плане выше):

```bash
cd voting-system
git init
git branch -M main

git add pom.xml .gitignore README.md
git commit -m "1. Sostav i struktura proyekta"

git add src/main/java/com/example/voting/model/Kandidat.java
git add src/main/java/com/example/voting/model/Bulleten.java
git commit -m "2. Model: Kandidat i Bulleten"

git add src/main/java/com/example/voting/model/Izberatel.java
git add src/main/java/com/example/voting/model/Okrug.java
git commit -m "3. Model: Izberatel i Okrug s validaciey"

git add src/main/java/com/example/voting/model/TurResult.java src/main/java/com/example/voting/model/Protokol.java src/main/java/com/example/voting/model/Metod.java
git commit -m "4. Protokol i interfejs Metod"

git add src/main/java/com/example/voting/model/OtnositelnoeBolshinstvo.java src/main/java/com/example/voting/model/DvaTura.java
git commit -m "5. Metody: Otnositelnoe bol'shinstvo i Dva tura"

git add src/main/java/com/example/voting/model/MetodBorda.java src/main/java/com/example/voting/model/MetodKondorsa.java
git commit -m "6. Metody: Borda i Kondorsa"

git add src/main/java/com/example/voting/model/PeredavaemyjGolos.java
git commit -m "7. Metod: Peredavaemyj golos"

git add src/main/java/com/example/voting/model/Dvigatel.java src/main/java/com/example/voting/model/SravnitelnayaTablica.java
git commit -m "8. Dvigatel i sravnitelnaya tablitsa"

git add src/main/java/com/example/voting/model/GeneratorOkruga.java src/main/java/com/example/voting/Main.java
git commit -m "9. Generator okruga i konsol'noe prilojenie"

git add src/test
git commit -m "10. Testy JUnit 5: granicnye situacii, posev, isklyucheniya"

git remote add origin https://github.com/ВАШ_USER/voting-system.git
git push -u origin main
```

Если git спросит имя и почту — задайте глобально один раз:

```bash
git config --global user.name "ИМЯ"
git config --global user.email "you@example.com"
```
