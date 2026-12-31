# الهاتف — One UI Phone (ASL Design)

تطبيق هاتف واتصال أصيل لنظام Android مبني بـ **Kotlin** و**Jetpack Compose** و**Android Telecom (`InCallService` / `TelecomManager` / `RoleManager`)** بتصميم مستوحى من **Samsung One UI 7 / One UI 8** مع دعم كامل للغة العربية (**RTL**) ووضع داكن متكامل و**16 خلفية مكالمات متحركة مدمجة تعمل دون إنترنت**.

## المزايا الرئيسية
- **تطبيق هاتف افتراضي حقيقي**: يدعم `InCallService` و`TelecomManager` و`RoleManager` (`ROLE_DIALER`) لاستقبال وإجراء المكالمات الفعلية والرد والرفض والكتم ومكبر الصوت والبلوتوث والانتظار وتبديل المكالمات ولوحة DTMF.
- **شاشات اتصال كاملة (`CallActivity`)**: تعرض فوق شاشة القفل مع إشعارات `CallStyle` عالية الأولوية وتستخدم خلفية جهة الاتصال المتحركة أثناء المكالمات الواردة والصادرة والنشطة.
- **16 خلفية مكالمات متحركة دون إنترنت**: مرسومة برمجياً بتسريع عتادي ومُحسّنة للبطارية والأداء على أجهزة Snapdragon 7s Gen 2 / Adreno 710 (مثل **Redmi Note 13 Pro 5G** — Android 14).
- **إدارة كاملة**:
  - سجل المكالمات (`CallLog` مع دمج السجل المحلي وبحث وتصفية وفرز وحذف جماعي).
  - جهات الاتصال (`ContactsContract`: قراءة، إضافة، تعديل، حذف، بحث، فهرس أبجدي سريع).
  - لوحة المفاتيح مع اقتراحات ذكية ونسخ ولصق واختيار الشريحة (Dual-SIM).
  - المفضلة مع إعادة الترتيب والاتصال السريع.
  - الإعدادات الكاملة (المظهر فاتح/داكن/تلقائي، العربية RTL / English LTR، التحكم بالحركة والاهتزاز، الشرائح، الخصوصية، التخزين).

## بناء APK تلقائياً عبر GitHub Actions

يتضمن المشروع سير عمل جاهز في:
`.github/workflows/build-apk.yml`

1. ارفع المشروع إلى مستودع GitHub (أو اربط GitHub مباشرة من AI Studio).
2. يعمل البناء تلقائياً عند كل `push` أو `pull_request` على `main` / `master`، أو يدوياً من تبويب **Actions ← Build One UI Phone APK ← Run workflow**.
3. بعد اكتمال البناء، افتح التشغيل وحمّل الملف المضغوط من **Artifacts ← `One-UI-Phone-APK`**.
4. فك الضغط وثبّت ملف **`app-debug.apk`** على هاتفك (مثل Redmi Note 13 Pro 5G).

## البناء المحلي (Android Studio / CLI)

```bash
chmod +x gradlew
./gradlew assembleDebug
```

مسار ملف الـ APK الناتج:
`app/build/outputs/apk/debug/app-debug.apk`
