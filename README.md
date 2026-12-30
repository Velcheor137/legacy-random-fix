# Legacy Random Fix

*Fixes the "Accessing LegacyRandomSource from multiple threads" crash. Fabric, Minecraft 26.1–26.4.1.*

Небольшой мод для Fabric. Убирает вылет Minecraft с ошибкой `Accessing LegacyRandomSource from multiple threads`.

## Какую ошибку чинит

В краш-репорте должны быть такие строки:

```
Description: Accessing LegacyRandomSource from multiple threads

java.lang.IllegalStateException: Accessing LegacyRandomSource from multiple threads
    at net.minecraft.util.ThreadingDetector.makeThreadingException(ThreadingDetector.java:82)
    at net.minecraft.world.level.levelgen.LegacyRandomSource.next(LegacyRandomSource.java:47)
```

Ниже в логе может стоять любой мод. Фикс сделан после вылетов с Subtle Effects 1.15.3 на Minecraft 26.3: игра падала при создании частиц возле существ (`Entity.getRandomZ`). Похожий случай описан в [issue #289](https://github.com/MincraftEinstein/SubtleEffects/issues/289).

Другие ошибки многопоточности, например `Accessing PalettedContainer from multiple threads`, мод не исправляет.

## Почему игра падает

`LegacyRandomSource` — генератор случайных чисел Minecraft. Он есть у каждого мира и каждого существа. Если во время получения числа тот же генератор успел изменить другой поток, игра намеренно завершается с ошибкой.

С этим модом генератор вместо падения повторяет попытку и выдаёт следующее число. Пока к генератору обращается один поток, числа остаются такими же, как в обычной игре.

Мод убирает вылет, но не находит мод, который обращается к генератору из чужого потока. Если тот так же небезопасно работает с другими данными игры, возможны другие ошибки.

## Версии

| Minecraft | Проверка |
| --- | --- |
| 26.3 | автоматические тесты, загрузка мода сервером Fabric |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.4, 26.4.1 | автоматические тесты |

Нужны Fabric Loader 0.20.1 или новее и Java 25. Fabric API не нужен. Forge и NeoForge не поддерживаются.

## Установка

Положите `legacy-random-fix-<версия>.jar` в папку `mods` рядом с остальными модами. Готовые файлы выкладываются на [странице релизов](https://github.com/Velcheor137/legacy-random-fix/releases), также мод можно собрать самому.

Ставить нужно туда, где происходит вылет: на клиент, на сервер или на оба. В одиночной игре достаточно клиента.

## Сборка

Нужна JDK 25.

```
./gradlew build
```

Готовый файл появится в `build/libs/`. Тесты для другой версии игры: `./gradlew test -Pminecraft_version=26.4.1`.

## Лицензия

[MIT](LICENSE). Кода Subtle Effects в моде нет.
