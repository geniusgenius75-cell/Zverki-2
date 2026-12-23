# 🐯 Зверьки (Zverki) — Автоматический цикл Яндекс Маркет

Приложение и веб-версия **Зверьки** для автоматической генерации уникальных ссылок Яндекс Маркет (`https://market.yandex.ru/pets?pet_code={UUID}&...`) без повторов в фоновом цикле.

---

## 📱 Веб-версия для iPhone / iOS (Safari)

Веб-версию можно запускать прямо из Safari на iPhone без установки сторонних программ!

### Инструкция для Safari на iPhone:
1. Перейдите по ссылке GitHub Pages вашего репозитория:
   **`https://geniusgenius75-cell.github.io/Zverki-2/`**
2. **Важно:** Отключите блокировку всплывающих окон в **Настройки ➔ Safari ➔ Блокировка всплыв. окон (ВЫКЛ)**.
3. Нажмите кнопку **«Добавить на экран «Домой»** в Safari, чтобы запускать веб-приложение как иконку на рабочем столе.

---

## 🤖 Android Приложение (Native APK)

- Исходный код Android приложения находится в папке [`app`](./app).
- Фоновый авто-цикл реализован через **Foreground Service (`LoopService`)** с уведомлением.
- Готовый APK создается командой: `./gradlew assembleDebug`.

---

## 🚀 Как включить GitHub Pages:
1. Зайдите в ваш репозиторий на GitHub: `https://github.com/geniusgenius75-cell/Zverki-2`.
2. Перейдите в раздел **Settings** ➔ **Pages**.
3. В пункте **Build and deployment** выберите:
   - **Source**: `Deploy from a branch`
   - **Branch**: `main` / `/ (root)`
4. Нажмите **Save**. Спустя 1-2 минуты ваша веб-версия будет доступна по ссылке:
   `https://geniusgenius75-cell.github.io/Zverki-2/`
