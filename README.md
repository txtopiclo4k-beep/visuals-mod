# Visuals — Fabric 1.21.8

Клиентский визуальный мод для Minecraft **1.21.8** (Fabric): меню-консоль на **Right Shift**, 50+ модулей (эффекты, HUD, мир, руки), темы, шрифты и умная оптимизация для слабых телефонов и ПК.

![Меню](docs/menu.png)

![Настройки модуля](docs/settings.png)

## Установка
1. Установите [Fabric Loader](https://fabricmc.net/use/) для 1.21.8 (0.16.14 или новее).
2. Положите в папку `mods` файл [Fabric API](https://modrinth.com/mod/fabric-api) для 1.21.8.
3. Скачайте `visuals-x.x.x.jar` из [Releases](../../releases) и положите в `mods`.
4. В игре нажмите **Right Shift**.

### Телефон (Zalith, FCL, PojavLauncher)
- Лучший рендерер — **MobileGlues**. VirGL и Zink часто дают мерцание воды и облаков сквозь блоки даже без модов.
- Если остаётесь на VirGL, включите модуль **RenderFix** (раздел «Мир»). На телефонных рендерерах он включается сам при первом запуске.
- Для FPS включите **Optimization**, а лучше поставьте ещё [Sodium](https://modrinth.com/mod/sodium) — мод с ним совместим.

## Управление
| Действие | Что делает |
|---|---|
| Right Shift | открыть / закрыть меню |
| ЛКМ по модулю | включить / выключить |
| ПКМ или «⋯» | настройки модуля |
| Нажатие колёсика по модулю | назначить клавишу модулю (Esc / Backspace — убрать) |
| Любой текст | поиск по модулям |
| Перетаскивание за край окна | переместить меню |
| C (зажать) | Zoom, колёсико — сила зума |
| Left Alt (зажать) | Freelook — осмотреться, не поворачивая персонажа |

В меню паузы есть кнопка «Visuals». «Редактор HUD» в меню: перетаскивайте элементы, ПКМ — скрыть. Настройки хранятся в `config/visuals.json`.

## Интерфейс
Раздел «Интерфейс»: темы **Графит, Тёплый, Чернила, Светлый, Свой** (свой фон, поверхность, текст), цвет акцента, шрифт (**Golos, Manrope, Rubik, JetBrains Mono** или ванильный), шрифт в HUD, скругление, масштаб меню, скорость анимаций, затемнение фона, прозрачность HUD, звук кликов.

## Модули
**Визуал** — HitParticles, JumpCircles, TargetCircle, ChinaHat, Halo, Trails, Breadcrumbs, HitMarker, DamageNumbers, KillEffect, BlockOutline, Fullbright, Zoom, Freelook.

**Экран (HUD)** — Watermark, ModuleList, TargetHUD, Crosshair, PotionHUD, Keystrokes, ArmorHUD, Coordinates, Speedometer, CPS, Clock, InventoryHUD, Compass, ServerInfo, SessionStats, TotemCounter, CooldownBar, FpsGraph. Элементы сами раскладываются без наложений.

**Мир** — NoWeather, TimeChanger, NoRender (огонь, тряска, тыква, виньетка, портал, тошнота, босс-бар, таблица счёта, тотем), Ambience (снег, светлячки, сакура, листья, пепел, искры), **RenderFix**, **Optimization**.

**Руки** — ViewModel, SwingSpeed, Animations.

**Клиент** — Интерфейс, Notifications, HitSound, TotemPops, DurabilityAlert, ChatTimestamps.

### Optimization
Рисует только то, что реально видно:
- мобы и сундуки/таблички за стенами не рисуются (проверка лучами с кэшем), вблизи — всегда рисуются;
- блочные сущности за спиной не рисуются;
- дальность мобов и сундуков, игроков, светящихся и подписанных мобов оптимизация не скрывает за стенами;
- срез частиц в процентах, режим частиц, без теней мобов, без смешивания биомов.

### RenderFix
Повышает точность буфера глубины (ближняя плоскость, дальность глубины) — убирает мерцание воды и облаков сквозь блоки на VirGL и похожих рендерерах. Может убрать облака и включает совместимое меню без GL-scissor.

Мод только косметический: в нём нет ESP, X-Ray и других функций, которые дают преимущество.

## Шрифты
Golos UI, Manrope, Rubik и JetBrains Mono распространяются по лицензии SIL Open Font License 1.1.

## Сборка
```bash
./gradlew build
```
Готовый jar появится в `build/libs/`. Тег `v*` автоматически создаёт релиз с jar.
