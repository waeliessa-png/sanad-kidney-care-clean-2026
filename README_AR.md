# مشروع تطبيق سند لرعاية مرضى الكلى – Android

هذا مشروع Android Studio مبدئي يغلّف نسخة HTML v10 داخل Android WebView، ويتيح تشغيلها محلياً دون اتصال بالإنترنت.

## ما يتضمنه المشروع
- تطبيق Android أصلي بغلاف Kotlin وWebView.
- واجهة نظام سند v10 مضمّنة في `app/src/main/assets/index.html` مع الشعار المضمّن داخل HTML.
- تفعيل JavaScript وDOM Storage وIndexedDB لتشغيل قاعدة البيانات المحلية.
- دعم اختيار ملفات XLSX/CSV/JSON من الهاتف عبر منتقي الملفات.
- جسر لحفظ ملفات XLSX وJSON المُصدّرة إلى مجلد Downloads/Sanad على Android 10 وما بعده.
- اسم الحزمة: `org.sanad.kidneycare`.
- الحد الأدنى Android 6.0 (API 23)، وTarget SDK 35.

## بناء APK باستخدام Android Studio
1. ثبّت Android Studio حديثاً مع Android SDK Platform 35 وJDK 17.
2. افتح مجلد `SanadAndroid` من Android Studio (Open Project).
3. انتظر Gradle Sync، واسمح بتنزيل Android Gradle Plugin ومكتبات Gradle المطلوبة.
4. من القائمة: Build → Build Bundle(s) / APK(s) → Build APK(s).
5. ملف APK التجريبي يظهر عادةً في:
   `app/build/outputs/apk/debug/app-debug.apk`
6. لإنتاج نسخة توزيع موقّعة: Build → Generate Signed Bundle / APK → APK، وأنشئ keystore خاصاً بالمؤسسة واحفظه بأمان.

## ملاحظات مهمة قبل التشغيل الفعلي
- بيانات المرضى تُحفظ محلياً في WebView/IndexedDB على الجهاز. لا تحذف بيانات التطبيق أو تخزنه قبل أخذ نسخة JSON احتياطية.
- احتفظ بمفتاح التوقيع (keystore) وكلمة مروره؛ فقدانهما يمنع تحديث التطبيق بنفس هوية التوقيع.
- لا يوجد خادم مركزي أو مزامنة بين الأجهزة في هذا الإصدار.
- رمز PIN داخل التطبيق ليس بديلاً عن حسابات مستخدمين وصلاحيات خادمية، ولا يحمي قاعدة البيانات من شخص لديه وصول تقني مباشر إلى الجهاز.
- لا تُدخل بيانات مرضى حقيقية قبل اختبار النسخ الاحتياطي والاستعادة، والاستيراد والتصدير، وإغلاق التطبيق وإعادة فتحه، وتجربة الطباعة على أجهزة المؤسسة.
- هذا المشروع لا يتضمن APK مبنياً؛ يجب تنفيذ البناء على جهاز يحتوي Android SDK/Android Studio. لم تكن أدوات Android SDK وGradle متاحة في بيئة إعداد هذا المشروع.

## تحديث واجهة النظام لاحقاً
استبدل `app/src/main/assets/index.html` بنسخة HTML المعتمدة الجديدة مع الإبقاء على الاسم نفسه، ثم أعد بناء APK. للحفاظ على بيانات المستخدمين، لا تغيّر `applicationId` ولا تمسح بيانات التطبيق.
