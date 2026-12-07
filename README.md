# سينما السيارة · Car Cinema

تطبيق أندرويد تجريبي يعرض فيديو على شاشة Android Auto. يظهر على المحاكي (DHU) ولم يُختبر عرض الفيديو فيه بعد، **ولا يظهر على السيارة الحقيقية**. أطرحه للمناقشة.

> للاستعمال والسيارة واقفة فقط.

## الفكرة

- `CarAppService` بتصنيف `NAVIGATION`.
- `NavigationTemplate` مع `SurfaceCallback`، وExoPlayer يرسم على السطح.
- تثبيت جانبي (غير منشور على Google Play).

## المشكلة

عند وصل الهاتف بالسيارة يظهر في السجل:

```
PlayGearheadService com.carscreen.video, app owners empty
W CAR.VALIDATOR: Package DENIED; failed all other checks [com.carscreen.video]
```

البيئة: سيارة Kia، هاتف realme C71 (أندرويد 15)، Android Auto 18.1.

## ما جُرّب ولم ينفع

- تفعيل «مصادر غير معروفة»، و«وضع التطبيق» = مطوّر.
- بناء غير قابل للتنقيح (`isDebuggable = false`).
- التثبيت بـ `adb install -i com.google.android.packageinstaller` ثم `-i com.android.vending`.
- فلاتر `androidx.car.app.action.NAVIGATE` و`geo:`، واستدعاء `NavigationManager.navigationStarted()`.
- تعطيل الخدمة ثم تفعيلها لإجبار إعادة الفحص (لم يُعد Android Auto الفحص).

## ملاحظات

- على نفس السيارة تظهر Waze وMAPS.ME (من المتجر)، وتطبيق وسائط مثبّت يدوياً.
- على DHU لا يُرفض التطبيق.
- في السجل يأتي الرفض قبل سطر تطبيق إعداد `allow_unknown_sources` بثانية إلى ثانيتين. هذه ملاحظة وليست سبباً مؤكداً.

## الأسئلة

1. ما الذي يدخل ضمن "all other checks" لتطبيقات القوالب؟
2. هل ظهر عند أحدكم تطبيق قوالب مثبّت يدوياً على سيارة حقيقية مع Android Auto 18؟

## English

A sideloaded Car App Library (navigation template) app that draws video on the car surface. It is listed and accepted on the Desktop Head Unit, but on a real car (Kia, Android 15, Android Auto 18.1) `CAR.VALIDATOR` logs `Package DENIED; failed all other checks`, even with "Unknown sources" enabled and developer application mode. Media apps sideloaded on the same phone appear fine. Has anyone solved this?

## البناء

```
./gradlew assembleDebug
```
