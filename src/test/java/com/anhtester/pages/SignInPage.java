package com.anhtester.pages;

import com.anhtester.drivers.DriverManager;
import com.anhtester.keywords.MobileUI;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;

/**
 * Màn hình Sign in.
 */
public class SignInPage extends BasePage {

   private final By title = text("Sign in");
   private final By emailField = testId("sign-in-email");
   private final By passwordField = testId("sign-in-password");
   private final By loginButton = testId("sign-in-submit");
   private final By emailHelperText = testId("sign-in-email-helper-text");
   private final By passwordHelperText = testId("sign-in-password-helper-text");
   // AppBy.accessibilityId: Android khớp content-desc, iOS khớp name/label, Windows khớp Name
   private final By getStartedLink = AppBy.accessibilityId("Get started");
   private final By backToHomeButton = testId("auth-back-home");

   @Step("Verify màn hình Sign in hiển thị")
   public SignInPage verifySignInPageDisplayed() {
      verifyDisplayed(title, "Không thấy tiêu đề Sign in.");
      verifyDisplayed(emailField, "Không thấy ô Email.");
      verifyDisplayed(passwordField, "Không thấy ô Password.");
      verifyDisplayed(loginButton, "Không thấy nút Login account.");
      return this;
   }

   @Step("Nhập email '{0}' và password")
   public SignInPage enterCredentials(String email, String password) {
      setText(emailField, email);
      setText(passwordField, password);
      return this;
   }

   @Step("Bấm Login account")
   public SignInPage clickLogin() {
      click(loginButton);
      return this;
   }

   @Step("Nhấn Enter trong ô Password để gửi form")
   public SignInPage submitByEnterKey() {
      click(passwordField);
      new Actions(DriverManager.getDriver()).sendKeys(Keys.ENTER).perform();
      return this;
   }

   @Step("Đặt con trỏ vào ô Email rồi nhấn Tab")
   public SignInPage pressTabFromEmail() {
      click(emailField);
      new Actions(DriverManager.getDriver()).sendKeys(Keys.TAB).perform();
      return this;
   }

   /**
    * Ô Password đang có focus bàn phím (thuộc tính UI Automation HasKeyboardFocus, chỉ có trên Windows).
    */
   public boolean isPasswordFieldFocused() {
      return "true".equalsIgnoreCase(MobileUI.getElementAttribute(passwordField, "HasKeyboardFocus", DEFAULT_TIMEOUT));
   }

   @Step("Đăng nhập với email: {0}")
   public DashboardPage login(String email, String password) {
      enterCredentials(email, password);
      clickLogin();
      return new DashboardPage();
   }

   @Step("Verify thông báo lỗi Email: {0}")
   public SignInPage verifyEmailError(String expectedMessage) {
      Assert.assertEquals(getText(emailHelperText), expectedMessage, "Thông báo lỗi Email không đúng.");
      return this;
   }

   @Step("Verify thông báo lỗi Password: {0}")
   public SignInPage verifyPasswordError(String expectedMessage) {
      Assert.assertEquals(getText(passwordHelperText), expectedMessage, "Thông báo lỗi Password không đúng.");
      return this;
   }

   @Step("Verify vẫn ở màn hình Sign in (đăng nhập thất bại)")
   public SignInPage verifyStillOnSignInPage() {
      // Chờ một chút để app xử lý request đăng nhập
      Assert.assertFalse(isDisplayed(textStartsWith("Welcome "), 5), "Không mong đợi đăng nhập thành công.");
      verifyDisplayed(loginButton, "Không còn ở màn hình Sign in.");
      return this;
   }

   @Step("Chuyển sang màn hình Register (Get started)")
   public RegisterPage openRegister() {
      click(getStartedLink);
      return new RegisterPage();
   }

   @Step("Quay lại Dashboard (Back to home)")
   public DashboardPage backToHome() {
      click(backToHomeButton);
      return new DashboardPage();
   }
}
