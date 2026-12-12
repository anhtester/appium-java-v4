# appium-java-v4

Project mẫu **Mobile Test Automation với Appium 4 + Java** (Page Object Model, TestNG, Allure) – Anh Tester.

App test: **Anh Tester Book** (`com.anhtester.book`) chạy trên Android emulator `Pixel_10_Pro_XL` (Android 17),
và bản **desktop Windows** (Electron) qua driver **WinCore** của Appium 4 (xem [mục 7](#chạy-trên-windows-desktop-appium-4--wincore)).

- 📥 **Tải app desktop Windows:** [Book-AnhTester-1.0.0-win-x64.exe](https://github.com/anhtester/mobile-app-book/releases/download/v1.0.0/Book-AnhTester-1.0.0-win-x64.exe)
- 📥 **Tải app (APK Android):** [book-anhtester-1.0.0.apk](https://github.com/anhtester/mobile-app-book/releases/download/v1.0.0/book-anhtester-1.0.0.apk) (release [v1.0.0](https://github.com/anhtester/mobile-app-book/releases/tag/v1.0.0))
- Source code app (tự build Android/iOS): https://github.com/anhtester/mobile-app-book
- Web UI: https://book.anhtester.com/ · API: https://book.anhtester.com/swagger

> Source code khoá học cũ chạy **Appium 2.x** vẫn giữ nguyên tại:
> https://github.com/anhtester/AppiumJava122024_Multi_Platform

---

## 1. Công nghệ sử dụng

| Thành phần | Phiên bản |
|---|---|
| Appium server | **4.0.2** |
| Driver UiAutomator2 | **10.6.0** (từ 9.0.0 chỉ chạy với Appium 4) |
| Driver XCUITest (iOS) | 13.8.6 (từ 13.0.0 chỉ chạy với Appium 4) |
| Appium java-client | **11.1.0** |
| Selenium | 4.54.0 (java-client 11 yêu cầu ≥ 4.50.0) |
| Java | JDK 17+ |
| Node.js | `^22.22.2 \|\| ^24.15.0 \|\| >=26.0.0` |
| Maven | Dùng **Maven Wrapper** có sẵn trong repo (`mvnw` / `mvnw.cmd`), không cần cài Maven |
| TestNG / Log4j2 | 7.12.0 / 2.26.0 |
| Allure (thư viện `allure-testng`) | **2.35.6** |
| Allure Report | **2.46.2**, plugin `allure-maven` 2.18.0 tự tải, **không cần cài vào máy** |

---

## 2. Cài đặt môi trường

### 2.1. Cần cài sẵn trên máy
- **JDK 17 trở lên** (đã set `JAVA_HOME`). Kiểm tra: `java -version`
- **Node.js** đúng dải phiên bản ở trên. Kiểm tra: `node -v`
- **Android SDK** (platform-tools, emulator) và đã tạo emulator, ví dụ `Pixel_10_Pro_XL`.

> **Không cần cài Maven.** Lần chạy đầu tiên `mvnw` sẽ tự tải Maven 3.9.14 về thư mục `~/.m2/wrapper`.

### 2.2. Gỡ Appium 3 (nếu có) và cài Appium 4

```powershell
# Gỡ Appium cũ
npm uninstall -g appium

# Xoá driver/plugin của Appium cũ (APPIUM_HOME mặc định là ~/.appium)
Remove-Item -Recurse -Force "$env:USERPROFILE\.appium"

# Cài Appium 4
npm install -g appium@4
appium -v

# Cài driver (Appium 4 tự chọn bản driver tương thích)
appium driver install uiautomator2
appium driver install xcuitest
appium driver install wincore      # chỉ cần khi test app desktop Windows (không cần WinAppDriver)
appium driver list --installed
```

> Lưu ý: từ Appium 4, lệnh `npm install -g appium --drivers=...` **không còn** tự cài driver. Phải dùng `appium driver install`.

> Driver Flutter (`appium-flutter-driver`, `appium-flutter-integration-driver`) hiện chỉ khai báo hỗ trợ `appium ^3.0.0`
> nên **không cài được trên Appium 4** (npm báo `ERESOLVE`). Project này không dùng Flutter driver.

### 2.3. Khởi động emulator

```powershell
emulator -avd Pixel_10_Pro_XL
adb devices   # thấy emulator-5554  device
```

### 2.4. Cài app Anh Tester Book

Tải file [book-anhtester-1.0.0.apk](https://github.com/anhtester/mobile-app-book/releases/download/v1.0.0/book-anhtester-1.0.0.apk) rồi cài vào emulator/thiết bị:

```powershell
adb install -r book-anhtester-1.0.0.apk
```

> Nếu máy đã có app `com.anhtester.book` ký bằng key khác (báo `INSTALL_FAILED_UPDATE_INCOMPATIBLE`) thì gỡ trước:
> `adb uninstall com.anhtester.book` rồi cài lại.
>
> Không muốn cài tay: điền đường dẫn file APK vào `app` trong `device.json` (mục 5), Appium sẽ tự cài khi tạo session.

---

## 3. Chạy test

Test tự khởi động Appium server LOCAL (cấu hình `APPIUM_DRIVER_LOCAL_SERVICE = true` trong `config.properties`), không cần bật Appium bằng tay.
Trước khi start, process nào đang **LISTEN trên port đó** (mặc định `4723`) sẽ bị kill để giải phóng port, nên đừng để Appium khác chạy cùng port khi chạy test.

```powershell
# Chạy toàn bộ: Register -> Login -> Book
.\mvnw.cmd clean test

# Chạy từng module
.\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_RegisterTest.xml"
.\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_LoginTest.xml"
.\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_BookTest.xml"
```

macOS / Linux / Git Bash dùng `./mvnw` thay cho `.\mvnw.cmd`.

### Xem Allure report (không cần cài Allure)

Plugin `allure-maven` trong `pom.xml` tự tải Allure Report 2.46.2 từ Maven Central về thư mục `.allure/` của project ở lần chạy đầu (cần mạng lần đầu, đã gitignore).

```powershell
# Tạo report tạm và tự mở trình duyệt
.\mvnw.cmd allure:serve

# Hoặc xuất report HTML ra exports/reports/AllureReport
.\mvnw.cmd allure:report
```

> Report HTML phải mở qua web server (`allure:serve`), mở trực tiếp file `index.html` bằng trình duyệt sẽ không tải được dữ liệu.

Mỗi test case trong report có:

| Đính kèm | Khi nào |
|---|---|
| Các bước (`@Step`) và stack trace lỗi | Luôn có |
| `Log`: log của test case (từ `LogUtils`) | Mọi trạng thái |
| Ảnh chụp màn hình cuối (`_Passed_Screenshot` / `_Failed_Screenshot`) | Pass, fail, broken |
| Video quay màn hình (`_Video`) | Fail, broken (khi `RECORD_VIDEO = true`) |

Ngoài report, ảnh chụp màn hình và video của mọi test vẫn lưu tại `exports/screenshots` và `exports/videos`.

---

## 4. Cấu trúc project

```
appium-java-v4
├── mvnw, mvnw.cmd, .mvn/wrapper        # Maven Wrapper
├── pom.xml
└── src
    ├── main/java/com/anhtester
    │   ├── constants/ConfigData.java   # Đọc config.properties, device.json
    │   ├── drivers/DriverManager.java  # ThreadLocal AppiumDriver
    │   ├── helpers/                    # Capture (screenshot/video), Excel, Json, Properties, System
    │   ├── keywords/MobileUI.java      # Keyword dùng chung: click, setText, swipe, wait, verify...
    │   ├── reports/AllureManager.java
    │   └── utils/                      # DateUtils, LogUtils
    └── test
        ├── java/com/anhtester
        │   ├── common/BaseTest.java    # Start Appium server (@BeforeTest), tạo session (@BeforeMethod)
        │   ├── listeners/              # TestListener (log, quay video, ảnh), AllureListener (đính kèm ảnh/video/log vào report)
        │   ├── pages/                  # Page Object: Base, Dashboard, SignIn, Register, Book + AppBy (locator đa nền tảng)
        │   │   └── desktop/            # Riêng app desktop: DesktopAppPage (menu cửa sổ, About, tiêu đề), ZoomPage
        │   ├── testcases/              # RegisterTest, LoginTest, BookTest (chạy chung Android / iOS / Windows)
        │   │   └── desktop/            # Riêng app desktop: DesktopWindowTest, DesktopMenuTest, DesktopKeyboardTest, DesktopZoomTest
        │   └── utils/AccountManager.java  # Lưu/đọc tài khoản test vào account.properties
        └── resources
            ├── configs/config.properties
            ├── configs/device.json     # Capability theo từng device
            ├── configs/account.properties  # (tự sinh khi chạy RegisterTest, đã gitignore)
            ├── suites/*.xml
            └── test_data/data.json
```

---

## 5. Cấu hình device (`device.json`)

```json
"pixel10_book": {
   "platformName": "Android",
   "platformVersion": "17",
   "automationName": "UiAutomator2",
   "deviceName": "Pixel_10_Pro_XL",
   "udid": "emulator-5554",
   "appPackage": "com.anhtester.book",
   "appActivity": ".MainActivity",
   "noReset": true,
   "fullReset": false,
   "autoGrantPermissions": true,
   "forceAppLaunch": true,
   "hideKeyboard": true
}
```

| Capability | Ý nghĩa |
|---|---|
| `appPackage` / `appActivity` | Bắt buộc khi app **đã cài sẵn** trên máy và không truyền `app` |
| `app` | Đường dẫn file `.apk`. Có `app` thì **không cần** `appPackage`/`appActivity` (Appium tự đọc từ manifest). Thiếu cả `app` lẫn app trên máy sẽ báo lỗi *"Either provide 'app' option to install..."* |
| `noReset: true` | Giữ dữ liệu app giữa các session |
| `forceAppLaunch: true` | Luôn khởi động lại app khi tạo session dù `noReset = true` (mỗi test bắt đầu từ Dashboard) |
| `hideKeyboard: true` | Ẩn bàn phím ảo suốt session. Trên Gboard Android 17, gọi `hideKeyboard()` có thể mở nhầm màn hình Settings của bàn phím |
| `noReset` + `fullReset` | Appium 4 **báo lỗi** nếu cả hai cùng `true` |

Thiết bị thật: dùng mục `real_device_book`, điền `udid` = serial trong `adb devices`. Nếu app chưa cài thì điền `app` = đường dẫn file APK.

---

## 6. Test cases (22 case, đã chạy pass trên Appium 4.0.2 + Pixel_10_Pro_XL Android 17)

### Luồng tài khoản test
1. `RegisterTest.testRegisterSuccess` đăng ký **tài khoản mới** (email duy nhất theo thời gian), sau đó lưu vào
   `src/test/resources/configs/account.properties`.
2. Các test sau (`LoginTest`, `RegisterTest.testRegisterWithExistingEmail`) **đọc lại** tài khoản từ file này.
3. Nếu chạy riêng `LoginTest` khi chưa có file, test tự đăng ký tài khoản mới trước rồi mới đăng nhập.

### RegisterTest (7)
| # | Test | Kiểm tra |
|---|---|---|
| 1 | `testRegisterPageDisplayed` | Màn hình Sign up hiển thị Name, Phone, Email, Password, Password Confirmation, nút Register |
| 2 | `testRegisterWithEmptyForm` | Lỗi *Name/Email/Password/Password confirmation is required.* |
| 3 | `testRegisterWithInvalidEmail` | Lỗi *Invalid email address* |
| 4 | `testRegisterWithPasswordMismatch` | Lỗi *Password confirmation does not match.* |
| 5 | `testRegisterSuccess` | Đăng ký mới thành công, chuyển về Sign in, lưu tài khoản vào file |
| 6 | `testRegisterWithExistingEmail` | Đăng ký lại email đã có (đọc từ file), hiện lỗi *Email already exists.* |
| 7 | `testNavigateFromRegisterToSignIn` | Link Sign in chuyển sang màn hình Sign in |

### LoginTest (8)
| # | Test | Kiểm tra |
|---|---|---|
| 1 | `testSignInPageDisplayed` | Màn hình Sign in hiển thị đủ field |
| 2 | `testLoginWithEmptyForm` | Lỗi *Email is required.* / *Password is required.* |
| 3 | `testLoginWithInvalidEmailFormat` | Lỗi *Invalid email address* |
| 4 | `testLoginWithWrongPassword` | Email đúng (đọc từ file), sai mật khẩu, vẫn ở Sign in |
| 5 | `testLoginWithUnregisteredEmail` | Email chưa đăng ký, vẫn ở Sign in |
| 6 | `testLoginSuccess` | Đăng nhập bằng tài khoản trong file, Dashboard hiện *Welcome &lt;tên&gt;*, sau đó logout |
| 7 | `testLogout` | Đăng nhập rồi Logout, quay về Sign in |
| 8 | `testNavigateFromSignInToRegister` | Get started chuyển sang màn hình Register |

### BookTest (7)
| # | Test | Kiểm tra |
|---|---|---|
| 1 | `testBookPageDisplayed` | Tab Book hiển thị tiêu đề, ô tìm kiếm, Filter, Sort, tab All |
| 2 | `testBookListHasData` | Danh sách có sách (*Showing … of N books*, N > 0) |
| 3 | `testSearchBookFound` | Tìm từ khoá trong `data.json` ("API"), có sách chứa từ khoá |
| 4 | `testSearchBookNotFound` | Từ khoá không tồn tại, *of 0 books* + *No data* |
| 5 | `testFilterByCategoryCongNgheThongTin` | Lọc theo tab category, chỉ hiện sách đúng category |
| 6 | `testFilterByCategoryKhoaHoc` | Như trên với category Khoa học |
| 7 | `testNavigateBackToDashboard` | Từ tab Book quay về Dashboard |

---

## 7. Locator đa nền tảng (Android + iOS + Windows)

App là **Hybrid**: giao diện React chạy trong WebView, đóng gói Android/iOS bằng **Capacitor**. Không cần đổi context sang `WEBVIEW_*`,
vì cây native của UiAutomator2 đã lộ sẵn thuộc tính của thẻ HTML:

| Thẻ HTML | Android (UiAutomator2) | iOS (XCUITest, chưa kiểm chứng) |
|---|---|---|
| `id="sign-in-email"` | `resource-id="sign-in-email"` (**không có** tiền tố package) | tìm theo accessibility id |
| `aria-label="..."` | `content-desc` | `label` |
| Text hiển thị | `text` | `label` |
| `AppiumBy.id("sign-in-email")` | ❌ tự thêm `com.anhtester.book:id/` nên không khớp | — |
| Cách dùng trong project | `AppiumBy.androidPredicateString("resource-id == 'sign-in-email'")` | `AppiumBy.accessibilityId("sign-in-email")` |

> Trong code, `id` của thẻ HTML được gọi là **testId** (hàm `testId(...)`), đây là id dành riêng cho test của app.

Class `pages/AppBy.java` gói việc chọn locator theo platform **tại thời điểm tìm element**, nên Page Object chỉ khai báo một lần:

```java
private final By emailField = testId("sign-in-email");   // chạy cả Android và iOS
```

| Hàm trong `AppBy` | Android | iOS |
|---|---|---|
| `testId(id)` | predicate `resource-id == 'id'` | `accessibilityId(id)` |
| `testIdScrollIntoView(id)` | tìm theo predicate, chưa thấy thì gọi `mobile: scroll` (strategy `-android predicate string`) | tìm theo accessibility id, chưa hiển thị thì gọi `mobile: scroll` |
| `testIdMatches(regex)` | predicate `resource-id MATCHES 'regex'` | predicate `name MATCHES 'regex'` |
| `text(t)` / `textStartsWith(t)` / `textContains(t)` | predicate `text == / BEGINSWITH / CONTAINS` | predicate `label == / BEGINSWITH / CONTAINS` |
| `accessibilityLabel(l)` | predicate `content-desc == 'l'` | predicate `label == 'l'` |
| `firstTextField()` | class chain `**/android.widget.EditText[1]` | class chain `**/XCUIElementTypeTextField[1]` |

> **Không dùng `AppiumBy.androidUIAutomator` (UiSelector / UiScrollable).** Từ java-client 11 hàm này bị deprecated vì Google đang gỡ
> `UiSelector`/`UiScrollable` khỏi UiAutomator. Thay bằng `androidPredicateString` / `androidClassChain` (UiAutomator2 driver ≥ 10.2.0)
> và `mobile: scroll` để cuộn (driver ≥ 10.3.0). Đây đều là hàm chuẩn của java-client và lệnh chuẩn của driver.

Khác biệt khác giữa hai nền tảng đã xử lý trong code:
- **Bàn phím:** Android dùng capability `hideKeyboard: true`. iOS không có capability này, nên `BasePage.setText()` gọi `mobile: hideKeyboard` sau mỗi lần nhập.
- **Element ngoài màn hình:** UiAutomator2 chỉ thấy element đang hiện trên màn hình, còn XCUITest vẫn trả về element nằm ngoài màn hình nhưng không bấm được. Cả hai trường hợp `testIdScrollIntoView` đều gọi `mobile: scroll` cuộn tới trước.

### Chạy trên iOS Simulator (cần macOS + Xcode)

> Phần iOS **chưa được chạy kiểm chứng** vì máy viết code là Windows (XCUITest chỉ chạy trên macOS).

1. `appium driver install xcuitest`
2. Trong `device.json` → `iphone_simulator`: điền `app` (đường dẫn file `.app`) hoặc `bundleId` của app Book bản iOS, cùng `platformVersion` / `deviceName` của simulator.
3. Chạy:
   ```bash
   ./mvnw test -Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_BookApp_iOS.xml
   ```

### Chạy trên Windows desktop (Appium 4 + WinCore)

App desktop **Book AnhTester** là cùng giao diện React, đóng gói bằng Electron (source: repo `mobile-app-book`, mục 5 README).
Driver **WinCore** (`appium-wincore-driver`) là bản thay thế chính thức cho `appium-windows-driver`, đọc thẳng Microsoft UI Automation, **không cần WinAppDriver**.

1. `appium driver install wincore`
2. Cài app: tải [Book-AnhTester-1.0.0-win-x64.exe](https://github.com/anhtester/mobile-app-book/releases/download/v1.0.0/Book-AnhTester-1.0.0-win-x64.exe) rồi chạy (cài vào `%LOCALAPPDATA%\Programs\Book AnhTester\`).
   Chưa cài thì trỏ thẳng file `.exe` vừa build bằng `-DwindowsApp=...` (xem bên dưới).
3. Chạy:
   ```powershell
   .\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_BookApp_Windows.xml"
   # Dùng bản chưa cài (release\win-unpacked của repo mobile-app-book):
   .\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_BookApp_Windows.xml" "-DwindowsApp=D:\mobile-app-book\release\win-unpacked\Book AnhTester.exe"
   ```

> ⚠️ WinCore điều khiển **chuột và bàn phím thật** của máy. Trong lúc chạy đừng dùng máy, nếu không click / phím tắt có thể rơi vào app khác.

Cấu hình trong `device.json` → `windows` → `book_desktop`:

| Key | Giá trị | Ghi chú |
|---|---|---|
| `automationName` | `Wincore` | `WindowsOptions` mặc định là `Windows` (driver cũ), `BaseTest` đổi sang `Wincore` |
| `app` | `%LOCALAPPDATA%\\Programs\\Book AnhTester\\Book AnhTester.exe` | `BaseTest` thay `%BIẾN%` bằng giá trị thật của máy |
| `appArguments` | `--no-update-check` | Tắt kiểm tra cập nhật lúc mở app, để hộp thoại *Software update* không chen vào giữa test |
| `waitForAppLaunch` | `30` | Giây chờ cửa sổ app hiện ra (`ms:waitForAppLaunch`) |

**Locator:** Chromium đưa `id` của thẻ HTML ra thành **AutomationId** trong cây UI Automation, nên **cùng Page Object** với Android chạy được trên Windows:

| Hàm trong `AppBy` | Windows (WinCore) |
|---|---|
| `testId(id)` / `testIdScrollIntoView(id)` | `AppiumBy.accessibilityId(id)` (accessibility id của WinCore = AutomationId) |
| `text(t)` / `accessibilityLabel(l)` / `accessibilityId(v)` | `AppiumBy.name(...)` (chữ hiển thị và `aria-label` nằm ở Name) |
| `textContains(t)` / `textStartsWith(t)` | XPath 2.0 `//*[contains(@Name, 't')]` / `starts-with(...)` |
| `testIdMatches(regex)` | XPath 2.0 `//*[matches(@AutomationId, '^(regex)$')]` |
| `firstTextField()` | XPath `(//Edit)[1]` |

Khác biệt đã xử lý trong code (chỉ áp cho Windows):
- **Phần tử ngoài cửa sổ:** cây UI Automation trả cả phần tử nằm dưới mép cửa sổ nhưng `displayed = false` (UiAutomator2 thì chỉ thấy phần tử trên màn hình). Mọi locator Windows trong `AppBy` tự gọi `windows: scrollIntoView` cho phần tử đầu tiên khi nó chưa hiển thị.
- **Click bằng chuột thật** vào giữa phần tử: `BasePage.click()` gọi `windows: scrollIntoView` trước, để phần tử nằm dưới mép cửa sổ không bị bấm trượt sang app khác.
- **Nhập chữ không qua bộ gõ:** gõ phím thật thì đi qua Unikey / EVKey của máy, kiểu Telex biến `auto.test` thành `auto.tét`. `BasePage.setText()` trên Windows dùng `windows: setValue` (UIA ValuePattern), không gõ phím.
- **Phím tắt** (`Ctrl + =`, `Esc`...): `focusAppWindowOnWindows()` gọi `windows: setFocus` lên cửa sổ app trước khi gửi phím.
- Mở phiên xong `BaseTest` phóng to cửa sổ app (`windows: maximize`).
- `data-testid` **không** có trong cây UI Automation, chỉ `id` mới có.
- Lệnh `windows: ...` cần id phần tử: java-client 11 trả `AppiumWebElement` (không phải `RemoteWebElement`), lấy id bằng `AppBy.elementId(...)`.
- Chưa quay video trên Windows (`CaptureHelpers` chỉ quay Android / iOS).
- Báo `Unable to establish loopback connection` ngay khi tạo driver: JDK không tạo được socket nội bộ trong thư mục TEMP của máy.
  Tạo thư mục ngắn rồi chạy lại trong cùng cửa sổ PowerShell: `New-Item -ItemType Directory -Force C:\gtmp; $env:JAVA_TOOL_OPTIONS='-Djdk.net.unixdomain.tmpdir=C:\gtmp'`.

**Chạy với backend local** (không tạo tài khoản rác trên production): bật MySQL + backend của repo `book.anhtester.com` (`cd backend && bun run dev`, DB đã seed), rồi:
```powershell
.\mvnw.cmd test "-Dsurefire.suiteXmlFiles=src/test/resources/suites/Suite_BookApp_Windows_Local.xml"
```
Suite này dùng device `book_desktop_local`: app mở kèm `--api-url=http://localhost:4566`.

**Dùng Appium server đã bật sẵn** (để xem log trong một terminal riêng): mọi key trong `config.properties` ghi đè được bằng `-D`, VD `"-DAPPIUM_DRIVER_LOCAL_SERVICE=false"`.

Đã chạy kiểm chứng (2026-12-12, Appium 4.1.0 + WinCore 6.2.0, Windows 11, backend local): `Suite_BookApp_Windows_Local.xml` — `RegisterTest` 7, `LoginTest` 8, `BookTest` 7 và 12 test desktop — **34/34 PASS**, mỗi test PASS hai lần liên tiếp.

**Hai loại test trên Windows:**
- **Test chức năng dùng chung** (`testcases/RegisterTest`, `LoginTest`, `BookTest`): cùng file với Android / iOS, chỉ khác suite (`platformName = Windows`). `AppBy` tự đổi locator theo nền tảng.
- **Test riêng của desktop** (`testcases/desktop/`), những thứ chỉ app desktop mới có:

| Class | Test | Kiểm tra |
|---|---|---|
| `DesktopWindowTest` | 1 | Tiêu đề cửa sổ cố định `Book AnhTester` khi chuyển trang |
| `DesktopMenuTest` | 4 | Thanh menu File / Edit / View / Help; View → Zoom in / Zoom out; Help → About mở hộp thoại native có `Version: x.y.z`, bấm OK đóng; menu đổi sang Tệp / Sửa / Xem / Trợ giúp theo ngôn ngữ app |
| `DesktopKeyboardTest` | 3 | Enter ở ô Password gửi form (form trống báo lỗi, đúng tài khoản thì đăng nhập); Tab từ Email sang Password (thuộc tính `HasKeyboardFocus`) |
| `DesktopZoomTest` | 4 | Tỉ lệ giao diện 80% → 200% kiểu Telegram: nút, phím tắt, giá trị biên |

Locator phần native (menu, hộp thoại) dùng UI Automation trực tiếp: `//MenuBar/*[@Name='View']`, mục menu có kèm phím tắt trong Name (`Zoom in Ctrl+=`) nên tìm bằng `starts-with`, nút `OK` của hộp thoại là nút Win32 (`CCPushButton`).

| Suite | Chạy gì |
|---|---|
| `Suite_BookApp_Windows.xml` | Tất cả (chung + desktop), app gọi production |
| `Suite_BookApp_Windows_Local.xml` | Tất cả, app gọi backend local |
| `Suite_Desktop_Windows_Local.xml` | Chỉ 12 test trong `testcases/desktop/`, backend local |
| `Suite_LoginTest_Windows_Local.xml` | Chỉ `LoginTest`, backend local |

### Ghi chú khác
- Dữ liệu sách tải bất đồng bộ từ API: dùng explicit wait chờ text (`waitForTextContains`).
- Phát hiện khi viết test: số trên tab category đôi khi **lớn hơn** tổng trong danh sách
  (ví dụ tab *Công nghệ thông tin 7* nhưng danh sách *of 6 books*), nên test kiểm tra `tổng ≤ số trên tab` thay vì bằng tuyệt đối.

---

## 8. So sánh Appium 2 – Appium 3 – Appium 4

| | **Appium 2** (7/2023) | **Appium 3** (8/2025) | **Appium 4** (15/11/2026, mới nhất 4.0.2) |
|---|---|---|---|
| Quy mô thay đổi | Đổi cả kiến trúc so với Appium 1: driver và plugin cài riêng | Nhỏ hơn, chủ yếu xoá API cũ | Nhỏ, tiếp tục dọn dẹp |
| Node.js | ≥ 14.17 | `^20.19 \|\| ^22.12 \|\| >=24` | `^22.22.2 \|\| ^24.15 \|\| >=26` (bỏ Node 20) |
| Giao thức | Nhận cả JSONWP lẫn W3C | Xoá 98 endpoint cũ (`/touch/perform`, `/appium/app/launch`, `toggle_wifi`…), chỉ nhận tham số W3C | Xoá thêm 12 endpoint (`GET /session/:id`, `/location`, `/network_connection`, `ime/*`) |
| Cờ server | — | `--allow-insecure` bắt buộc có tiền tố (`uiautomator2:adb_shell`, `*:session_discovery`) | Xoá `--allow-cors`, `--strict-caps`, `--callback-*`, `--nodeconfig` (Grid 3)…; cờ không hợp lệ giờ báo lỗi; log mặc định `info` |
| Capability | — | — | `noReset` + `fullReset` cùng `true` báo lỗi; xoá `appium:eventTimings`; tên capability chuẩn phân biệt hoa thường |
| Driver | uiautomator2/xcuitest bản cũ | Các bản trước uiautomator2 9 / xcuitest 13 | **uiautomator2 ≥ 9.0.0**, **xcuitest ≥ 13.0.0**; driver Windows cũ bỏ, thay bằng `wincore` |
| java-client đi kèm | 8.x, 9.x | 10.x | **11.1.0** |
| Khác | — | Inspector dạng plugin, header che dữ liệu nhạy cảm trong log | `npm i -g appium --drivers=...` không còn tự cài driver; cờ mới `--app-url-rules` |

### Các thay đổi trong code so với repo Appium 2 cũ

| Thay đổi | Lý do |
|---|---|
| `java-client` 10.1.1 → **11.1.0**, Selenium 4.47 → **4.54** | java-client 11 hỗ trợ Appium 3/4, yêu cầu Selenium ≥ 4.50 |
| `org.openqa.selenium.support.PageFactory` → `io.appium.java_client.support.PageFactory` | java-client 11 tự duy trì PageFactory, `AppiumFieldDecorator` không còn tương thích PageFactory của Selenium |
| `AppiumDriver` không còn là `RemoteWebDriver` | Thư viện cần `RemoteWebDriver` (vd `appium_flutterfinder_java`) phải dùng `io.appium:java-client-selenium-bridge` |
| Bỏ phần Flutter (`appium_flutterfinder_java`, BaseTestFlutterPlatform) | Driver Flutter chưa hỗ trợ Appium 4 |
| Appium server start 1 lần mỗi `<test>` thay vì mỗi test method | Chạy nhanh hơn |
| `TouchAction` | Không dùng (đã bị xoá ở java-client 11). Gesture dùng W3C Actions (`PointerInput`, `Sequence`) trong `MobileUI` |
| `AppiumBy.androidUIAutomator` (UiSelector/UiScrollable) → `androidPredicateString` / `androidClassChain` + `mobile: scroll` | `androidUIAutomator` deprecated ở java-client 11 |
| Allure Report chạy qua plugin `allure-maven` (`mvnw allure:serve`) | Không cần cài Allure vào máy |

### Những thứ vẫn chạy bình thường trên Appium 4
- W3C Actions (swipe/tap/zoom trong `MobileUI`), `mobile: scrollGesture`
- `startRecordingScreen` / `stopRecordingScreen` (driver Android và XCUITest vẫn tự đăng ký route này)
- `AppiumServiceBuilder` với `GeneralServerFlag.LOG_LEVEL`

### Nguồn tham khảo
- [Migrating Appium 3 → 4](https://appium.io/docs/en/latest/guides/migrating-3-to-4/)
- [Appium 4.0.0 release notes](https://github.com/appium/appium/releases/tag/appium%404.0.0)
- [Migrating Appium 2 → 3](https://appium.io/docs/en/3.0/guides/migrating-2-to-3/)
- [java-client v10 → v11 migration guide](https://github.com/appium/java-client/blob/master/docs/v10-to-v11-migration-guide.md)
- [appium-uiautomator2-driver](https://github.com/appium/appium-uiautomator2-driver) · [appium-xcuitest-driver](https://github.com/appium/appium-xcuitest-driver)

---

© Anh Tester – https://anhtester.com
