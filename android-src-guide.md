# Hướng dẫn chi tiết về cấu trúc app/src

## 1. Cấu trúc thư mục app/src
```
app/src/
  ├── androidTest/            # Instrumented tests
  ├── main/                   # Mã nguồn chính
  │   ├── java/              # Java/Kotlin source code
  │   ├── res/               # Resources
  │   └── AndroidManifest.xml
  └── test/                  # Unit tests
```

## 2. AndroidManifest.xml
File này là trái tim của ứng dụng Android, khai báo thông tin cơ bản của ứng dụng.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.app">

    <!-- Permissions -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.CAMERA" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/AppTheme">

        <!-- Activities -->
        <activity android:name=".MainActivity">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Services -->
        <service android:name=".MyService" />

        <!-- Receivers -->
        <receiver android:name=".MyReceiver" />

        <!-- Providers -->
        <provider
            android:name=".MyContentProvider"
            android:authorities="com.example.app.provider" />
    </application>
</manifest>
```

### Các thành phần chính trong AndroidManifest:
1. **Package name**: Định danh duy nhất cho ứng dụng
2. **Permissions**: Các quyền ứng dụng cần
3. **Application**: Cấu hình chung của ứng dụng
4. **Activities**: Các màn hình trong ứng dụng
5. **Services**: Các service chạy ngầm
6. **Receivers**: Broadcast receivers
7. **Providers**: Content providers

## 3. Thư mục res/
```
res/
  ├── drawable/              # Images và graphics
  ├── layout/               # Layout XML files
  ├── menu/                 # Menu resource files
  ├── navigation/           # Navigation graphs
  ├── values/              # Value resources
  └── xml/                 # Các file cấu hình khác
```

### 3.1. drawable/
Chứa tất cả resources liên quan đến hình ảnh:
```
drawable/
  ├── ic_launcher.png       # Icon ứng dụng
  ├── button_background.xml # Shape drawable
  ├── ripple_effect.xml    # Hiệu ứng ripple
  └── selector.xml         # State list drawable
```

Ví dụ về selector.xml:
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_pressed="true">
        <shape>
            <solid android:color="#CCCCCC"/>
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="#FFFFFF"/>
        </shape>
    </item>
</selector>
```

### 3.2. layout/
Chứa các file định nghĩa giao diện:
```
layout/
  ├── activity_main.xml     # Layout cho MainActivity
  ├── fragment_home.xml     # Layout cho Fragment
  ├── item_list.xml        # Layout cho list item
  └── dialog_custom.xml    # Layout cho custom dialog
```

### 3.3. menu/
Định nghĩa các menu trong ứng dụng:
```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/menu_settings"
        android:icon="@drawable/ic_settings"
        android:title="@string/settings" />
</menu>
```

### 3.4. navigation/
Định nghĩa navigation graph cho Navigation Component:
```xml
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">
    <fragment
        android:id="@+id/homeFragment"
        android:name=".ui.HomeFragment">
        <action
            android:id="@+id/action_home_to_detail"
            app:destination="@id/detailFragment" />
    </fragment>
</navigation>
```

### 3.5. values/
Chứa các resource values:
```
values/
  ├── strings.xml          # String resources
  ├── colors.xml          # Color definitions
  ├── styles.xml         # Styles và themes
  ├── dimens.xml        # Dimension values
  └── arrays.xml        # Array resources
```

Ví dụ strings.xml:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">My App</string>
    <string name="hello_message">Hello, %1$s!</string>
</resources>
```

### 3.6. xml/
Chứa các file cấu hình khác:
```
xml/
  ├── preferences.xml      # Settings preferences
  ├── file_paths.xml      # FileProvider paths
  └── network_config.xml  # Network security config
```

## 4. Best Practices
1. **Tổ chức Resources:**
   - Sử dụng prefix cho resource names
   - Tách biệt styles và themes
   - Sử dụng dimens thay vì hardcode sizes

2. **Manifest:**
   - Khai báo đúng và đủ permissions
   - Cấu hình screen orientation
   - Xử lý runtime permissions

3. **Layout:**
   - Sử dụng ConstraintLayout cho layouts phức tạp
   - Tránh nested layouts sâu
   - Tái sử dụng layouts bằng include/merge

4. **Drawable:**
   - Sử dụng vector drawables khi có thể
   - Tối ưu kích thước images
   - Đặt tên theo quy ước (ic_, bg_, etc.)