package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import com.anhtester.utils.LogUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

import java.util.List;
import java.util.Map;

/**
 * Locator đa nền tảng (Android + iOS + Windows desktop) cho app Anh Tester Book
 * (Hybrid: React trong WebView, đóng gói bằng Capacitor cho mobile và Electron cho desktop).
 * <p>
 * Locator được chọn theo platform TẠI THỜI ĐIỂM TÌM ELEMENT (đọc platformName của session hiện tại),
 * nên Page Object dùng chung một khai báo cho cả Android và iOS.
 *
 * <pre>
 * Thẻ HTML id="sign-in-email" (gọi là testId):
 *   Android -> resource-id="sign-in-email" (KHÔNG có tiền tố package)
 *              AppiumBy.id(...) tự thêm "com.anhtester.book:id/" nên không khớp
 *              => dùng AppiumBy.androidPredicateString("resource-id == 'sign-in-email'")
 *   iOS     -> (chưa kiểm chứng) tìm theo accessibility id
 *              => dùng AppiumBy.accessibilityId("sign-in-email")
 *   Windows -> Chromium đưa id HTML ra AutomationId của UI Automation (Appium 4 + driver WinCore)
 *              => dùng AppiumBy.accessibilityId("sign-in-email") (WinCore: accessibility id = AutomationId)
 * </pre>
 * Windows: chữ hiển thị / nhãn trợ năng là thuộc tính Name ⇒ text(...) dùng AppiumBy.name,
 * contains / starts-with / regex dùng XPath 2.0 trên cây UI Automation (WinCore hỗ trợ matches()).
 * Không dùng UiSelector/UiScrollable (-android uiautomator): đã deprecated từ java-client 11
 * vì Google đang gỡ chúng khỏi UiAutomator. Thay bằng:
 * - androidPredicateString / androidClassChain (UiAutomator2 driver >= 10.2.0)
 * - "mobile: scroll" để cuộn tới element (UiAutomator2 driver >= 10.3.0)
 */
public final class AppBy {

   private AppBy() {
   }

   // ===================== Factory =====================

   /**
    * Element theo testID (resource-id trên Android, accessibility id trên iOS).
    */
   public static By testId(String id) {
      return new PlatformBy("testId: " + id,
              androidPredicate("resource-id == " + quote(id)),
              AppiumBy.accessibilityId(id),
              AppiumBy.accessibilityId(id));
   }

   /**
    * Element theo testID, tự cuộn tới nếu đang nằm ngoài màn hình.
    */
   public static By testIdScrollIntoView(String id) {
      String androidSelector = "resource-id == " + quote(id);
      return new PlatformBy("testId (scroll): " + id,
              new ScrollIntoViewBy(androidPredicate(androidSelector),
                      Map.of("strategy", "-android predicate string", "selector", androidSelector)),
              new ScrollIntoViewBy(AppiumBy.accessibilityId(id), Map.of("name", id)),
              // Windows: PlatformBy tự cuộn vào vùng nhìn thấy (WindowsScrollIntoViewBy)
              AppiumBy.accessibilityId(id));
   }

   /**
    * Element có testID khớp regex.
    */
   public static By testIdMatches(String regex) {
      return new PlatformBy("testId matches: " + regex,
              androidPredicate("resource-id MATCHES " + quote(regex)),
              predicate("name MATCHES " + quote(regex)),
              windowsXpath("//*[matches(@AutomationId, " + xpathLiteral("^(" + regex + ")$") + ")]"));
   }

   /**
    * Element có testID khớp regex và nhãn (accessibilityLabel) chứa chuỗi.
    */
   public static By testIdMatchesAndLabelContains(String regex, String label) {
      return new PlatformBy("testId matches: " + regex + " & label contains: " + label,
              androidPredicate("resource-id MATCHES " + quote(regex) + " AND content-desc CONTAINS " + quote(label)),
              predicate("name MATCHES " + quote(regex) + " AND label CONTAINS " + quote(label)),
              windowsXpath("//*[matches(@AutomationId, " + xpathLiteral("^(" + regex + ")$") + ")"
                      + " and contains(@Name, " + xpathLiteral(label) + ")]"));
   }

   /**
    * Text hiển thị trùng khớp hoàn toàn.
    */
   public static By text(String text) {
      return new PlatformBy("text: " + text,
              androidPredicate("text == " + quote(text)),
              predicate("label == " + quote(text)),
              AppiumBy.name(text));
   }

   public static By textContains(String text) {
      return new PlatformBy("text contains: " + text,
              androidPredicate("text CONTAINS " + quote(text)),
              predicate("label CONTAINS " + quote(text)),
              windowsXpath("//*[contains(@Name, " + xpathLiteral(text) + ")]"));
   }

   public static By textStartsWith(String text) {
      return new PlatformBy("text starts with: " + text,
              androidPredicate("text BEGINSWITH " + quote(text)),
              predicate("label BEGINSWITH " + quote(text)),
              windowsXpath("//*[starts-with(@Name, " + xpathLiteral(text) + ")]"));
   }

   /**
    * Nhãn trợ năng (accessibilityLabel): content-desc trên Android, label trên iOS, Name trên Windows.
    */
   public static By accessibilityLabel(String label) {
      return new PlatformBy("accessibility label: " + label,
              androidPredicate("content-desc == " + quote(label)),
              predicate("label == " + quote(label)),
              AppiumBy.name(label));
   }

   /**
    * accessibility id của Appium: Android khớp content-desc, iOS khớp name.
    * Trên Windows, accessibility id của WinCore là AutomationId (= id HTML, dành cho testId),
    * còn chữ trợ năng nằm ở Name ⇒ dùng AppiumBy.name.
    */
   public static By accessibilityId(String value) {
      return new PlatformBy("accessibility id: " + value,
              AppiumBy.accessibilityId(value),
              AppiumBy.accessibilityId(value),
              AppiumBy.name(value));
   }

   /**
    * Ô nhập liệu đầu tiên trên màn hình (dùng khi field không có testID).
    */
   public static By firstTextField() {
      return new PlatformBy("first text field",
              AppiumBy.androidClassChain("**/android.widget.EditText[1]"),
              AppiumBy.iOSClassChain("**/XCUIElementTypeTextField[1]"),
              windowsXpath("(//Edit)[1]"));
   }

   // ===================== Platform =====================

   public static boolean isIOS() {
      return isPlatform("IOS");
   }

   public static boolean isWindows() {
      return isPlatform("WINDOWS");
   }

   /**
    * Id của phần tử (W3C element id) để truyền cho lệnh `windows: ...` của WinCore.
    * java-client 11 trả về AppiumWebElement (không phải RemoteWebElement) nên phải xét cả hai.
    */
   public static String elementId(Object element) {
      if (element instanceof AppiumWebElement appiumElement) {
         return appiumElement.getId();
      }
      if (element instanceof RemoteWebElement remoteElement) {
         return remoteElement.getId();
      }
      throw new IllegalArgumentException("Không lấy được id của phần tử: " + element);
   }

   private static boolean isPlatform(String name) {
      Object platform = DriverManager.getDriver().getCapabilities().getPlatformName();
      return platform != null && platform.toString().equalsIgnoreCase(name);
   }

   // ===================== Helpers =====================

   private static By androidPredicate(String predicate) {
      return AppiumBy.androidPredicateString(predicate);
   }

   private static By predicate(String predicate) {
      return AppiumBy.iOSNsPredicateString(predicate);
   }

   private static By windowsXpath(String xpath) {
      return AppiumBy.xpath(xpath);
   }

   /**
    * Chuỗi trong XPath 2.0 (WinCore): đặt trong nháy đơn, nháy đơn bên trong viết đôi.
    */
   private static String xpathLiteral(String value) {
      return "'" + value.replace("'", "''") + "'";
   }

   /**
    * Chuỗi trong predicate (NSPredicate trên iOS, predicate string của UiAutomator2 trên Android), đặt trong nháy đơn.
    */
   private static String quote(String value) {
      return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
   }

   /**
    * By chọn locator Android, iOS hoặc Windows theo platform của session hiện tại.
    */
   private static final class PlatformBy extends By {
      private final String description;
      private final By android;
      private final By ios;
      private final By windows;

      private PlatformBy(String description, By android, By ios, By windows) {
         this.description = description;
         this.android = android;
         this.ios = ios;
         // Windows: cây UI Automation trả cả phần tử nằm ngoài cửa sổ (displayed = false), còn UiAutomator2
         // chỉ thấy phần tử trên màn hình ⇒ mọi locator Windows tự cuộn phần tử đầu tiên vào vùng nhìn thấy
         this.windows = windows instanceof WindowsScrollIntoViewBy ? windows : new WindowsScrollIntoViewBy(windows);
      }

      private By current() {
         if (isWindows()) {
            return windows;
         }
         return isIOS() ? ios : android;
      }

      @Override
      public List<WebElement> findElements(SearchContext context) {
         return current().findElements(context);
      }

      @Override
      public WebElement findElement(SearchContext context) {
         return current().findElement(context);
      }

      @Override
      public String toString() {
         return "AppBy." + description;
      }
   }

   /**
    * Windows (WinCore): element đã có trong cây nhưng nằm ngoài vùng nhìn thấy của cửa sổ
    * thì gọi "windows: scrollIntoView" rồi tìm lại.
    */
   private static final class WindowsScrollIntoViewBy extends By {
      private final By target;

      private WindowsScrollIntoViewBy(By target) {
         this.target = target;
      }

      @Override
      public List<WebElement> findElements(SearchContext context) {
         List<WebElement> elements = target.findElements(context);
         if (elements.isEmpty() || elements.get(0).isDisplayed()) {
            return elements;
         }
         try {
            DriverManager.getDriver().executeScript("windows: scrollIntoView",
                    Map.of("elementId", elementId(elements.get(0))));
         } catch (Exception e) {
            LogUtils.info("[AppBy] windows: scrollIntoView " + target + " không thành công: " + e.getMessage());
         }
         return target.findElements(context);
      }

      @Override
      public String toString() {
         return "ScrollIntoView(" + target + ")";
      }
   }

   /**
    * Tìm element, nếu chưa có / chưa hiển thị thì gọi "mobile: scroll" rồi tìm lại.
    * - Android: UiAutomator chỉ thấy element trên màn hình -> "mobile: scroll" với strategy + selector
    *   (thay cho UiScrollable.scrollIntoView đã deprecated).
    * - iOS: XCUITest vẫn trả về element ngoài màn hình nhưng không bấm được -> "mobile: scroll" theo name.
    */
   private static final class ScrollIntoViewBy extends By {
      private final By target;
      private final Map<String, Object> scrollArgs;

      private ScrollIntoViewBy(By target, Map<String, Object> scrollArgs) {
         this.target = target;
         this.scrollArgs = scrollArgs;
      }

      @Override
      public List<WebElement> findElements(SearchContext context) {
         List<WebElement> elements = target.findElements(context);
         if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
            return elements;
         }
         try {
            DriverManager.getDriver().executeScript("mobile: scroll", scrollArgs);
         } catch (Exception e) {
            LogUtils.info("[AppBy] mobile: scroll " + scrollArgs + " không thành công: " + e.getMessage());
         }
         return target.findElements(context);
      }

      @Override
      public String toString() {
         return "ScrollIntoView(" + target + ")";
      }
   }
}
