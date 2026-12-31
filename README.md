# BlackHole

Клиентский мод для Minecraft, который рисует анимированную чёрную дыру в реальном времени за меню и в небе Верхнего мира, а также оформляет интерфейс в стеклянном стиле с плавными анимациями, звуками и 16 пресетами.

![Главное меню](https://cdn.modrinth.com/data/jco11Pb4/images/7f554bf202e996a9becf8cb9647cb0df57ec4060.png)

## Возможности

- **Чёрная дыра в меню** — трассируется во фрагментном шейдере: гравитационное линзирование, объёмный аккреционный диск и горизонт событий. Уровни качества 0–6 (на 6 — 2x суперсэмплинг), скорость вращения, свечение, яркость диска, экспозиция, цвета, параллакс от мыши, пиксельный режим с постеризацией и дизерингом Байера, диск-индикатор на экранах загрузки мира.
- **Чёрная дыра в небе** — та же дыра в небе Верхнего мира, скрытая за рельефом и облаками. Позиция по направлению и высоте или привязка к солнцу, вращение со звёздами, размер, наклон диска, прозрачность, скрытие в дождь, яркость и насыщенность днём и ночью, свой вид или вид дыры меню. Поддерживает шейдерпаки Iris и Oculus.
- **Стеклянный интерфейс** — кнопки, ползунки, поля ввода, чекбоксы, вкладки, полосы прокрутки, подсказки, уведомления, экраны Fzzy Config и списки модов. Настраиваются цвет, прозрачность, матовость, глянец, скругление, свечение и толщина кромки; есть режим жидкого стекла.
- **Анимации и эффекты** — появление, наведение, нажатие, пружинные анимации, раскрытие текста из случайных символов, интро при запуске, режим заставки, эффект экрана смерти.
- **Звуки** — звуки наведения и нажатия, фоновый гул в меню и в игре.
- **Пресеты** — 16 встроенных общих пресетов (Default, Ember, Ice, Violet, Emerald, Crimson, Gold, Rose, Sunset, Monochrome, Pixel, Performance, Cinematic, Maximum, Smoke, Vanilla) в прокручиваемом списке с поиском и 10 своих слотов.
- **Экраны загрузки** — без ванильной анимации, только чёрная дыра и процент загрузки.

## Структура репозитория

Под каждую версию Minecraft — отдельная папка с исходниками и своим Gradle-проектом в корне репозитория. Каждая папка открывается в IntelliJ IDEA отдельно.

| Папка | Minecraft | Загрузчик | Java | Примечание |
| --- | --- | --- | --- | --- |
| `fabric-26.2` | 26.2 | Fabric | 25 | эталонный проект |
| `fabric-1.20.1` | 1.20.1 | Fabric | 17 | + Mod Menu (Fabric 1.20.1), локальные `libs/` |
| `fabric-1.21` | 1.21 | Fabric | 21 | локальные `libs/` |
| `fabric-1.21.1` | 1.21.1 | Fabric | 21 | локальные `libs/` |
| `fabric-26.1` | 26.1.2 | Fabric | 25 | |
| `fabric-26.3` | 26.3 | Fabric | 25 | |
| `fabric-26.4` | 26.4 | Fabric | 25 | |
| `fabric-26.4.1` | 26.4.1 | Fabric | 25 | |
| `neoforge-1.20.1` | 1.20.1 | Forge 47.1.106 | 17 | |
| `neoforge-1.21` | 1.21 | NeoForge 21.0.167 | 21 | |
| `neoforge-1.21.1` | 1.21.1 | NeoForge 21.1.268 | 21 | |
| `neoforge-1.21.1-259` | 1.21.1 | NeoForge 21.1.259 | 21 | отдельная сборка под NeoForge 21.1.259 |
| `neoforge-26.1` | 26.1.2 | NeoForge 26.1.2.130 | 25 | |
| `neoforge-26.2` | 26.2 | NeoForge 26.2.0.95 | 25 | |
| `neoforge-26.3` | 26.3 | NeoForge 26.3.0.119 | 25 | |
| `neoforge-26.4` | 26.4 | NeoForge 26.4.0.34-beta | 25 | |
| `neoforge-26.4.1` | 26.4.1 | NeoForge 26.4.1.7-beta | 25 | |

Версии загрузчиков и зависимости конкретного проекта задаются в его `gradle.properties` и `build.gradle`.

## Старые версии

Исходники версии 0.96 (все 17 сборок) остались в ветке [`0.96`](https://github.com/Hizoid123-hub/BlackHole/tree/0.96).

Предыдущие версии мода (Fabric 26.2) лежат в релизах GitHub:

- [BlackHole 0.5](https://github.com/Hizoid123-hub/BlackHole/releases/tag/v0.5) — первая версия
- [BlackHole 0.6](https://github.com/Hizoid123-hub/BlackHole/releases/tag/v0.6)
- [BlackHole 0.9](https://github.com/Hizoid123-hub/BlackHole/releases/tag/v0.9)
- [BlackHole 0.91](https://github.com/Hizoid123-hub/BlackHole/releases/tag/v0.91)

## Зависимости мода

- **Fabric:** Fabric Loader + Fabric API + Fzzy Config (Mod Menu — по желанию).
- **Forge 1.20.1 / NeoForge 1.20.1–1.21.1:** Fzzy Config + Kotlin for Forge.
- **NeoForge 26.x:** Fzzy Config.

Мод клиентский, на сервере не требуется.

## Как открыть в IntelliJ IDEA

1. Установите JDK нужной версии: **17** для 1.20.1, **21** для 1.21–1.21.1, **25** для 26.x.
2. В IntelliJ IDEA выберите **File → Open** и укажите папку нужной версии (например, `fabric-26.2` или `neoforge-1.21.1`).
3. В диалоге **Trust Gradle Project** нажмите **Trust Project** — IDEA импортирует проект как Gradle-проект.
4. В **Settings → Build, Execution, Deployment → Build Tools → Gradle** укажите **Gradle JVM** (JDK 21 для 1.20.1–1.21.1, JDK 25 для 26.x). Java toolchain при необходимости скачивается через IntelliJ.
5. Запуск клиента из IDEA: Gradle-задача **`runClient`** (Fabric Loom и NeoForge ModDev создают задачу `runClient`).
6. Сборка: задача **`build`** в Gradle-панели или в терминале:
   - `gradlew build` в папке версии (есть скрипты `gradlew` / `gradlew.bat`);
   - если `gradle-wrapper.jar` отсутствует — используйте установленный Gradle 9.7.0 (NeoForge и 26.x) или 9.9.0 (Fabric 1.20.1/1.21/1.21.1/26.4/26.4.1) либо задачу IDEA с локальным Gradle.
   - Готовый jar появится в `build/libs/blackhole-<версия>.jar`.

## Ссылки

- Modrinth: <https://modrinth.com/mod/blackhole-hizoid123>
- CurseForge: <https://www.curseforge.com/minecraft/mc-mods/blackhole-gui>
- Трекер ошибок: <https://github.com/Hizoid123-hub/BlackHole/issues>

## Лицензия

MIT — см. [LICENSE.txt](LICENSE.txt).
