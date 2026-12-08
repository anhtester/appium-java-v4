package com.anhtester.pages;

import com.anhtester.utils.AccountManager;
import com.anhtester.utils.AccountManager.Account;
import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.testng.Assert;

/**
 * Màn hình Register (Sign up).
 * Form dài hơn màn hình nên các element phía dưới dùng testIdScrollIntoView(...) để tự cuộn tới (Android: UiScrollable, iOS: mobile: scroll).
 */
public class RegisterPage extends BasePage {

   private final By title = text("Sign up");
   private final By nameField = testIdScrollIntoView("user-name");
   private final By phoneField = testIdScrollIntoView("user-phone");
   private final By emailField = testIdScrollIntoView("user-email");
   private final By passwordField = testIdScrollIntoView("user-password");
   private final By passwordConfirmationField = testIdScrollIntoView("user-password-confirmation");
   private final By registerButton = testIdScrollIntoView("sign-up-submit");

   private final By nameHelperText = testIdScrollIntoView("user-name-helper-text");
   private final By emailHelperText = testIdScrollIntoView("user-email-helper-text");
   private final By passwordHelperText = testIdScrollIntoView("user-password-helper-text");
   private final By passwordConfirmationHelperText = testIdScrollIntoView("user-password-confirmation-helper-text");

   // accessibilityId chạy được cả 2 nền tảng: Android khớp content-desc, iOS khớp name/label
   private final By signInLink = AppiumBy.accessibilityId("Sign in");

   @Step("Verify màn hình Register hiển thị")
   public RegisterPage verifyRegisterPageDisplayed() {
      verifyDisplayed(title, "Không thấy tiêu đề Sign up.");
      verifyDisplayed(nameField, "Không thấy ô Name.");
      verifyDisplayed(phoneField, "Không thấy ô Phone.");
      verifyDisplayed(emailField, "Không thấy ô Email.");
      verifyDisplayed(passwordField, "Không thấy ô Password.");
      verifyDisplayed(passwordConfirmationField, "Không thấy ô Password Confirmation.");
      verifyDisplayed(registerButton, "Không thấy nút Register.");
      return this;
   }

   @Step("Điền form Register: name={0}, email={1}")
   public RegisterPage fillForm(String name, String email, String password, String passwordConfirmation) {
      if (name != null) setText(nameField, name);
      if (email != null) setText(emailField, email);
      if (password != null) setText(passwordField, password);
      if (passwordConfirmation != null) setText(passwordConfirmationField, passwordConfirmation);
      return this;
   }

   @Step("Bấm Register")
   public RegisterPage clickRegister() {
      click(registerButton);
      return this;
   }

   /**
    * Đăng ký tài khoản mới, thành công thì app chuyển về màn hình Sign in.
    * Tài khoản được lưu vào account.properties để các test sau đọc lại.
    */
   @Step("Đăng ký tài khoản mới và lưu vào account.properties")
   public SignInPage registerNewAccount() {
      Account account = AccountManager.generateNewAccount();
      fillForm(account.name(), account.email(), account.password(), account.password());
      clickRegister();

      SignInPage signInPage = new SignInPage();
      signInPage.verifySignInPageDisplayed();
      AccountManager.save(account);
      return signInPage;
   }

   @Step("Verify lỗi Name: {0}")
   public RegisterPage verifyNameError(String expected) {
      Assert.assertEquals(getText(nameHelperText), expected, "Thông báo lỗi Name không đúng.");
      return this;
   }

   @Step("Verify lỗi Email: {0}")
   public RegisterPage verifyEmailError(String expected) {
      Assert.assertEquals(getText(emailHelperText), expected, "Thông báo lỗi Email không đúng.");
      return this;
   }

   @Step("Verify lỗi Password: {0}")
   public RegisterPage verifyPasswordError(String expected) {
      Assert.assertEquals(getText(passwordHelperText), expected, "Thông báo lỗi Password không đúng.");
      return this;
   }

   @Step("Verify lỗi Password Confirmation: {0}")
   public RegisterPage verifyPasswordConfirmationError(String expected) {
      Assert.assertEquals(getText(passwordConfirmationHelperText), expected, "Thông báo lỗi Password Confirmation không đúng.");
      return this;
   }

   @Step("Verify vẫn ở màn hình Register (đăng ký thất bại)")
   public RegisterPage verifyStillOnRegisterPage() {
      Assert.assertFalse(isDisplayed(testId("sign-in-submit"), 5), "Không mong đợi chuyển sang màn hình Sign in.");
      verifyDisplayed(registerButton, "Không còn ở màn hình Register.");
      return this;
   }

   @Step("Chuyển sang màn hình Sign in")
   public SignInPage openSignIn() {
      click(signInLink);
      return new SignInPage();
   }
}
