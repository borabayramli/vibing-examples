# Java Tasarım Desenleri

## Dependency Injection

### Constructor Injection (Tercih Edilen)

```java
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository, 
                        PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
    }
}
```

### Field Injection (Kaçınılması Gereken)

```java
// ❌ Kullanma
@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
}
```

## Service Layer Pattern

```java
// Interface tanımla
public interface UserService {
    User findById(Long id);
    User create(UserCreateDto dto);
    void delete(Long id);
}

// Implementation
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Transactional
    public User create(UserCreateDto dto) {
        User user = userMapper.toEntity(dto);
        return userRepository.save(user);
    }
}
```

## DTO Pattern

```java
// Entity - veritabanı ile eşleşir
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String passwordHash;  // Hassas veri
    private LocalDateTime createdAt;
}

// Response DTO - API'ye döner
public record UserResponseDto(
    Long id,
    String email,
    LocalDateTime createdAt
) { }

// Request DTO - API'den gelir
public record UserCreateDto(
    @NotBlank String email,
    @NotBlank @Size(min = 8) String password
) { }
```

## Builder Pattern

```java
// Lombok ile
@Builder
public class SearchCriteria {
    private String keyword;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer page;
    private Integer size;
}

// Kullanım
SearchCriteria criteria = SearchCriteria.builder()
    .keyword("java")
    .startDate(LocalDate.now().minusDays(30))
    .page(0)
    .size(20)
    .build();
```

## Optional Kullanımı

```java
// ✅ Doğru kullanım
public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
}

// Çağıran tarafta
User user = userService.findByEmail(email)
    .orElseThrow(() -> new UserNotFoundException(email));

// Veya default değer
User user = userService.findByEmail(email)
    .orElse(User.anonymous());

// ❌ Yanlış - Optional'ı parametre olarak geçme
public void process(Optional<User> user) { }

// ❌ Yanlış - Optional.get() kontrolsüz kullanma
User user = optional.get();
```

## Exception Handling

```java
// Özel exception tanımla
public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException(Long id) {
        super("Kullanıcı bulunamadı: " + id);
    }
}

// Global exception handler
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}

// Error response DTO
public record ErrorResponse(
    int status,
    String message,
    LocalDateTime timestamp
) {
    public ErrorResponse(int status, String message) {
        this(status, message, LocalDateTime.now());
    }
}
```

## Repository Pattern

```java
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.status = :status")
    List<User> findByStatus(@Param("status") UserStatus status);

    @Query("""
        SELECT u FROM User u 
        WHERE u.createdAt BETWEEN :start AND :end
        ORDER BY u.createdAt DESC
        """)
    List<User> findByCreatedAtBetween(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
}
```
