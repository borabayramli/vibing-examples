---
name: java-standards
description: Java projelerinde kod yazım standartlarını uygular. Adlandırma kuralları, proje yapısı, formatlama, tasarım desenleri ve test standartlarını içerir. Java kodu yazarken veya review ederken kullan.
---

# Java Kod Standartları

## Adlandırma Kuralları

| Tip | Format | Örnek |
|-----|--------|-------|
| Sınıf | PascalCase | `UserService`, `OrderController` |
| Arayüz | PascalCase, "I" öneki yok | `Repository`, `Validator` |
| Metot | camelCase, fiil ile başla | `getUserById()`, `calculateTotal()` |
| Değişken | camelCase | `userName`, `orderList` |
| Sabit | SCREAMING_SNAKE_CASE | `MAX_RETRY_COUNT`, `DEFAULT_TIMEOUT` |
| Paket | lowercase, tekil | `com.company.service`, `com.company.model` |

## Proje Yapısı

```
src/
├── main/
│   ├── java/
│   │   └── com/company/project/
│   │       ├── config/         # Konfigürasyon sınıfları
│   │       ├── controller/     # REST controller'lar
│   │       ├── service/        # İş mantığı
│   │       │   └── impl/       # Service implementasyonları
│   │       ├── repository/     # Veritabanı erişimi
│   │       ├── model/          # Entity sınıfları
│   │       │   ├── entity/     # JPA entity'leri
│   │       │   ├── dto/        # Data Transfer Object'ler
│   │       │   └── enums/      # Enum tipleri
│   │       ├── exception/      # Özel exception sınıfları
│   │       └── util/           # Yardımcı sınıflar
│   └── resources/
│       ├── application.yml
│       └── messages/           # i18n dosyaları
└── test/
    └── java/                   # Test sınıfları (aynı paket yapısı)
```

## Kod Formatlama

- **Girinti:** 4 boşluk (tab değil)
- **Satır uzunluğu:** Maksimum 120 karakter
- **Süslü parantez:** Aynı satırda aç, yeni satırda kapat
- **Boş satır:** Metotlar arasında 1 boş satır

```java
public class UserService {

    private final UserRepository userRepository;

    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }
}
```

## Tasarım Desenleri

Detaylı açıklamalar için [patterns.md](patterns.md) dosyasına bak.

### Temel Prensipler

- **Dependency Injection:** Constructor injection tercih et
- **Interface kullanımı:** Service katmanında interface tanımla
- **DTO kullanımı:** Entity'leri doğrudan dışarı açma
- **Builder pattern:** 3+ parametreli objelerde kullan
- **Optional:** Null dönebilecek metotlarda `Optional<T>` kullan

## Test Standartları

Detaylı açıklamalar için [testing.md](testing.md) dosyasına bak.

### Test Adlandırma

```java
@Test
void should_ReturnUser_When_ValidIdProvided() { }

@Test
void should_ThrowException_When_UserNotFound() { }
```

### Test Yapısı (Given-When-Then)

```java
@Test
void should_CalculateTotal_When_ItemsExist() {
    // Given
    List<Item> items = List.of(new Item("A", 100), new Item("B", 200));
    
    // When
    int total = calculator.calculateTotal(items);
    
    // Then
    assertThat(total).isEqualTo(300);
}
```

## Hızlı Kontrol Listesi

- [ ] Sınıf/metot/değişken adları kurallara uygun mu?
- [ ] Paket yapısı standart mı?
- [ ] Constructor injection kullanılmış mı?
- [ ] DTO'lar entity'lerden ayrı mı?
- [ ] Null kontrolü için Optional kullanılmış mı?
- [ ] Testler Given-When-Then yapısında mı?
