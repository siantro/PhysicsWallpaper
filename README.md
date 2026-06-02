# ⚛ Physics Live Wallpaper — دليل التثبيت الكامل

## هيكل الملفات

```
PhysicsWallpaper/
├── build.gradle                          ← إعدادات المشروع الرئيسية
├── settings.gradle                       ← اسم المشروع والمكتبات
├── gradle.properties                     ← خصائص Gradle
├── gradle/wrapper/
│   └── gradle-wrapper.properties        ← إصدار Gradle
└── app/
    ├── build.gradle                      ← إعدادات التطبيق
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml           ← صلاحيات وتعريفات
        ├── java/com/physics/wallpaper/
        │   ├── Particle.kt               ← كلاس الجسيم + Vec2
        │   ├── PhysicsEngine.kt          ← محرك الفيزياء + التصادمات
        │   ├── WallpaperRenderer.kt      ← محرك الرسم (Canvas)
        │   ├── SensorHandler.kt          ← Accelerometer + Gyroscope
        │   ├── PhysicsWallpaperService.kt← حلقة اللعبة الرئيسية
        │   └── SettingsActivity.kt       ← شاشة الإعدادات
        └── res/
            ├── drawable/ic_launcher.xml
            ├── layout/activity_settings.xml
            ├── values/strings.xml
            ├── values/themes.xml
            └── xml/wallpaper_info.xml
```

---

## خطوات التثبيت

### الخطوة 1 — تثبيت Android Studio
1. اذهب إلى: https://developer.android.com/studio
2. حمّل وثبّت Android Studio (مجاني)
3. عند التشغيل الأول، اقبل كل الإعدادات الافتراضية

---

### الخطوة 2 — إنشاء مشروع جديد
1. افتح Android Studio
2. اختر **"New Project"**
3. اختر **"Empty Views Activity"**
4. اضبط الإعدادات:
   - **Name:** `PhysicsWallpaper`
   - **Package name:** `com.physics.wallpaper`
   - **Language:** `Kotlin`
   - **Minimum SDK:** `API 26 (Android 8.0)`
5. اضغط **Finish**

---

### الخطوة 3 — نسخ الملفات

#### أ) استبدل ملفات build
- انسخ محتوى `build.gradle` (المجلد الجذري) → استبدل الملف الموجود
- انسخ محتوى `app/build.gradle` → استبدل الملف الموجود
- انسخ محتوى `settings.gradle` → استبدل الملف الموجود
- انسخ محتوى `gradle.properties` → استبدل الملف الموجود
- انسخ محتوى `gradle/wrapper/gradle-wrapper.properties` → استبدل الملف الموجود

#### ب) ملفات Kotlin (المصدر)
المسار: `app/src/main/java/com/physics/wallpaper/`
- احذف الملفات الموجودة (`MainActivity.kt`)
- أنشئ الملفات التالية وانسخ محتواها:
  - `Particle.kt`
  - `PhysicsEngine.kt`
  - `WallpaperRenderer.kt`
  - `SensorHandler.kt`
  - `PhysicsWallpaperService.kt`
  - `SettingsActivity.kt`

#### ج) ملفات الموارد (res)
- `app/src/main/AndroidManifest.xml` ← استبدل الموجود
- `app/src/main/res/layout/activity_settings.xml` ← استبدل أو أنشئ
- `app/src/main/res/values/strings.xml` ← استبدل
- `app/src/main/res/values/themes.xml` ← استبدل
- `app/src/main/res/xml/wallpaper_info.xml` ← أنشئ مجلد `xml` وضع الملف فيه
- `app/src/main/res/drawable/ic_launcher.xml` ← أنشئ الملف

---

### الخطوة 4 — مزامنة المشروع
1. بعد نسخ كل الملفات، في Android Studio:
   - اضغط **File → Sync Project with Gradle Files**
   - أو اضغط زر الفيل 🐘 في شريط الأدوات
2. انتظر حتى ينتهي التحميل (قد يأخذ دقيقتين أول مرة)

---

### الخطوة 5 — بناء APK
1. من القائمة: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. انتظر حتى ينتهي البناء
3. اضغط **"locate"** في الإشعار الذي يظهر
4. ستجد الملف في:
   `app/build/outputs/apk/debug/app-debug.apk`

---

### الخطوة 6 — نقل APK للهاتف
**طريقة USB:**
1. وصّل هاتفك بالكمبيوتر
2. فعّل "USB Debugging" من إعدادات المطوّرين
3. انسخ `app-debug.apk` للهاتف
4. افتح الملف على الهاتف وثبّته

**طريقة ADB (أسرع):**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

### الخطوة 7 — تفعيل الخلفية
1. افتح تطبيق **"Physics Wallpaper"** من قائمة التطبيقات
2. اضبط عدد الجسيمات (5 إلى 40)
3. اضغط **"تفعيل كخلفية حية"**
4. في الشاشة التي تفتح، اختر **"Set wallpaper"**
5. اختر **"Home screen"** أو **"Home and lock screen"**

---

## ملاحظات تقنية

### حلقة اللعبة (Game Loop)
```
كل إطار (16ms = 60FPS):
  ├── [Input]   SensorHandler.onSensorChanged() → قراءة Accelerometer
  ├── [Physics] PhysicsEngine.step() → تحديث الفيزياء والتصادمات
  └── [Render]  WallpaperRenderer.draw() → رسم على Canvas
```

### إدارة الذاكرة
- الجسيمات محجوزة مرة واحدة عند البدء (لا تخصيص ديناميكي في الحلقة)
- Trail يستخدم `ArrayDeque` بحجم ثابت = 16 نقطة
- `Paint` و `RadialGradient` محجوزان مسبقاً

### التكيّف مع البطارية
| البطارية | FPS   | زمن الإطار |
|---------|-------|-----------|
| > 50%   | 60    | 16ms      |
| 30–50%  | 30    | 33ms      |
| 15–30%  | 20    | 50ms      |
| < 15%   | 10    | 100ms     |

### إيقاف الحلقة
- `onVisibilityChanged(false)` يوقف الحلقة والمستشعرات فوراً
- `BroadcastReceiver` للبطارية يعمل فقط عند تشغيل الخلفية
