package com.anhtester.testcases;

import com.anhtester.common.BaseTest;
import com.anhtester.pages.DashboardPage;
import com.anhtester.pages.SignInPage;
import com.anhtester.utils.AccountManager;
import com.anhtester.utils.AccountManager.Account;
import com.anhtester.utils.LogUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

/**
 * Tài khoản dùng để login được đọc từ configs/account.properties (do RegisterTest tạo).
 * Nếu file chưa có (chạy riêng LoginTest), test sẽ tự đăng ký một tài khoản mới rồi lưu lại.
 */
@Epic("Anh Tester Book App")
@Feature("Login")
public class LoginTest extends BaseTest {

   private Account getOrCreateAccount() {
      if (!AccountManager.exists()) {
         LogUtils.warn("Chưa có account.properties -> đăng ký tài khoản mới trước khi login.");
         new DashboardPage().openRegister().registerNewAccount().backToHome();
      }
      return AccountManager.load();
   }

   @Test(priority = 1)
   @Story("UI")
   @Description("Màn hình Sign in hiển thị Email, Password và nút Login account")
   public void testSignInPageDisplayed() {
      new DashboardPage()
              .openSignIn()
              .verifySignInPageDisplayed();
   }

   @Test(priority = 2)
   @Story("Validation")
   @Description("Bấm Login account khi để trống form, hiển thị lỗi bắt buộc nhập")
   public void testLoginWithEmptyForm() {
      new DashboardPage()
              .openSignIn()
              .clickLogin()
              .verifyEmailError("Email is required.")
              .verifyPasswordError("Password is required.");
   }

   @Test(priority = 3)
   @Story("Validation")
   @Description("Nhập email sai định dạng, hiển thị lỗi Invalid email address")
   public void testLoginWithInvalidEmailFormat() {
      new DashboardPage()
              .openSignIn()
              .enterCredentials("abc", "123456")
              .clickLogin()
              .verifyEmailError("Invalid email address");
   }

   @Test(priority = 4)
   @Story("Login fail")
   @Description("Đăng nhập với email đúng (đọc từ file) nhưng sai mật khẩu, vẫn ở màn hình Sign in")
   public void testLoginWithWrongPassword() {
      Account account = getOrCreateAccount();

      new DashboardPage()
              .openSignIn()
              .enterCredentials(account.email(), "WrongPass@999")
              .clickLogin()
              .verifyStillOnSignInPage();
   }

   @Test(priority = 5)
   @Story("Login fail")
   @Description("Đăng nhập với email chưa đăng ký, vẫn ở màn hình Sign in")
   public void testLoginWithUnregisteredEmail() {
      new DashboardPage()
              .openSignIn()
              .enterCredentials("not_registered_" + System.currentTimeMillis() + "@auto.test", "Demo@123")
              .clickLogin()
              .verifyStillOnSignInPage();
   }

   @Test(priority = 6)
   @Story("Login success")
   @Description("Đăng nhập thành công với tài khoản đọc từ account.properties, Dashboard hiển thị lời chào theo tên")
   public void testLoginSuccess() {
      Account account = getOrCreateAccount();

      new DashboardPage()
              .openSignIn()
              .login(account.email(), account.password())
              .verifyWelcomeUser(account.name())
              .logout(); // Dọn dẹp: logout để các test sau bắt đầu ở trạng thái chưa đăng nhập
   }

   @Test(priority = 7)
   @Story("Logout")
   @Description("Đăng nhập thành công rồi Logout, app quay về màn hình Sign in")
   public void testLogout() {
      Account account = getOrCreateAccount();

      SignInPage signInPage = new DashboardPage()
              .openSignIn()
              .login(account.email(), account.password())
              .verifyWelcomeUser(account.name())
              .logout();
      signInPage.verifySignInPageDisplayed();
   }

   @Test(priority = 8)
   @Story("Navigation")
   @Description("Từ màn hình Sign in bấm Get started để chuyển sang màn hình Register")
   public void testNavigateFromSignInToRegister() {
      new DashboardPage()
              .openSignIn()
              .openRegister()
              .verifyRegisterPageDisplayed();
   }
}
