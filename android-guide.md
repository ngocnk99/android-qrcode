# Hướng dẫn sử dụng và phát triển dự án Android

## 1. Cấu trúc thư mục dự án

```
src/
  ├── app/                     # Thư mục chính chứa mã nguồn ứng dụng
  ├── gradle/                  # Cấu hình Gradle
  ├── .build.gradle.kts        # File cấu hình build chính
  ├── gradle.properties        # Thuộc tính Gradle
  ├── gradlew.bat             # Script build cho Windows
  └── local.properties         # Cấu hình local (SDK path, etc.)
```

### 1.1 Cấu trúc thư mục app/

```
app/
  ├── build/                  # Thư mục build tạm thời
  ├── libs/                   # Thư viện external JAR/AAR
  ├── src/                    # Mã nguồn
  │   ├── main/
  │   │   ├── java/          # Mã nguồn Java/Kotlin
  │   │   ├── res/           # Resources (layouts, drawables, etc.)
  │   │   └── AndroidManifest.xml
  │   ├── debug/             # Cấu hình cho debug build
  │   └── release/           # Cấu hình cho release build
  └── build.gradle.kts        # Cấu hình build của module app
```

## 2. Triển khai dự án

### 2.1. Chạy debug trên thiết bị Android

1. Kết nối thiết bị Android với máy tính
2. Bật chế độ Developer Options và USB Debugging trên thiết bị
3. Mở dự án trong Android Studio
4. Chọn thiết bị đích trong thanh công cụ
5. Nhấn nút "Run" (▶️) hoặc sử dụng phím tắt Shift + F10

### 2.2. Xuất file APK debug

```bash
./gradlew assembleDebug
```

File APK sẽ được tạo tại: `app/build/outputs/apk/debug/app-debug.apk`

### 2.3. Xuất file APK release

1. Tạo keystore (nếu chưa có):

```bash
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-alias
```

Có thể lỗi vì chưa thêm Thêm JDK vào PATH.
Có thể thay thế bằng lệnh dưới

```bash
"C:\Program Files\Java\jdk-version\bin\keytool" -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-alias
```

Cũng có thể thực hiện theo cách Tạo keystore trực tiếp từ Android Studio:

- Mở Android Studio
- Build -> Generate Signed Bundle / APK
- Chọn APK
- Click "Create new" để tạo keystore mới
- Điền các thông tin cần thiết:
  Key store path: đường dẫn lưu file keystore
  Password: mật khẩu cho keystore
  Alias: tên alias
  Alias password: mật khẩu cho alias
  Validity: 10000
  Certificate: thông tin về tổ chức

2. Cấu hình signing trong `app/build.gradle.kts`:

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("my-release-key.jks")
            storePassword = "your_store_password"
            keyAlias = "my-alias"
            keyPassword = "your_key_password"
        }
    }
}
```

3. Build release APK:

```bash
./gradlew assembleRelease
```

### 2.4. Xuất file AAB (Android App Bundle)

```bash
./gradlew bundleRelease
```

File AAB sẽ được tạo tại: `app/build/outputs/bundle/release/app-release.aab`

## 3. Tùy chỉnh ứng dụng

### 3.1. Đổi tên ứng dụng

1. Mở file `app/src/main/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">Tên ứng dụng mới</string>
</resources>
```

2. Cập nhật AndroidManifest.xml:

```xml
<application
    android:label="@string/app_name"
    ...>
```

### 3.2. Thêm thư viện

#### Thêm thư viện từ Maven/Google

Trong file `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Thêm các thư viện khác
}
```

#### Thêm file JAR/AAR

1. Copy file JAR/AAR vào thư mục `app/libs/`
2. Thêm dependency trong `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
}
```

## 4. Các lưu ý quan trọng

### 4.1. Debug

- Sử dụng `BuildConfig.DEBUG` để kiểm tra môi trường
- Log chỉ nên được bật trong debug builds
- Đặt breakpoints để debug trong Android Studio

### 4.2. Release

- Xóa tất cả logs và debug code
- Kiểm tra ProGuard rules
- Test kỹ trên file release trước khi phát hành
- Backup keystore file an toàn

### 4.3. Quản lý phiên bản

Trong `app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        versionCode = 1
        versionName = "1.0.0"
    }
}
```
