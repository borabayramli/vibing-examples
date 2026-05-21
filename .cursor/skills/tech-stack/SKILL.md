---
name: tech-stack
description: Proje teknoloji stack'i ve versiyon bilgileri. Yeni proje oluştururken, bağımlılık eklerken veya konfigürasyon yaparken bu versiyonları kullan.
---

# Proje Teknoloji Stack'i

## Versiyon Bilgileri

| Teknoloji | Versiyon | Not |
|-----------|----------|-----|
| Java | 21 (LTS) | `--enable-preview` kullanılabilir |
| Spring Boot | 3.3.x | Jakarta EE 10 |
| Maven | 3.9+ | Wrapper kullan |
| Veritabanı | H2 | Dev/Test için |

## Maven Proje Şablonu

Yeni proje oluştururken bu `pom.xml` şablonunu kullan:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.0</version>
        <relativePath/>
    </parent>
    
    <groupId>com.company</groupId>
    <artifactId>project-name</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>project-name</name>
    
    <properties>
        <java.version>21</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        
        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

## Application Properties

### application.yml (Geliştirme)

```yaml
spring:
  application:
    name: project-name
  
  datasource:
    url: jdbc:h2:mem:devdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  
  h2:
    console:
      enabled: true
      path: /h2-console
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true

server:
  port: 8080

logging:
  level:
    root: INFO
    com.company: DEBUG
    org.hibernate.SQL: DEBUG
```

## Temel Bağımlılıklar

### Zorunlu

| Bağımlılık | Açıklama |
|------------|----------|
| spring-boot-starter-web | REST API |
| spring-boot-starter-data-jpa | Veritabanı erişimi |
| spring-boot-starter-validation | Bean validation |
| h2 | Veritabanı |
| lombok | Boilerplate azaltma |

### Opsiyonel (İhtiyaca Göre Ekle)

| Bağımlılık | Ne Zaman Ekle |
|------------|---------------|
| spring-boot-starter-security | Kimlik doğrulama gerektiğinde |
| spring-boot-starter-actuator | Monitoring gerektiğinde |
| springdoc-openapi-starter-webmvc-ui | Swagger/OpenAPI için |
| mapstruct | DTO mapping için (Lombok yerine) |

### Swagger Ekleme

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```

Erişim: `http://localhost:8080/swagger-ui.html`

## Proje Yapısı

```
project-name/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/company/projectname/
│   │   │       ├── ProjectNameApplication.java
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       │   └── impl/
│   │   │       ├── repository/
│   │   │       ├── model/
│   │   │       │   ├── entity/
│   │   │       │   ├── dto/
│   │   │       │   └── enums/
│   │   │       ├── exception/
│   │   │       └── util/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   └── test/
│       └── java/
└── README.md
```

## Java 21 Özellikleri

Kullanılabilecek Java 21 özellikleri:

```java
// Record patterns
if (obj instanceof Point(int x, int y)) {
    System.out.println(x + ", " + y);
}

// Pattern matching for switch
String result = switch (obj) {
    case Integer i -> "Integer: " + i;
    case String s -> "String: " + s;
    case null -> "null";
    default -> "Unknown";
};

// Sequenced Collections
list.getFirst();
list.getLast();
list.reversed();

// Virtual Threads (ihtiyaç halinde)
Thread.startVirtualThread(() -> {
    // task
});
```

## Hızlı Başlangıç Komutları

```bash
# Proje oluştur
mvn archetype:generate -DgroupId=com.company -DartifactId=project-name

# Çalıştır
mvn spring-boot:run

# Test
mvn test

# Package
mvn clean package -DskipTests

# H2 Console
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:devdb
```
