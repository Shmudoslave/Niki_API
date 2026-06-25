# Niki Platform

**Бэкенд для социальной сети и вишлиста «Ники»**

Spring Boot 4.1.0 + PostgreSQL + JWT

---

## 🚀 Быстрый старт

### Требования
- Java 21 (JDK)
- Maven 3.9+
- Доступ к серверу `104.128.137.177`

### Установка
```bash
git clone <repo-url>
cd niki-platform
./mvnw clean package -DskipTests
java -jar target/niki-platform-0.0.1-SNAPSHOT.jar
```


# API: Users
⚠️ В разработке
``` 
GET	/api/v1/users/me	Текущий пользователь
PATCH	/api/v1/users/me	Обновить профиль
GET	/api/v1/users/{id}	Профиль по ID
GET	/api/v1/users/search?q=	Поиск
```
