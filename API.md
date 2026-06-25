# API «Ники» — спецификация бэкенда

Документ описывает REST API для будущего сервера. Фронтенд уже содержит заготовки в `src/lib/api-stubs.ts` — после реализации бэкенда их нужно заменить на реальные `fetch`-запросы к этим эндпоинтам.

## Общие сведения

| Параметр | Значение |
|----------|----------|
| Базовый URL | `https://api.niki.app/v1` (dev: `http://localhost:4000/v1`) |
| Формат | JSON (`Content-Type: application/json`) |
| Кодировка | UTF-8 |
| Время | ISO 8601 (`2026-06-24T12:00:00.000Z`) |
| ID | UUID v4 (`550e8400-e29b-41d4-a716-446655440000`) |

### Заголовки

| Заголовок | Когда | Описание |
|-----------|-------|----------|
| `Authorization` | Защищённые эндпоинты | `Bearer <accessToken>` |
| `Content-Type` | POST/PATCH с телом | `application/json` |
| `X-Request-Id` | Опционально | UUID для трассировки в логах |

### Формат ответа об ошибке

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Некорректный email",
    "details": [
      { "field": "email", "message": "Неверный формат" }
    ]
  }
}
```

### HTTP-коды

| Код | Значение |
|-----|----------|
| `200` | Успех (GET, PATCH) |
| `201` | Ресурс создан |
| `204` | Успех без тела (DELETE, logout) |
| `400` | Ошибка валидации |
| `401` | Не авторизован / токен истёк |
| `403` | Нет прав |
| `404` | Ресурс не найден |
| `409` | Конфликт (email занят, уже в друзьях) |
| `429` | Слишком много запросов |
| `500` | Внутренняя ошибка сервера |

### Пагинация (списки)

Query-параметры: `?page=1&limit=20` (по умолчанию `page=1`, `limit=20`, макс. `100`).

```json
{
  "data": [ /* ... */ ],
  "meta": {
    "page": 1,
    "limit": 20,
    "total": 87,
    "totalPages": 5
  }
}
```

---

## Авторизация и токены

Используется схема **JWT**: короткоживущий **access token** + долгоживущий **refresh token**.

### Схема токенов

| Токен | Где хранится | TTL | Назначение |
|-------|--------------|-----|------------|
| Access | `localStorage` / память | 15 мин | Заголовок `Authorization` на каждый запрос |
| Refresh | `httpOnly` cookie `refresh_token` | 30 дней | Обновление access без повторного логина |

> **Альтернатива для мобильных клиентов:** refresh token в теле ответа + хранение в secure storage (без cookie).

### Payload access token (JWT)

```json
{
  "sub": "550e8400-e29b-41d4-a716-446655440000",
  "email": "olga@example.com",
  "iat": 1719230400,
  "exp": 1719231300,
  "type": "access"
}
```

### Поток авторизации

```mermaid
sequenceDiagram
    participant C as Клиент
    participant A as API
    participant DB as БД

    C->>A: POST /auth/register или /auth/login
    A->>DB: Создать/проверить пользователя
    A-->>C: accessToken + user + Set-Cookie refresh_token

    C->>A: GET /users/me (Authorization: Bearer ...)
    A-->>C: User

    Note over C,A: Access истёк (401)
    C->>A: POST /auth/refresh (cookie refresh_token)
    A-->>C: Новый accessToken

    C->>A: POST /auth/logout
    A->>DB: Инвалидировать refresh
    A-->>C: 204 + очистить cookie
```

### Требования к паролю

- Минимум 8 символов
- Хеш на сервере: **bcrypt** (cost ≥ 12) или **argon2id**
- Пароль никогда не возвращается в ответах

---

## Auth

### `POST /auth/register`

Регистрация нового пользователя.

**Тело запроса:**

```json
{
  "name": "Ольга",
  "email": "olga@example.com",
  "password": "securePass123",
  "username": "olga_niki"
}
```

| Поле | Тип | Обязательно | Описание |
|------|-----|-------------|----------|
| `name` | string | да | Отображаемое имя, 2–50 символов |
| `email` | string | да | Уникальный email |
| `password` | string | да | См. требования выше |
| `username` | string | нет | Уникальный ник; если не передан — генерируется из email |

**Ответ `201`:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "expiresIn": 900,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Ольга",
    "username": "olga_niki",
    "avatar": "",
    "bio": null,
    "city": null,
    "isOnline": true
  }
}
```

+ заголовок `Set-Cookie: refresh_token=...; HttpOnly; Secure; SameSite=Strict; Path=/v1/auth; Max-Age=2592000`

**Ошибки:** `400` (валидация), `409` (email или username занят)

---

### `POST /auth/login`

Вход по email и паролю.

**Тело запроса:**

```json
{
  "email": "olga@example.com",
  "password": "securePass123"
}
```

**Ответ `200`:** тот же формат, что у `register` (`accessToken`, `expiresIn`, `user` + cookie refresh).

**Ошибки:** `401` (`INVALID_CREDENTIALS` — без уточнения, email или пароль неверны)

---

### `POST /auth/refresh`

Обновление access token по refresh token из cookie (или из тела для мобильных клиентов).

**Тело (опционально, для мобильных):**

```json
{
  "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2g..."
}
```

**Ответ `200`:**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "expiresIn": 900
}
```

**Ошибки:** `401` (`REFRESH_TOKEN_INVALID` — нужен повторный логин)

---

### `POST /auth/logout`

Выход. Инвалидирует refresh token на сервере.

**Заголовки:** `Authorization: Bearer <accessToken>`

**Ответ:** `204 No Content` + очистка cookie `refresh_token`

---

### `POST /auth/forgot-password` *(опционально, v1.1)*

**Тело:** `{ "email": "olga@example.com" }`

**Ответ `200`:** `{ "message": "Если email зарегистрирован, письмо отправлено" }` (всегда одинаковый ответ — защита от перебора email).

---

### `POST /auth/reset-password` *(опционально, v1.1)*

**Тело:** `{ "token": "...", "password": "newSecurePass123" }`

---

## Users

### `GET /users/me`

Текущий авторизованный пользователь.

**Ответ `200`:** объект `User` (см. [типы](#типы-данных)).

---

### `PATCH /users/me`

Обновление профиля.

**Тело (все поля опциональны):**

```json
{
  "name": "Ольга Н.",
  "username": "olga_new",
  "bio": "Создательница Ники",
  "city": "Москва"
}
```

**Ответ `200`:** обновлённый `User`.

**Ошибки:** `409` (username занят)

---

### `POST /users/me/avatar`

Загрузка аватара. **Multipart:** `avatar` (file, max 5 MB, jpeg/png/webp).

**Ответ `200`:**

```json
{
  "avatar": "https://cdn.niki.app/avatars/550e8400.jpg"
}
```

---

### `GET /users/:id`

Профиль пользователя по ID. Поля `isFriend`, `isBlocked`, `friendRequestSent` заполняются относительно текущего пользователя.

**Ответ `200`:** `User` или `404`.

---

### `GET /users/search`

Поиск пользователей.

**Query:** `?q=олга&page=1&limit=20`

**Ответ `200`:** пагинированный список `User[]`.

---

### `GET /users/blocked`

Список заблокированных пользователей.

**Ответ `200`:** `User[]` (с `isBlocked: true`).

---

### `POST /users/:id/block`

Заблокировать пользователя. Удаляет дружбу и отменяет заявки.

**Ответ:** `204`

---

### `DELETE /users/:id/block`

Разблокировать.

**Ответ:** `204`

---

## Friends

### `GET /friends`

Список друзей текущего пользователя.

**Ответ `200`:** `User[]` (с `isFriend: true`).

---

### `GET /friends/requests`

Входящие и исходящие заявки.

**Ответ `200`:**

```json
{
  "incoming": [ /* User[] */ ],
  "outgoing": [ /* User[] */ ]
}
```

---

### `POST /friends/request`

Отправить заявку в друзья.

**Тело:** `{ "userId": "550e8400-..." }`

**Ответ:** `201` или `204`

**Ошибки:** `409` (уже друзья / заявка уже есть / пользователь заблокирован)

---

### `POST /friends/accept`

Принять заявку.

**Тело:** `{ "userId": "550e8400-..." }`

**Ответ:** `204`

---

### `DELETE /friends/:userId`

Удалить из друзей.

**Ответ:** `204`

---

## Feed & Posts

### `GET /feed`

Лента постов: посты друзей + свои + посты из сообществ, где пользователь состоит.

**Query:** `?page=1&limit=20`

**Ответ `200`:** пагинированный `Post[]`.

---

### `POST /posts`

Создать пост.

**Вариант A — JSON (без картинки):**

```json
{
  "content": "Привет, мир!"
}
```

**Вариант B — multipart:** `content` (string) + `image` (file, max 10 MB).

**Ответ `201`:** `Post`.

---

### `POST /posts/:id/like`

Поставить лайк (идемпотентно).

**Ответ:** `204` или `200` `{ "likes": 13, "isLiked": true }`

---

### `DELETE /posts/:id/like`

Убрать лайк.

**Ответ:** `204` или `200` `{ "likes": 12, "isLiked": false }`

---

### `DELETE /posts/:id`

Удалить свой пост.

**Ответ:** `204` | **Ошибки:** `403` (не автор)

---

## Messages

### `GET /conversations`

Список бесед текущего пользователя.

**Ответ `200`:** `Conversation[]` (с `lastMessage`, `unreadCount`).

---

### `POST /conversations`

Создать беседу (личную или групповую).

**Тело:**

```json
{
  "participantIds": ["uuid-1", "uuid-2"],
  "name": "Семейный чат"
}
```

| Поле | Описание |
|------|----------|
| `participantIds` | ID участников (кроме себя); минимум 1 |
| `name` | Название группы; если 1 участник и без name — личный чат |

**Ответ `201`:** `Conversation`.

---

### `GET /conversations/:id/messages`

История сообщений.

**Query:** `?page=1&limit=50` (сортировка: новые последними или `?before=<messageId>` для курсорной пагинации).

**Ответ `200`:** `Message[]`.

---

### `POST /conversations/:id/messages`

Отправить сообщение.

**Тело:** `{ "text": "Привет!" }` (1–4000 символов)

**Ответ `201`:** `Message`.

---

### `PATCH /conversations/:id/read`

Пометить все сообщения в беседе прочитанными.

**Ответ:** `204`

---

## Communities

### `GET /communities`

Список сообществ (все / мои — query `?mine=true`).

**Ответ `200`:** `Community[]`.

---

### `POST /communities`

Создать сообщество.

**Тело:**

```json
{
  "name": "Мемологи",
  "description": "Только лучшие мемы"
}
```

**Ответ `201`:** `Community` (создатель — `isAdmin: true`, `isMember: true`).

---

### `POST /communities/:id/join`

Вступить в сообщество.

**Ответ:** `204`

---

### `DELETE /communities/:id/leave`

Покинуть сообщество.

**Ответ:** `204`

---

## Memes

### `GET /memes`

Лента мемов.

**Query:** `?page=1&limit=20&source=upload|api`

**Ответ `200`:** пагинированный `Meme[]`.

---

### `POST /memes`

Загрузить мем. **Multipart:** `file` + `title` (string).

**Ответ `201`:** `Meme` (`source: "upload"`).

---

### `GET /memes/external`

Подтянуть мемы из внешнего API (прокси на сервере, чтобы не светить ключи на клиенте).

**Query:** `?count=5`

**Ответ `200`:** `Meme[]` (`source: "api"`).

---

### `POST /memes/:id/like`

**Ответ:** `204` или `{ "likes": 5 }`

---

## Notifications *(опционально, v1.1)*

### `GET /notifications`

**Ответ `200`:** пагинированный `Notification[]`.

### `PATCH /notifications/:id/read`

**Ответ:** `204`

### `POST /notifications/read-all`

**Ответ:** `204`

---

## Типы данных

Соответствуют `src/lib/types.ts`.

### User

```typescript
{
  id: string;
  name: string;
  username: string;
  avatar: string;          // URL или пустая строка
  bio?: string;
  city?: string;
  isOnline?: boolean;      // только для других пользователей
  isFriend?: boolean;      // контекст текущего пользователя
  isBlocked?: boolean;
  friendRequestSent?: boolean;
}
```

### Post

```typescript
{
  id: string;
  author: User;
  content: string;
  image?: string;
  likes: number;
  comments: number;
  reposts: number;
  createdAt: string;
  isLiked?: boolean;
}
```

### Message

```typescript
{
  id: string;
  senderId: string;
  text: string;
  createdAt: string;
  isRead?: boolean;
}
```

### Conversation

```typescript
{
  id: string;
  name: string;
  avatar: string;
  participants: User[];
  lastMessage?: Message;
  unreadCount: number;
  isGroup: boolean;
}
```

### Community

```typescript
{
  id: string;
  name: string;
  avatar: string;
  description: string;
  membersCount: number;
  isMember: boolean;
  isAdmin?: boolean;
}
```

### Meme

```typescript
{
  id: string;
  title: string;
  url: string;
  source: "upload" | "api";
  author?: User;
  likes: number;
  createdAt: string;
}
```

### Notification

```typescript
{
  id: string;
  type: "friend_request" | "like" | "comment" | "message" | "group_invite";
  text: string;
  from: User;
  createdAt: string;
  isRead: boolean;
}
```

---

## Интеграция с фронтендом

### Пример клиента (обёртка над fetch)

```typescript
const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:4000/v1";

let accessToken: string | null = null;

async function api<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const headers: HeadersInit = {
    "Content-Type": "application/json",
    ...options.headers,
  };
  if (accessToken) {
    (headers as Record<string, string>)["Authorization"] = `Bearer ${accessToken}`;
  }

  let res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
    credentials: "include", // для refresh cookie
  });

  if (res.status === 401 && path !== "/auth/refresh") {
    const refreshed = await fetch(`${API_BASE}/auth/refresh`, {
      method: "POST",
      credentials: "include",
    });
    if (refreshed.ok) {
      const { accessToken: newToken } = await refreshed.json();
      accessToken = newToken;
      (headers as Record<string, string>)["Authorization"] = `Bearer ${accessToken}`;
      res = await fetch(`${API_BASE}${path}`, { ...options, headers, credentials: "include" });
    }
  }

  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err?.error?.message ?? res.statusText);
  }

  if (res.status === 204) return undefined as T;
  return res.json();
}

// Регистрация
export async function register(data: {
  name: string;
  email: string;
  password: string;
  username?: string;
}) {
  const result = await api<{
    accessToken: string;
    expiresIn: number;
    user: User;
  }>("/auth/register", { method: "POST", body: JSON.stringify(data) });
  accessToken = result.accessToken;
  return result.user;
}

// Логин
export async function login(email: string, password: string) {
  const result = await api<{
    accessToken: string;
    expiresIn: number;
    user: User;
  }>("/auth/login", { method: "POST", body: JSON.stringify({ email, password }) });
  accessToken = result.accessToken;
  return result.user;
}
```

### Соответствие заготовкам

| Функция в `api-stubs.ts` | Эндпоинт |
|--------------------------|----------|
| `login` | `POST /auth/login` |
| `logout` | `POST /auth/logout` |
| `register` | `POST /auth/register` |
| `getCurrentUser` | `GET /users/me` |
| `getUserById` | `GET /users/:id` |
| `searchUsers` | `GET /users/search?q=` |
| `sendFriendRequest` | `POST /friends/request` |
| `acceptFriendRequest` | `POST /friends/accept` |
| `removeFriend` | `DELETE /friends/:userId` |
| `blockUser` | `POST /users/:id/block` |
| `unblockUser` | `DELETE /users/:id/block` |
| `getFriends` | `GET /friends` |
| `getBlockedUsers` | `GET /users/blocked` |
| `getFeed` | `GET /feed` |
| `createPost` | `POST /posts` |
| `likePost` | `POST /posts/:id/like` |
| `deletePost` | `DELETE /posts/:id` |
| `getConversations` | `GET /conversations` |
| `getMessages` | `GET /conversations/:id/messages` |
| `sendMessage` | `POST /conversations/:id/messages` |
| `createConversation` | `POST /conversations` |
| `getCommunities` | `GET /communities` |
| `createCommunity` | `POST /communities` |
| `joinCommunity` | `POST /communities/:id/join` |
| `leaveCommunity` | `DELETE /communities/:id/leave` |
| `getMemes` | `GET /memes` |
| `uploadMeme` | `POST /memes` |
| `fetchMemesFromApi` | `GET /memes/external` |
| `likeMeme` | `POST /memes/:id/like` |
| `updateProfile` | `PATCH /users/me` |
| `uploadAvatar` | `POST /users/me/avatar` |

---

## Безопасность (чеклист для бэкенда)

- [ ] HTTPS в production
- [ ] Refresh token в `httpOnly` cookie, ротация при каждом `/auth/refresh`
- [ ] Blacklist refresh tokens при logout
- [ ] Rate limit: login/register — 5 req/min на IP; API — 100 req/min на пользователя
- [ ] CORS: только `https://niki.app` и `http://localhost:3000`
- [ ] Валидация входных данных (zod / class-validator)
- [ ] Санитизация текста постов и сообщений (XSS)
- [ ] Проверка MIME-type загружаемых файлов на сервере
- [ ] Не раскрывать, существует ли email при login (единое сообщение об ошибке)

---

## WebSocket *(опционально, real-time)*

Для онлайн-статуса, новых сообщений и уведомлений:

```
wss://api.niki.app/v1/ws?token=<accessToken>
```

**События от сервера:**

| Событие | Payload |
|---------|---------|
| `message:new` | `Message` + `conversationId` |
| `user:online` | `{ userId, isOnline }` |
| `notification:new` | `Notification` |

Клиент отправляет `ping` каждые 30 с; сервер отвечает `pong`.

---

## Версионирование

- Текущая версия: **v1**
- Breaking changes → `/v2`
- Deprecation: заголовок `Sunset: Sat, 01 Jan 2028 00:00:00 GMT` + документация
