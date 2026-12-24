# سينما السيارة · Car Cinema

> **الحالة: مغلق.** يعمل على المحاكي (DHU) ولا يظهر على سيارة حقيقية. السبب المرجَّح معروف (انظر أدناه) ولم أجرّب الحل الرسمي. التفاصيل في [Issue #1](https://github.com/huseinst2004-dev/car-cinema/issues/1).

تطبيق أندرويد تجريبي يعرض فيديو على شاشة Android Auto. للاستعمال والسيارة واقفة فقط.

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

## السبب المرجَّح

تطبيقات Car App Library (القوالب) على سيارة حقيقية يجب أن تأتي من مصدر موثوق مثل Google Play، و«مصادر غير معروفة» لا تشملها. المحاكي لا يفرض ذلك. المرجع: https://developer.android.com/training/cars/testing

**غير مؤكد:** لم أجرّب Internal App Sharing أو مسار الاختبار الداخلي، وهما الطريقتان الرسميتان للتجربة على سيارة.

## ما جُرّب ولم ينفع

- تفعيل «مصادر غير معروفة»، و«وضع التطبيق» = مطوّر.
- بناء غير قابل للتنقيح (`isDebuggable = false`) وتوقيع release.
- التثبيت بـ `adb install -i com.google.android.packageinstaller` ثم `-i com.android.vending`.
- فلاتر `androidx.car.app.action.NAVIGATE` و`geo:`، واستدعاء `NavigationManager.navigationStarted()`.
- تعطيل الخدمة ثم تفعيلها لإجبار إعادة الفحص.

## تنبيهات

- تطبيق فيديو بتصنيف ملاحة قد يخالف سياسات Google Play، فلا ترفع شيئاً مشابهاً إلى حسابك دون مراجعتها.
- تطبيقات الوسائط الصوتية تختلف: يمكن تثبيتها يدوياً مع «مصادر غير معروفة».

## English

**Status: closed.** A sideloaded Car App Library (navigation template) app that draws video on the car surface. It works on the Desktop Head Unit but is denied on a real car (Kia, Android 15, Android Auto 18.1): `CAR.VALIDATOR: Package DENIED; failed all other checks`. Likely cause: Android Auto requires templated apps to be installed from a trusted source such as Google Play; "Unknown sources" does not apply to them ([docs](https://developer.android.com/training/cars/testing)). Not confirmed: Internal App Sharing was not tried. See [Issue #1](https://github.com/huseinst2004-dev/car-cinema/issues/1).

## البناء

```
./gradlew assembleDebug
```
