package com.anhtester.testcases;

import com.anhtester.common.BaseTest;
import com.anhtester.pages.DashboardPage;
import com.anhtester.utils.AccountManager;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Anh Tester Book App")
@Feature("Register")
public class RegisterTest extends BaseTest {

   @Test(priority = 1)
   @Story("UI")
   @Description("Màn hình Register hiển thị đầy đủ các trường bắt buộc")
   public void testRegisterPageDisplayed() {
      new DashboardPage()
              .openRegister()
              .verifyRegisterPageDisplayed();
   }

   @Test(priority = 2)
   @Story("Validation")
   @Description("Bấm Register khi để trống form, hiển thị lỗi bắt buộc nhập cho Name, Email, Password, Password Confirmation")
   public void testRegisterWithEmptyForm() {
      new DashboardPage()
              .openRegister()
              .clickRegister()
              .verifyNameError("Name is required.")
              .verifyEmailError("Email is required.")
              .verifyPasswordError("Password is required.")
              .verifyPasswordConfirmationError("Password confirmation is required.");
   }

   @Test(priority = 3)
   @Story("Validation")
   @Description("Nhập email sai định dạng, hiển thị lỗi Invalid email address")
   public void testRegisterWithInvalidEmail() {
      new DashboardPage()
              .openRegister()
              .fillForm("Anh Tester", "abc", "Demo@123", "Demo@123")
              .clickRegister()
              .verifyEmailError("Invalid email address");
   }

   @Test(priority = 4)
   @Story("Validation")
   @Description("Password Confirmation không khớp Password, hiển thị lỗi tương ứng")
   public void testRegisterWithPasswordMismatch() {
      new DashboardPage()
              .openRegister()
              .fillForm("Anh Tester", "mismatch@auto.test", "Demo@123", "Demo@456")
              .clickRegister()
              .verifyPasswordConfirmationError("Password confirmation does not match.");
   }

   @Test(priority = 5)
   @Story("Register success")
   @Description("Đăng ký tài khoản mới thành công, app chuyển về Sign in. Tài khoản được lưu vào configs/account.properties")
   public void testRegisterSuccess() {
      new DashboardPage()
              .openRegister()
              .registerNewAccount()
              .verifySignInPageDisplayed();

      Assert.assertTrue(AccountManager.exists(), "Tài khoản chưa được lưu vào " + AccountManager.ACCOUNT_FILE);
   }

   @Test(priority = 6, dependsOnMethods = "testRegisterSuccess")
   @Story("Validation")
   @Description("Đăng ký lại bằng email đã tồn tại (đọc từ account.properties), hiển thị lỗi Email already exists và vẫn ở màn hình Register")
   public void testRegisterWithExistingEmail() {
      AccountManager.Account account = AccountManager.load();

      new DashboardPage()
              .openRegister()
              .fillForm("Duplicate User", account.email(), account.password(), account.password())
              .clickRegister()
              .verifyEmailError("Email already exists.")
              .verifyStillOnRegisterPage();
   }

   @Test(priority = 7)
   @Story("Navigation")
   @Description("Từ màn hình Register bấm link Sign in để chuyển sang màn hình Sign in")
   public void testNavigateFromRegisterToSignIn() {
      new DashboardPage()
              .openRegister()
              .openSignIn()
              .verifySignInPageDisplayed();
   }
}
