# Practice Software Testing — Contact form automation

Java 17+ / Maven / Selenium WebDriver / JUnit 5 ավտոմատ UI թեստեր։ Մանրամասն ներկայացման թեստ քեյսերը՝ [CONTACT_TEST_CASES.md](CONTACT_TEST_CASES.md)։

Contact UI թեստերը կազմակերպված են Page Object Model-ով. `framework/BaseUiTest`-ը կառավարում է զննարկիչը, `pages/ContactPage`-ը պահում է էջի selector-ներն ու գործողությունները, `testdata/ContactFormData`-ն տալիս է փորձնական տվյալները, իսկ `tests/ContactFormTests`-ը պարունակում է ստուգումները։ API թեստերը առանձին են, քանի որ դրանք HTTP հարցումներ են և browser page object չեն օգտագործում։

## Windows-ում գործարկում

Նախագծի պանակից բացել PowerShell կամ IntelliJ IDEA-ի Terminal-ը և գործարկել՝

```powershell
.\mvnw.cmd test
```

Սա գործարկում է Contact-ի UI և API ավտոմատ թեստերը։ Միայն UI թեստերը՝

```powershell
.\mvnw.cmd -Dtest=ContactFormTests test
```

Միայն API թեստերը՝

```powershell
.\mvnw.cmd -Dtest=ContactApiTests test
```

Դրական API POST թեստը (մեկ իրական test message է ստեղծում/ուղարկում) միացնելու համար՝

```powershell
.\mvnw.cmd -DrunContactPostTest=true -Dtest=ContactApiTests#validContactRequestReturnsSuccess test
```

Headless ռեժիմ՝

```powershell
.\mvnw.cmd -Dheadless=true test
```

`mvnw.cmd`-ը օգտագործում է PATH-ում եղած Maven-ը, իսկ եթե այն չկա՝ տեղային `.m2` Maven Wrapper cache-ը։ Պահանջվում է Java 17+ և Google Chrome։ Selenium Manager-ը կառավարում է համապատասխան ChromeDriver-ը։ Առաջին գործարկման ժամանակ Maven-ը ներբեռնում է Selenium/JUnit կախվածությունները, ուստի պետք է հասանելի լինի Maven repository-ն։

Հին Product Details/Checkout UI սյուիտը առանձին գործարկելու համար՝

```powershell
.\mvnw.cmd -Dtest=ToolshopUiTests test
```

UI-ի վավեր սցենարը Contact համակարգին ուղարկում է փորձնական հաղորդագրություն՝ `example.com`-ի պահուստավորված հասցեով։ API-ի դրական POST թեստը առանձին միացվում է, քանի որ այն նույնպես նոր հաղորդագրություն է ստեղծում։ Անձնական տվյալներ չեն օգտագործվում։
