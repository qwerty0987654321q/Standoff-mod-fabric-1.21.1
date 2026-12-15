# Standoff Mod

Мод для **Minecraft Java 1.21.1** на **Fabric** — оружие в стиле Standoff: пистолет, автомат, снайперка, магазины и хедшоты.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green)
![Loader](https://img.shields.io/badge/Fabric-0.16.9-blue)
![Java](https://img.shields.io/badge/Java-21-orange)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

## Возможности

| Предмет | Урон | Режим | Магазин | Дальность |
|---|---|---|---|---|
| Пистолет | 6 | полуавтомат | 12 | 60 |
| Автомат | 5 | автоогонь (зажать ПКМ) | 30 | 80 |
| Снайперская винтовка | 18 | одиночный | 5 | 200 |

- Хедшот: урон ×2,5 и надпись «ХЕДШОТ!».
- Мгновенное попадание (hitscan), трассер из частиц, разброс.
- **Shift + ПКМ** — перезарядка (тратит предмет «Магазин», в креативе бесплатно).
- Крафт магазина: железный слиток + порох → 2 магазина.
- Все предметы лежат во вкладке «Боевые предметы».

## Установка

1. Установите [Fabric Loader](https://fabricmc.net/use/) для 1.21.1.
2. Скачайте [Fabric API](https://modrinth.com/mod/fabric-api) для 1.21.1.
3. Положите `standoff-*.jar` и Fabric API в папку `mods`.

## Сборка из исходников

```bash
git clone <URL-репозитория>
cd standoff-mod
gradle build        # или ./gradlew build, если добавлен wrapper
```

Готовый `.jar` будет в `build/libs/`.

Чтобы добавить Gradle Wrapper (рекомендуется закоммитить):

```bash
gradle wrapper --gradle-version 8.10.2
```

## Настройка оружия

Характеристики задаются в `src/main/java/dev/standoff/ModItems.java`:

```java
new GunItem(settings, урон, задержка_тиков, авто, разброс, дальность)
```

## Релизы

Создайте тег, и GitHub Actions соберёт релиз с `.jar`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Планы

- [ ] Режим «Закладка бомбы»
- [ ] Покупка оружия за валюту
- [ ] Гранаты
- [ ] Свои звуки и модели оружия

## Лицензия

[MIT](LICENSE)
