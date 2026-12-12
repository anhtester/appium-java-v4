package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import com.anhtester.keywords.MobileUI;
import com.anhtester.utils.LogUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Lớp cha cho tất cả Page Object của app Anh Tester Book.
 * <p>
 * Locator dùng {@link AppBy} để chạy được cả Android và iOS:
 * - testId("sign-in-email"): Android tìm theo resource-id chính xác, iOS tìm theo accessibility id
 * - text(...), textStartsWith(...): Android dùng predicate string (UiAutomator2), iOS dùng NSPredicate trên label
 */
public class BasePage {

   protected static final int DEFAULT_TIMEOUT = 15;

   // ===== Header & Bottom navigation (dùng chung cho các màn hình sau khi vào app) =====
   protected final By accountMenuButton = testId("account-menu-button");
   protected final By logoutButton = testId("account-logout");
   protected final By bottomNavDashboard = testId("bottom-nav-dashboard");
   protected final By bottomNavBook = testId("bottom-nav-book-management");

   // ===== Locator helpers (đa nền tảng, xem AppBy) =====

   protected static By testId(String id) {
      return AppBy.testId(id);
   }

   protected static By testIdScrollIntoView(String id) {
      return AppBy.testIdScrollIntoView(id);
   }

   protected static By text(String text) {
      return AppBy.text(text);
   }

   protected static By textContains(String text) {
      return AppBy.textContains(text);
   }

   protected static By textStartsWith(String text) {
      return AppBy.textStartsWith(text);
   }

   // ===== Common actions / verifications =====

   protected boolean isDisplayed(By locator, int timeoutSeconds) {
      boolean displayed;
      try {
         new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds))
                 .until(ExpectedConditions.visibilityOfElementLocated(locator));
         displayed = true;
      } catch (TimeoutException e) {
         displayed = false;
      }
      LogUtils.info("Kiểm tra hiển thị " + locator + " (chờ tối đa " + timeoutSeconds + "s): " + displayed);
      return displayed;
   }

   protected void verifyDisplayed(By locator, String message) {
      Assert.assertTrue(isDisplayed(locator, DEFAULT_TIMEOUT), message);
   }

   protected String getText(By locator) {
      WebElement element = MobileUI.waitForElementVisible(locator, DEFAULT_TIMEOUT);
      String text = element.getText();
      LogUtils.info("Text của " + locator + ": '" + text + "'");
      return text;
   }

   protected void click(By locator) {
      scrollIntoViewOnWindows(locator);
      MobileUI.clickElement(locator, DEFAULT_TIMEOUT);
   }

   /**
    * Windows (WinCore) click bằng chuột thật vào giữa phần tử. Phần tử nằm dưới mép cửa sổ hoặc bị
    * thanh tab đáy che thì chuột bấm trúng cửa sổ / taskbar khác ⇒ cuộn vào vùng nhìn thấy trước
    * (UIA ScrollItem pattern). Android / iOS không cần bước này.
    */
   protected void scrollIntoViewOnWindows(By locator) {
      if (!AppBy.isWindows()) {
         return;
      }
      try {
         WebElement element = MobileUI.waitForElementPresent(locator, DEFAULT_TIMEOUT);
         DriverManager.getDriver().executeScript("windows: scrollIntoView",
                 Map.of("elementId", AppBy.elementId(element)));
      } catch (Exception e) {
         LogUtils.info("Không cuộn được " + locator + " vào vùng nhìn thấy: " + e.getMessage());
      }
   }

   /**
    * Windows: đưa cửa sổ app lên trước để phím tắt (Ctrl + ..., Esc) đi vào app,
    * không rơi vào cửa sổ khác đang được focus.
    */
   protected void focusAppWindowOnWindows() {
      if (!AppBy.isWindows()) {
         return;
      }
      Object window = DriverManager.getDriver().executeScript("windows: getWindowElement");
      DriverManager.getDriver().executeScript("windows: setFocus", Map.of("elementId", AppBy.elementId(window)));
   }

   protected void setText(By locator, String value) {
      if (AppBy.isWindows()) {
         setValueOnWindows(locator, value);
         return;
      }
      MobileUI.setText(locator, value, DEFAULT_TIMEOUT);
      hideKeyboardOnIOS();
   }

   /**
    * Windows: gán giá trị qua UI Automation (ValuePattern, lệnh "windows: setValue") thay vì gõ phím.
    * Gõ phím thật thì đi qua bộ gõ của máy: bật Unikey / EVKey kiểu Telex là "auto.test" thành "auto.tét".
    */
   protected void setValueOnWindows(By locator, String value) {
      scrollIntoViewOnWindows(locator);
      WebElement element = MobileUI.waitForElementVisible(locator, DEFAULT_TIMEOUT);
      DriverManager.getDriver().executeScript("windows: setValue",
              Map.of("elementId", AppBy.elementId(element), "value", value));
      LogUtils.info("[Windows] setValue " + locator + " = '" + value + "'");
   }

   /**
    * Android: capability "hideKeyboard: true" đã ẩn bàn phím suốt session.
    * iOS: không có capability tương đương, bàn phím có thể che nút bên dưới nên đóng sau mỗi lần nhập.
    */
   protected void hideKeyboardOnIOS() {
      if (!AppBy.isIOS()) {
         return;
      }
      try {
         DriverManager.getDriver().executeScript("mobile: hideKeyboard",
                 Map.of("keys", List.of("Done", "done", "Return", "return")));
      } catch (Exception e) {
         LogUtils.info("Không đóng được bàn phím iOS (có thể đã đóng): " + e.getMessage());
      }
   }

   /**
    * Chờ đến khi text của element chứa chuỗi mong muốn (dữ liệu từ API tải bất đồng bộ).
    */
   protected String waitForTextContains(By locator, String expected) {
      try {
         new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(DEFAULT_TIMEOUT))
                 .until(driver -> {
                    String actual = driver.findElement(locator).getText();
                    return actual != null && actual.contains(expected);
                 });
      } catch (TimeoutException e) {
         Assert.fail("Text của " + locator + " không chứa '" + expected + "'. Thực tế: '" + safeText(locator) + "'");
      }
      return getText(locator);
   }

   private String safeText(By locator) {
      try {
         return DriverManager.getDriver().findElement(locator).getText();
      } catch (Exception e) {
         return "<không tìm thấy element>";
      }
   }

   @Step("Đăng xuất qua Account menu")
   public SignInPage logout() {
      click(accountMenuButton);
      click(logoutButton);
      LogUtils.info("Đã logout.");
      return new SignInPage();
   }

   @Step("Mở tab Book từ bottom navigation")
   public BookPage openBookTab() {
      click(bottomNavBook);
      return new BookPage();
   }

   @Step("Mở tab Dashboard từ bottom navigation")
   public DashboardPage openDashboardTab() {
      click(bottomNavDashboard);
      return new DashboardPage();
   }
}
