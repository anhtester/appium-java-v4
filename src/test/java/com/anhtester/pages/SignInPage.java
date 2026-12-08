package com.anhtester.pages;

import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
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
   // accessibilityId chạy được cả 2 nền tảng: Android khớp content-desc, iOS khớp name/label
   private final By getStartedLink = AppiumBy.accessibilityId("Get started");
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
