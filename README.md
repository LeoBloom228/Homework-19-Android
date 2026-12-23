# WeatherApp

Учебное Android-приложение на Kotlin: карта, список городов и текущая погода.

## Возможности
- Карта Google с текущим местоположением
- Список городов (первым идёт город пользователя)
- Температура, ветер и состояние погоды выбранного города
- Анимации, SplashScreen, нижняя навигация

## Технологии
Kotlin, ViewBinding, Navigation Component, ViewModel, LiveData, Coroutines,
RecyclerView, Google Maps SDK, Open-Meteo API

## Архитектура
MVVM: фрагменты отображают данные, WeatherViewModel хранит состояние,
WeatherRepository загружает погоду.

## Запуск
1. Клонировать репозиторий и открыть в Android Studio.
2. Добавить в local.properties строку MAPS_API_KEY=ваш_ключ.
3. Запустить на эмуляторе или устройстве с Google Play.

## Тесты
- JUnit: DescribeWeatherTest
- Espresso: CitiesScreenTest

## Скриншоты
![Погода](screenshots/weather.png)