# Hướng dẫn Testing trong Android

## 1. Unit Tests (test/)

### 1.1. Cấu trúc thư mục
```
src/test/java/com/example/app/
  ├── ExampleUnitTest.java
  ├── utils/
  │   └── CalculatorTest.java
  ├── viewmodel/
  │   └── MainViewModelTest.java
  └── repository/
      └── UserRepositoryTest.java
```

### 1.2. Thiết lập Unit Test

```gradle
// app/build.gradle
dependencies {
    // JUnit
    testImplementation 'junit:junit:4.13.2'
    // Mockito cho mocking
    testImplementation 'org.mockito:mockito-core:5.3.1'
    // Coroutines testing
    testImplementation 'org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.1'
}
```

### 1.3. Viết Unit Test
```java
public class CalculatorTest {
    private Calculator calculator;

    @Before
    public void setup() {
        calculator = new Calculator();
    }

    @Test
    public void add_isCorrect() {
        assertEquals(4, calculator.add(2, 2));
    }

    @Test
    public void divide_byZero_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.divide(10, 0);
        });
    }
}
```

### 1.4. Testing với Mockito
```java
@RunWith(MockitoJUnitRunner.class)
public class UserRepositoryTest {
    @Mock
    private ApiService apiService;
    
    @InjectMocks
    private UserRepository userRepository;

    @Test
    public void getUserData_success() {
        // Arrange
        User mockUser = new User("John");
        when(apiService.getUser(anyString())).thenReturn(mockUser);

        // Act
        User result = userRepository.getUser("123");

        // Assert
        assertEquals("John", result.getName());
        verify(apiService).getUser("123");
    }
}
```

### 1.5. Cách chạy Unit Tests

1. **Từ Android Studio:**
   - Click chuột phải vào class test
   - Chọn "Run 'TestClassName'"
   - Hoặc: Ctrl + Shift + F10 (Windows/Linux)

2. **Từ Terminal:**
```bash
# Chạy tất cả unit tests
./gradlew test

# Chạy test cho flavor cụ thể
./gradlew testDebugUnitTest

# Chạy test cho một class
./gradlew test --tests "com.example.app.CalculatorTest"
```

## 2. Instrumented Tests (androidTest/)

### 2.1. Cấu trúc thư mục
```
src/androidTest/java/com/example/app/
  ├── ExampleInstrumentedTest.java
  └── ui/
      ├── MainActivityTest.java
      └── LoginFragmentTest.java
```

### 2.2. Thiết lập Instrumented Tests

```gradle
dependencies {
    // Core testing
    androidTestImplementation 'androidx.test:core:1.5.0'
    androidTestImplementation 'androidx.test:runner:1.5.2'
    androidTestImplementation 'androidx.test:rules:1.5.0'
    
    // Espresso
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
    androidTestImplementation 'androidx.test.espresso:espresso-contrib:3.5.1'
    
    // UI Automator
    androidTestImplementation 'androidx.test.uiautomator:uiautomator:2.2.0'
}
```

### 2.3. Test UI với Espresso
```java
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule = 
        new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void clickLoginButton_opensLoginScreen() {
        // Tìm và click button
        onView(withId(R.id.login_button))
            .perform(click());

        // Verify màn hình login hiển thị
        onView(withId(R.id.login_screen))
            .check(matches(isDisplayed()));
    }

    @Test
    public void enterUsername_showsInTextField() {
        String testUsername = "user123";

        // Nhập text
        onView(withId(R.id.username_input))
            .perform(typeText(testUsername), closeSoftKeyboard());

        // Verify text hiển thị
        onView(withId(R.id.username_input))
            .check(matches(withText(testUsername)));
    }
}
```

### 2.4. Testing với RecyclerView
```java
@Test
public void recyclerView_scrollToItem_clicksItem() {
    // Scroll đến item thứ 15
    onView(withId(R.id.recycler_view))
        .perform(RecyclerViewActions.scrollToPosition(15));

    // Click vào item
    onView(withId(R.id.recycler_view))
        .perform(RecyclerViewActions.actionOnItemAtPosition(15, click()));

    // Verify detail screen hiển thị
    onView(withId(R.id.detail_screen))
        .check(matches(isDisplayed()));
}
```

### 2.5. Cách chạy Instrumented Tests

1. **Từ Android Studio:**
   - Click chuột phải vào class test
   - Chọn "Run 'TestClassName'"
   - Hoặc sử dụng shortcut: Ctrl + Shift + F10

2. **Từ Terminal:**
```bash
# Chạy tất cả instrumented tests
./gradlew connectedAndroidTest

# Chạy test cho flavor cụ thể
./gradlew connectedDebugAndroidTest
```

## 3. Best Practices Testing

### 3.1. Cấu trúc Test
1. **Given/Arrange**: Thiết lập điều kiện test
2. **When/Act**: Thực hiện hành động cần test
3. **Then/Assert**: Kiểm tra kết quả

### 3.2. Quy tắc F.I.R.S.T
- **Fast**: Tests phải chạy nhanh
- **Independent**: Tests không phụ thuộc nhau
- **Repeatable**: Kết quả nhất quán mỗi lần chạy
- **Self-validating**: Pass/Fail tự động
- **Timely**: Viết test song song với code

### 3.3. Tips cho Android Testing
1. **Unit Tests:**
   - Mock dependencies
   - Test business logic
   - Không phụ thuộc Android framework

2. **UI Tests:**
   - Test main user flows
   - Xử lý async operations
   - Tránh flaky tests (tests không ổn định)

3. **General:**
   - Đặt tên test rõ ràng
   - Một test chỉ test một thứ
   - Comment test cases phức tạp