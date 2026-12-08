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
 *              => dùng UiSelector().resourceId("sign-in-email")
 *   iOS     -> accessibilityIdentifier, XCUITest hiển thị ở thuộc tính "name"
 *              => dùng AppiumBy.accessibilityId("sign-in-email")
 * </pre>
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
              uiSelector("resourceId(" + quote(id) + ")"),
              AppiumBy.accessibilityId(id));
   }

   /**
    * Element theo testID, tự cuộn tới nếu đang nằm ngoài màn hình.
    */
   public static By testIdScrollIntoView(String id) {
      return new PlatformBy("testId (scroll): " + id,
              AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))"
                      + ".scrollIntoView(new UiSelector().resourceId(" + quote(id) + "))"),
              new IosScrollIntoViewBy(id));
   }

   /**
    * Element có testID khớp regex.
    */
   public static By testIdMatches(String regex) {
      return new PlatformBy("testId matches: " + regex,
              uiSelector("resourceIdMatches(" + quote(regex) + ")"),
              predicate("name MATCHES " + predicateValue(regex)));
   }

   /**
    * Element có testID khớp regex và nhãn (accessibilityLabel) chứa chuỗi.
    */
   public static By testIdMatchesAndLabelContains(String regex, String label) {
      return new PlatformBy("testId matches: " + regex + " & label contains: " + label,
              uiSelector("resourceIdMatches(" + quote(regex) + ").descriptionContains(" + quote(label) + ")"),
              predicate("name MATCHES " + predicateValue(regex) + " AND label CONTAINS " + predicateValue(label)));
   }

   /**
    * Text hiển thị trùng khớp hoàn toàn.
    */
   public static By text(String text) {
      return new PlatformBy("text: " + text,
              uiSelector("text(" + quote(text) + ")"),
              predicate("label == " + predicateValue(text)));
   }

   public static By textContains(String text) {
      return new PlatformBy("text contains: " + text,
              uiSelector("textContains(" + quote(text) + ")"),
              predicate("label CONTAINS " + predicateValue(text)));
   }

   public static By textStartsWith(String text) {
      return new PlatformBy("text starts with: " + text,
              uiSelector("textStartsWith(" + quote(text) + ")"),
              predicate("label BEGINSWITH " + predicateValue(text)));
   }

   /**
    * Nhãn trợ năng (accessibilityLabel): content-desc trên Android, label trên iOS.
    */
   public static By accessibilityLabel(String label) {
      return new PlatformBy("accessibility label: " + label,
              uiSelector("description(" + quote(label) + ")"),
              predicate("label == " + predicateValue(label)));
   }

   /**
    * Ô nhập liệu đầu tiên trên màn hình (dùng khi field không có testID).
    */
   public static By firstTextField() {
      return new PlatformBy("first text field",
              uiSelector("className(\"android.widget.EditText\").instance(0)"),
              AppiumBy.iOSClassChain("**/XCUIElementTypeTextField[1]"));
   }

   // ===================== Platform =====================

   public static boolean isIOS() {
      Object platform = DriverManager.getDriver().getCapabilities().getPlatformName();
      return platform != null && platform.toString().equalsIgnoreCase("IOS");
   }

   // ===================== Helpers =====================

   private static By uiSelector(String selectorChain) {
      return AppiumBy.androidUIAutomator("new UiSelector()." + selectorChain);
   }

   private static By predicate(String predicate) {
      return AppiumBy.iOSNsPredicateString(predicate);
   }

   /**
    * Chuỗi trong UiSelector (Java string literal).
    */
   private static String quote(String value) {
      return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
   }

   /**
    * Chuỗi trong NSPredicate (đặt trong nháy đơn).
    */
   private static String predicateValue(String value) {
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
    * iOS: XCUITest vẫn trả về element nằm ngoài màn hình nhưng không bấm được.
    * Nếu element chưa hiển thị thì gọi "mobile: scroll" tới accessibility id đó rồi tìm lại.
    */
   private static final class IosScrollIntoViewBy extends By {
      private final String id;

      private IosScrollIntoViewBy(String id) {
         this.id = id;
      }

      @Override
      public List<WebElement> findElements(SearchContext context) {
         By byId = AppiumBy.accessibilityId(id);
         List<WebElement> elements = byId.findElements(context);
         if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
            return elements;
         }
         try {
            ((JavascriptExecutor) DriverManager.getDriver()).executeScript("mobile: scroll", Map.of("name", id));
         } catch (Exception e) {
            LogUtils.info("[AppBy] mobile: scroll tới '" + id + "' không thành công: " + e.getMessage());
         }
         return byId.findElements(context);
      }

      @Override
      public String toString() {
         return "IosScrollIntoView(" + id + ")";
      }
   }
}
