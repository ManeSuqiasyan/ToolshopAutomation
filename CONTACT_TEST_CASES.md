# Contact հատվածի թեստային դեպքեր

**Կայք:** https://practicesoftwaretesting.com/contact  
**Թեստավորման տեսակ:** UI ֆունկցիոնալ, դրական, բացասական և սահմանային  
**Կատարման միջավայր:** Chrome, Maven, Selenium WebDriver, JUnit 5

| ID / Վերնագիր | Նախապայմաններ | Քայլեր | Թեստային տվյալներ | Սպասվող արդյունք |
|---|---|---|---|---|
| CT-01 — Contact ձևի դաշտերի առկայություն (դրական) | Կայքը հասանելի է, Chrome-ը բացված է | 1. Բացել Contact էջը։ 2. Ստուգել անուն, ազգանուն, email, subject, message դաշտերը և ուղարկելու կոճակը։ | URL՝ `/contact` | Բոլոր դաշտերն ու կոճակը տեսանելի և օգտագործելի են։ |
| CT-02 — Պարտադիր դաշտերը դատարկ ուղարկել (բացասական) | Contact էջը բաց է | 1. Ոչինչ չլրացնել։ 2. Սեղմել Send։ | Բոլոր դաշտերը դատարկ | Ձևը չի ուղարկվում։ Անուն, ազգանուն, email, subject և message դաշտերի մոտ ցուցադրվում են պարտադիր դաշտի սխալները։ |
| CT-03 — Սխալ email (բացասական) | Contact էջը բաց է | 1. Լրացնել մնացած պարտադիր դաշտերը վավեր տվյալներով։ 2. Email-ում գրել սխալ հասցե։ 3. Սեղմել Send։ | `not-an-email`; անուն՝ `QA`, ազգանուն՝ `Automation`, հաղորդագրություն՝ `Automated test message for the contact form validation flow.` | Email-ի սխալը ցուցադրվում է, հաջողության հաղորդագրություն չի երևում և հարցումը չի ընդունվում։ |
| CT-04 — Վավեր հարցում ուղարկել (դրական) | Contact էջը բաց է, օգտագործվում են միայն թեստային տվյալներ | 1. Լրացնել բոլոր պարտադիր դաշտերը։ 2. Subject-ում ընտրել հասանելի տարբերակ։ 3. Սեղմել Send։ | `QA Automation`; `qa.automation@example.com`; subject՝ ցանկի առաջին վավեր տարբերակը; հաղորդագրություն՝ `Automated test message for the contact form validation flow.` | Ձևը հաջողությամբ ուղարկվում է և էջում հայտնվում է հաստատման հաղորդագրություն։ |
| CT-05 — Պարտադիր դաշտի մեկ նիշ (սահմանային/դրական) | Contact էջը բաց է | 1. Անունում մուտքագրել մեկ նիշ։ 2. Մնացած դաշտերը լրացնել վավեր տվյալներով։ 3. Ուղարկել։ | Անուն՝ `A`; մնացածը՝ CT-04-ի տվյալներ | Եթե համակարգի պահանջներով մեկ նիշ անունը թույլատրելի է՝ ձևն ընդունվում է։ Եթե առկա է նվազագույն երկարության կանոն՝ համապատասխան դաշտային վավերացումն է ցուցադրվում։ Կատարման ժամանակ գրանցել կայքի փաստացի կանոնը։ |

CT-01-ից CT-04-ը ավտոմատացված են Page Object Model կառուցվածքով։ Թեստերը գտնվում են `src/test/java/com/toolshop/tests/ContactFormTests.java`-ում, իսկ էջի ընտրիչներն ու գործողությունները՝ `src/test/java/com/toolshop/pages/ContactPage.java`-ում։ CT-04-ը մեկ թեստային կոնտակտային գրառում է ուղարկում demo կայք՝ `example.com` պահուստավորված հասցեով։ CT-05-ը սահմանային դիտարկում է և մնում է ձեռքով հաստատվող՝ մինչև կայքի նվազագույն երկարության կանոնը հստակեցվի։

## API թեստ քեյսեր

Contact API-ի endpoint-ը `POST https://api.practicesoftwaretesting.com/messages` է։ Պահանջվում է JSON, իսկ հարցման հիմնական դաշտերն են `name`, `email`, `subject`, `message`։ Հաջող հարցումը պատասխանում է HTTP 200 և ստեղծված հաղորդագրության տվյալներով՝ ներառյալ `id` և `status: NEW`։

| ID / Վերնագիր | Նախապայմաններ | Քայլեր | Թեստային տվյալներ | Սպասվող արդյունք |
|---|---|---|---|---|
| API-CT-01 — Վավեր հաղորդագրության ուղարկում (դրական) | API-ն հասանելի է | 1. POST ուղարկել `/messages` հասցեին։ 2. Ստուգել status code-ն ու JSON պատասխանը։ | Վավեր name, email, subject, message | HTTP 200, JSON-ում վերադարձվում է հաղորդագրության ոչ դատարկ `id`, `status: NEW` և ուղարկված email-ը։ |
| API-CT-02 — Պարտադիր դաշտերի բացակայություն (բացասական) | API-ն հասանելի է | 1. POST ուղարկել դատարկ JSON `{}`։ 2. Ստուգել պատասխանը։ | `{}` | Հարցումը մերժվում է HTTP 422-ով, և պատասխանում նշվում են `subject` ու `message` պարտադիր դաշտերը։ |
| API-CT-03 — Առանց մուտքի հաղորդագրությունների ցանկը փակ է (անվտանգության բացասական) | API-ն հասանելի է, access token չկա | 1. GET ուղարկել `/messages` endpoint-ին առանց Authorization header-ի։ 2. Ստուգել status code-ն։ | Authorization header չկա | Վերադարձվում է HTTP 401 Unauthorized։ |

API քեյսերը ավտոմատացված են `src/test/java/ContactApiTests.java`-ում։ Swagger-ում success boolean է նկարագրված, սակայն իրական հաջող պատասխանը ստեղծված հաղորդագրության օբյեկտ էր. թեստը ստուգում է ստացված պատասխանի իրական դաշտերը։ API-ի փաստաթղթերում endpoint-ը նկարագրված է որպես email ուղարկող, ուստի դրական POST թեստը լռելյայն անջատված է։ Այն միացնելու համար գործարկել `mvnw.cmd -DrunContactPostTest=true -Dtest=ContactApiTests#validContactRequestReturnsSuccess test`։

## Page Object Model կառուցվածք

- `src/test/java/com/toolshop/framework/BaseUiTest.java` — ընդհանուր Chrome lifecycle-ը և WebDriver կարգավորումները։
- `src/test/java/com/toolshop/pages/ContactPage.java` — Contact էջի selector-ները, գործողություններն ու ընթերցվող վիճակը։
- `src/test/java/com/toolshop/testdata/ContactFormData.java` — UI թեստերի test data-ն։
- `src/test/java/com/toolshop/tests/ContactFormTests.java` — թեստային քայլերն ու ստուգումները։ Այստեղ էջի CSS selector-ներ չկան. թեստը կանչում է `ContactPage` մեթոդները։

## Գործարկում

Windows-ում նախագծի պանակից՝ `mvnw.cmd test`՝ UI և API սյուիտները միասին։ Միայն UI՝ `mvnw.cmd -Dtest=ContactFormTests test`, միայն ոչ փոփոխող API ստուգումներ՝ `mvnw.cmd -Dtest=ContactApiTests test`։ Դրական API ուղարկումը միացնել միայն մեկ անգամ՝ վերևի հրամանով։ Headless՝ `mvnw.cmd -Dheadless=true test`։
