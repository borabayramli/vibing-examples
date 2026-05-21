# Java Test Standartları

## Test Sınıfı Yapısı

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void should_ReturnUser_When_ValidIdProvided() {
        // Given
        Long userId = 1L;
        User expectedUser = new User(userId, "test@email.com");
        when(userRepository.findById(userId)).thenReturn(Optional.of(expectedUser));

        // When
        User result = userService.findById(userId);

        // Then
        assertThat(result).isEqualTo(expectedUser);
        verify(userRepository).findById(userId);
    }

    @Test
    void should_ThrowException_When_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.findById(userId))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessageContaining("999");
    }
}
```

## Test Adlandırma Kuralları

```java
// Format: should_[Beklenen]_When_[Koşul]

@Test
void should_ReturnEmptyList_When_NoUsersExist() { }

@Test
void should_SaveUser_When_ValidDataProvided() { }

@Test
void should_ThrowValidationException_When_EmailInvalid() { }

@Test
void should_UpdateStatus_When_UserExists() { }
```

## Integration Test

```java
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void should_CreateUser_When_ValidRequest() throws Exception {
        // Given
        UserCreateDto request = new UserCreateDto("test@email.com", "password123");

        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("test@email.com"))
            .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void should_Return404_When_UserNotFound() throws Exception {
        mockMvc.perform(get("/api/users/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").exists());
    }
}
```

## Test Data Builder

```java
public class UserTestBuilder {

    private Long id = 1L;
    private String email = "default@email.com";
    private String name = "Test User";
    private UserStatus status = UserStatus.ACTIVE;

    public static UserTestBuilder aUser() {
        return new UserTestBuilder();
    }

    public UserTestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public UserTestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserTestBuilder withStatus(UserStatus status) {
        this.status = status;
        return this;
    }

    public User build() {
        return new User(id, email, name, status);
    }
}

// Kullanım
User user = aUser()
    .withEmail("custom@email.com")
    .withStatus(UserStatus.INACTIVE)
    .build();
```

## Assertion Örnekleri (AssertJ)

```java
// Temel assertion'lar
assertThat(result).isNotNull();
assertThat(result.getName()).isEqualTo("Test");
assertThat(result.getAge()).isGreaterThan(18);

// Koleksiyon assertion'ları
assertThat(users).hasSize(3);
assertThat(users).isEmpty();
assertThat(users).contains(user1, user2);
assertThat(users).extracting(User::getEmail)
    .containsExactly("a@test.com", "b@test.com");

// Exception assertion'ları
assertThatThrownBy(() -> service.process(null))
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessage("Input cannot be null");

assertThatCode(() -> service.validate(validInput))
    .doesNotThrowAnyException();
```

## Mock Kullanımı

```java
// Değer döndürme
when(repository.findById(1L)).thenReturn(Optional.of(user));
when(repository.findAll()).thenReturn(List.of(user1, user2));

// Exception fırlatma
when(repository.findById(999L)).thenThrow(new RuntimeException("DB error"));

// Void metot mock'lama
doNothing().when(repository).delete(any());
doThrow(new RuntimeException()).when(service).validate(null);

// Verify - metot çağrıldı mı?
verify(repository).save(any(User.class));
verify(repository, times(2)).findById(anyLong());
verify(repository, never()).delete(any());

// Argument capture
ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
verify(repository).save(captor.capture());
assertThat(captor.getValue().getEmail()).isEqualTo("test@email.com");
```

## Test Kategorileri

```java
// Unit test - hızlı, izole
@Tag("unit")
class UserServiceTest { }

// Integration test - Spring context
@Tag("integration")
@SpringBootTest
class UserControllerIntegrationTest { }

// Slow test - veritabanı, external servis
@Tag("slow")
class ExternalApiIntegrationTest { }
```

Maven ile çalıştırma:
```bash
# Sadece unit testler
mvn test -Dgroups="unit"

# Integration testler hariç
mvn test -DexcludedGroups="integration,slow"
```
