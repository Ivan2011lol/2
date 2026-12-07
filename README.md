# Improved Bug Spray (аддон для ArPhEx, 1.21.1 NeoForge)

Улучшенная версия ванильного для ArPhEx Bug Spray: урон 7, дальность 9 блоков,
Necrosis II + Slowdown V + Weakness II, не трогает не-членистоногих.

## Способ 1. Сборка на своём ПК (нужен интернет)

1. Установите JDK 21, например Temurin: https://adoptium.net/temurin/releases/?version=21
2. Установите Gradle 8.8 или новее: https://gradle.org/install/ (или возьмите
   `gradlew` из любого готового мод-проекта NeoForge 1.21.1 и положите рядом).
3. В папке проекта (где build.gradle) выполните:
   - Windows: `gradle build`
   - Linux/macOS: `gradle build`
4. Готовый jar появится в `build/libs/improvedbugspray-1.0.0.jar`.
   Положите его в `mods` рядом с ArPhEx.

Первый запуск скачает NeoForge и маппинги — это нормально, подождите.

## Способ 2. Автосборка через GitHub (без установки чего-либо)

1. Загрузите содержимое этой папки в новый репозиторий на GitHub
   (файл .github/workflows/build.yml уже добавлен).
2. GitHub Actions сам соберёт мод (вкладка Actions -> последний запуск).
3. В артефактах запуска (Artifacts) скачайте `improvedbugspray-jar` — внутри jar.

## Быстрая проверка в игре

    /give @s improvedbugspray:improved_bug_spray

## Настройка баланса

Все константы — в начале `ImprovedBugSprayItem.java`:
RANGE, DAMAGE, HIT_INTERVAL, длительность и уровни эффектов.

## Рецепт

Бесформенный крафт: Bug Spray + Abyssal Crystal + Necrotic Fang.
