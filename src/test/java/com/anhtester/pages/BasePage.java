package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import com.anhtester.keywords.MobileUI;
import com.anhtester.utils.LogUtils;
import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/**
 * Lớp cha cho tất cả Page Object của app Anh Tester Book.
 * <p>
 * Lưu ý về locator: app đặt resource-id dạng "sign-in-email" (không có tiền tố package).
 * UiAutomator2 với chiến lược AppiumBy.id("sign-in-email") sẽ tự thêm "com.anhtester.book:id/"
 * nên KHÔNG tìm thấy. Vì vậy dùng UiSelector().resourceId("...") qua hàm {@link #resourceId(String)}.
 */
public class BasePage {

   protected static final int DEFAULT_TIMEOUT = 15;

   // ===== Header & Bottom navigation (dùng chung cho các màn hình sau khi vào app) =====
   protected final By accountMenuButton = resourceId("account-menu-button");
   protected final By logoutButton = resourceId("account-logout");
   protected final By bottomNavDashboard = resourceId("bottom-nav-dashboard");
   protected final By bottomNavBook = resourceId("bottom-nav-book-management");

   // ===== Locator helpers =====

   /**
    * Tìm element theo resource-id chính xác (không tự thêm tiền tố package).
    */
   protected static By resourceId(String id) {
      return AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"" + id + "\")");
   }

   /**
    * Cuộn trong vùng scrollable đến khi thấy element có resource-id tương ứng.
    */
   protected static By scrollToResourceId(String id) {
      return AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector().scrollable(true))"
              + ".scrollIntoView(new UiSelector().resourceId(\"" + id + "\"))");
   }

   protected static By text(String text) {
      return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
   }

   protected static By textContains(String text) {
      return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + text + "\")");
   }

   protected static By textStartsWith(String text) {
      return AppiumBy.androidUIAutomator("new UiSelector().textStartsWith(\"" + text + "\")");
   }

   // ===== Common actions / verifications =====

   protected boolean isDisplayed(By locator, int timeoutSeconds) {
      try {
         new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds))
                 .until(ExpectedConditions.visibilityOfElementLocated(locator));
         return true;
      } catch (TimeoutException e) {
         return false;
      }
   }

   protected void verifyDisplayed(By locator, String message) {
      Assert.assertTrue(isDisplayed(locator, DEFAULT_TIMEOUT), message);
   }

   protected String getText(By locator) {
      WebElement element = MobileUI.waitForElementVisible(locator, DEFAULT_TIMEOUT);
      return element.getText();
   }

   protected void click(By locator) {
      MobileUI.clickElement(locator, DEFAULT_TIMEOUT);
   }

   protected void setText(By locator, String value) {
      MobileUI.setText(locator, value, DEFAULT_TIMEOUT);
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
