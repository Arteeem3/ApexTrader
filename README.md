# Apex Trader — Android Trading & Investment Platform

Нативное Android-приложение для трейдинга и инвестиций, разработанное на Kotlin + Jetpack Compose.

## Технологический стек

- **Kotlin** — основной язык разработки
- **Jetpack Compose** — декларативный UI-фреймворк
- **Material 3** — дизайн-система (кастомизированная под Apex Trader)
- **Ktor Client** — HTTP клиент для связи с бэкендом (OkHttp engine)
- **kotlinx.serialization** — сериализация/десериализация JSON
- **Compose Navigation** — навигация между экранами
- **Coroutines + StateFlow** — асинхронность и управление состоянием

## Структура проекта

```
app/src/main/java/com/apex/trader/
├── ApexTraderApp.kt          # Application class
├── MainActivity.kt            # Точка входа
├── data/
│   ├── model/Models.kt        # Модели данных (MarketTicker, Position, etc.)
│   ├── remote/ApiService.kt   # Ktor API клиент
│   └── repository/TradingRepository.kt  # Репозиторий с fallback на mock-данные
├── ui/
│   ├── theme/                 # Цвета, типографика, тема
│   ├── navigation/            # NavHost, маршруты
│   ├── components/            # Переиспользуемые компоненты (TopBar, BottomNav)
│   ├── auth/                  # Экран авторизации
│   ├── markets/               # Экран рынков (watchlist)
│   ├── portfolio/             # Экран портфолио
│   └── trade/                 # Экран торговли
└── util/FormatUtils.kt        # Утилиты форматирования
```

## Экраны приложения

### 1. Авторизация (Login)
- Institution ID + Security Token
- Кнопка "Initialize Session"
- End-to-end encrypted footer

### 2. Рынки (Markets)
- Live watchlist с тикерами
- Данные: Symbol, Price, Bid/Ask, 24h%
- Sparkline-бары для визуализации тренда

### 3. Портфолио (Portfolio)
- Total Market Value с PnL
- Cash Balance
- Таблица открытых позиций

### 4. Торговля (Trade)
- Выбор торговой пары
- График с таймфреймами (15m, 1H, 4H, 1D)
- Типы ордеров: Market, Limit, Stop
- Ввод количества + кнопки процентов
- Кнопки BUY / SELL

## API Endpoints

Приложение подключается к бэкенду через Ktor Client:

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/auth/login` | Аутентификация |
| GET | `/api/markets/tickers` | Список тикеров |
| GET | `/api/portfolio` | Портфолио пользователя |
| POST | `/api/orders` | Создание ордера |
| GET | `/api/markets/{symbol}/history` | История цен |

## Запуск

1. Откройте проект в Android Studio
2. Синхронизируйте Gradle
3. Запустите на устройстве/эмуляторе

> ⚠️ При отсутствии бэкенда приложение автоматически переключается в demo-режим с mock-данными.

## Дизайн

Дизайн основан на Apex Trader design system:
- Dark theme (Deep Slate #0B1326)
- Primary: Neon Green (#4BE277) — Buy/Positive
- Error: Neon Red (#FFB4AB) — Sell/Negative
- Шрифт: Inter с tabular figures
- Minimal elevation, tonal layering
