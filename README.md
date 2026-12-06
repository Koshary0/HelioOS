# HelioOS

اسم HelioOS اسم عمل مؤقت وقابل للتغيير قبل أول إصدار رسمي.

HelioOS مشروع روم مخصص عام مبني على Android 16 عبر LineageOS 23.2، غير مرتبط بجهاز أو شركة أو معالج معين. أي جهاز يملك شجرة جهاز (Device Tree) وكيرنل وملفات Vendor متوافقة مع LineageOS يمكن بناؤه بهذا المشروع، بنفس الطريقة التي تعمل بها مشاريع الرومات المعدلة العامة. الهوية البصرية: لوجو المدار بتدرج بنفسجي #7C3AED إلى أزرق #2563EB على خلفية سوداء.

## هيكل المستودع

| المسار | المحتوى |
|---|---|
| `manifest/helio.xml` | ملف local manifest عام يضيف `vendor/helio` فقط، دون أي جهاز |
| `manifest/examples/` | أمثلة ملفات local manifest لإضافة أشجار جهاز معين، وقالب عام لأي جهاز |
| `vendor/helio/config/` | إعدادات البناء والإصدار والتحديثات |
| `vendor/helio/overlay/` | طبقات RRO وموارد إطار العمل |
| `vendor/helio/bootanimation/` | أنيميشن الإقلاع الافتراضي 1080x2400، ويمكن استبداله بأي دقة تناسب الجهاز |
| `vendor/helio/branding/` | اللوجو بصيغ PNG |
| `products/templates/` | قالب ملف منتج عام لأي جهاز |
| `products/examples/` | مثال كامل لملف منتج جاهز (rosemary) |
| `scripts/` | سكربتات الإعداد والمزامنة والبناء والمفاتيح |
| `ota/examples/` | مثال ملف JSON لتطبيق التحديثات، ويتم إنشاء ملف لكل جهاز بنفس الصيغة |

## إضافة جهاز جديد

1. انسخ `manifest/examples/TEMPLATE.xml` إلى `.repo/local_manifests/<device>.xml` واستبدل القيم `VENDOR` و `DEVICE` و `PLATFORM` و `ORG` ببيانات شجرات الجهاز، أو استخدم أحد الأمثلة الجاهزة إن وجد.
2. انسخ `products/templates/helio_device.mk.template` إلى شجرة الجهاز باسم `helio_<device>.mk` واستبدل القيم التوضيحية فيه، مع ملف `AndroidProducts.mk` كما في `products/examples/`.
3. ابن الجهاز بالأمر `bash scripts/build.sh <device>`.

## المزامنة

```bash
mkdir -p ~/android/helio
cd ~/android/helio
repo init -u https://github.com/LineageOS/android.git -b lineage-23.2 --git-lfs
mkdir -p .repo/local_manifests
cp manifest/helio.xml .repo/local_manifests/helio.xml
repo sync -c -j$(nproc --all)
```

أو مباشرة:

```bash
bash scripts/sync.sh
```

يجب أن يطابق فرع `repo init` فروع أشجار الجهاز المستخدمة، وعند الانتقال إلى فرع أحدث من LineageOS يتم تغيير الفرع وقيم `revision` في ملفات الأمثلة معا في نفس الخطوة.

## البناء

```bash
bash scripts/setup-env.sh
bash scripts/sync.sh
bash scripts/build.sh <device>
```

أو يدويا من جذر شجرة السورس:

```bash
source build/envsetup.sh
lunch helio_<device>-userdebug
mka bacon
```

الناتج يكون في `out/target/product/<device>/` بصيغة ZIP قابلة للتفليش من الريكفري.

## مفاتيح التوقيع

```bash
bash scripts/generate-keys.sh ~/android/helio
```

تنشأ المفاتيح في `~/.android-certs/helio/` ولا ترفع إلى GitHub أبدا. للإصدارات الرسمية يتم ضبط المتغير `PRODUCT_DEFAULT_DEV_CERTIFICATE` على مسار مفتاح releasekey.

## التحديثات OTA

بعد بناء ملف ZIP لأي جهاز:

```bash
python3 scripts/ota.py out/target/product/<device>/<file>.zip <device>
```

يتم إنشاء أو تحديث `ota/<device>.json` بصيغة تطبيق LineageOS Updater، ويرفع ملف ZIP إلى رابط التحميل المطابق للقيمة `url` داخل الملف. خاصية `ro.helio.updater.url` مضبوطة في `vendor/helio/config/ota.mk`.
