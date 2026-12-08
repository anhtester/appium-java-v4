package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import com.anhtester.utils.LogUtils;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Map;

/**
 * Locator đa nền tảng (Android + iOS) cho app React Native Anh Tester Book.
 * <p>
 * Locator được chọn theo platform TẠI THỜI ĐIỂM TÌM ELEMENT (đọc platformName của session hiện tại),
 * nên Page Object dùng chung một khai báo cho cả Android và iOS.
 *
 * <pre>
 * testID="sign-in-email" trong React Native:
 *   Android -> resource-id="sign-in-email" (KHÔNG có tiền tố package)
 *              AppiumBy.id(...) tự thêm "com.anhtester.book:id/" nên không khớp
 *              => dùng AppiumBy.androidPredicateString("resource-id == 'sign-in-email'")
 *   iOS     -> accessibilityIdentifier, XCUITest hiển thị ở thuộc tính "name"
 *              => dùng AppiumBy.accessibilityId("sign-in-email")
 * </pre>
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
              new ScrollIntoViewBy(AppiumBy.accessibilityId(id), Map.of("name", id)));
   }

   /**
    * Element có testID khớp regex.
    */
   public static By testIdMatches(String regex) {
      return new PlatformBy("testId matches: " + regex,
              androidPredicate("resource-id MATCHES " + quote(regex)),
              predicate("name MATCHES " + quote(regex)));
   }

   /**
    * Element có testID khớp regex và nhãn (accessibilityLabel) chứa chuỗi.
    */
   public static By testIdMatchesAndLabelContains(String regex, String label) {
      return new PlatformBy("testId matches: " + regex + " & label contains: " + label,
              androidPredicate("resource-id MATCHES " + quote(regex) + " AND content-desc CONTAINS " + quote(label)),
              predicate("name MATCHES " + quote(regex) + " AND label CONTAINS " + quote(label)));
   }

   /**
    * Text hiển thị trùng khớp hoàn toàn.
    */
   public static By text(String text) {
      return new PlatformBy("text: " + text,
              androidPredicate("text == " + quote(text)),
              predicate("label == " + quote(text)));
   }

   public static By textContains(String text) {
      return new PlatformBy("text contains: " + text,
              androidPredicate("text CONTAINS " + quote(text)),
              predicate("label CONTAINS " + quote(text)));
   }

   public static By textStartsWith(String text) {
      return new PlatformBy("text starts with: " + text,
              androidPredicate("text BEGINSWITH " + quote(text)),
              predicate("label BEGINSWITH " + quote(text)));
   }

   /**
    * Nhãn trợ năng (accessibilityLabel): content-desc trên Android, label trên iOS.
    */
   public static By accessibilityLabel(String label) {
      return new PlatformBy("accessibility label: " + label,
              androidPredicate("content-desc == " + quote(label)),
              predicate("label == " + quote(label)));
   }

   /**
    * Ô nhập liệu đầu tiên trên màn hình (dùng khi field không có testID).
    */
   public static By firstTextField() {
      return new PlatformBy("first text field",
              AppiumBy.androidClassChain("**/android.widget.EditText[1]"),
              AppiumBy.iOSClassChain("**/XCUIElementTypeTextField[1]"));
   }

   // ===================== Platform =====================

   public static boolean isIOS() {
      Object platform = DriverManager.getDriver().getCapabilities().getPlatformName();
      return platform != null && platform.toString().equalsIgnoreCase("IOS");
   }

   // ===================== Helpers =====================

   private static By androidPredicate(String predicate) {
      return AppiumBy.androidPredicateString(predicate);
   }

   private static By predicate(String predicate) {
      return AppiumBy.iOSNsPredicateString(predicate);
   }

   /**
    * Chuỗi trong predicate (NSPredicate trên iOS, predicate string của UiAutomator2 trên Android), đặt trong nháy đơn.
    */
   private static String quote(String value) {
      return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
   }

   /**
    * By chọn locator Android hoặc iOS theo platform của session hiện tại.
    */
   private static final class PlatformBy extends By {
      private final String description;
      private final By android;
      private final By ios;

      private PlatformBy(String description, By android, By ios) {
         this.description = description;
         this.android = android;
         this.ios = ios;
      }

      @Override
      public List<WebElement> findElements(SearchContext context) {
         return (isIOS() ? ios : android).findElements(context);
      }

      @Override
      public WebElement findElement(SearchContext context) {
         return (isIOS() ? ios : android).findElement(context);
      }

      @Override
      public String toString() {
         return "AppBy." + description;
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
            ((JavascriptExecutor) DriverManager.getDriver()).executeScript("mobile: scroll", scrollArgs);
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
