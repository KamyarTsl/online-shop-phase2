# Online Shop | فروشگاه اینترنتی

فروشگاه آموزشی جاوا با رابط خط فرمان که ثبت‌نام و ورود، پروفایل و آدرس، کاتالوگ، سبد، سفارش، پرداخت آزمایشی و نظر و امتیاز را پوشش می‌دهد. مدیر می‌تواند محصول، موجودی و وضعیت سفارش را مدیریت کند. داده‌ها در حافظه فرایند نگهداری می‌شوند و با خروج از برنامه از بین می‌روند.

## اطلاعات تحویل

کامیار توسلی، شماره دانشجویی ۴۰۲۱۳۴۱۰. پروژه به‌صورت انفرادی آماده شده است.

## ساختار پروژه

| مسیر | مسئولیت |
| --- | --- |
| `src/main/java/ir/aut/shop/Main.java` | نقطه شروع برنامه و اتصال اجزای آن |
| `src/main/java/ir/aut/shop/cli` | خواندن فرمان‌ها، نمایش نتیجه‌ها و تحویل محلی کد بازیابی |
| `src/main/java/ir/aut/shop/service` | هماهنگی سناریوها، داده‌های درون حافظه و قراردادهای سرویس |
| `src/main/java/ir/aut/shop/model` | موجودیت‌ها، اشیای مقداری، قواعد دامنه و نماهای فقط‌خواندنی |
| `docs/phase2-design.pdf` | مستند طراحی، پنج نمودار و توضیح تغییرات SOLID |
| `docs/uml` | فایل‌های قابل ویرایش Graphviz با پسوند `.dot` و نسخه‌های نمایش `.svg` |

## اجرا

از پوشه‌ای که `pom.xml` در آن است، با JDK و Maven اجرا کنید.

```sh
mvn compile
java -cp target/classes ir.aut.shop.Main
```

در ترمینال PowerShell ویندوز، با JDK می‌توان مراحل زیر را هم اجرا کرد.

```powershell
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java
javac -encoding UTF-8 -d target/classes $sources.FullName
java -cp target/classes ir.aut.shop.Main
```

هنگام شروع، برای حساب مدیر با ایمیل `admin@shop.local` یک رمز ۸ تا ۱۲۸ کاراکتری انتخاب کنید. فرمان `help` فهرست دستورها را نشان می‌دهد. در فرمان `pay`، پاسخ `y` یا `n` نتیجه شبیه‌ساز پرداخت را تعیین می‌کند.

برای خروجی گرفتن از فایل نمودار ویرایش‌شده، از دستور زیر استفاده کنید.

```sh
dot -Tsvg docs/uml/object-diagram.dot -o docs/uml/object-diagram.svg
```
