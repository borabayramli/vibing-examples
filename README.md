# Sprint Planner

Takımın sprint bazlı iş planlamasını tek ekrandan yönetebileceği bir araç.

## Teknoloji Stack

| Katman | Teknoloji |
|--------|-----------|
| Backend | Java 21, Spring Boot 3.3.0, Maven |
| Veritabanı | H2 (in-memory) |
| Frontend | React 18, TypeScript, Vite |
| API | REST, JSON |
| Auth | Spring Security (Basic Auth) |

## Proje Yapısı

```
wipecode/
├── sprint-planner-api/    # Backend (Spring Boot)
├── sprint-planner-ui/     # Frontend (React + TS)
└── docs/                  # Dokümanlar
```

## Hızlı Başlangıç

### Backend

```bash
cd sprint-planner-api
mvn spring-boot:run
```

API: http://localhost:8080
Swagger: http://localhost:8080/swagger-ui.html
H2 Console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:sprintdb)

### Frontend

```bash
cd sprint-planner-ui
npm install
npm run dev
```

UI: http://localhost:5173

### Demo Kullanıcılar

| E-posta | Şifre | Roller |
|---------|-------|--------|
| admin@company.com | admin123 | DEVELOPER, ANALYST, TESTER |
| ali@company.com | password123 | DEVELOPER |
| ayse@company.com | password123 | ANALYST, TESTER |
| veli@company.com | password123 | DEVELOPER |
| zeynep@company.com | password123 | TESTER |

## Özellikler

- Sprint oluşturma ve yönetme (sabit 2 hafta)
- Kullanıcı ve çoklu rol yönetimi (Developer, Analist, Tester)
- Task CRUD ve kanban board görünümü
- Task-kullanıcı atama (rol bazlı)
- Rol bazlı efor girişi
- Kapasite paneli ve aşım kontrolü (aşımda kayıt engellenir)
- Sprint özet metrikleri
