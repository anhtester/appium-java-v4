package com.anhtester.testcases.desktop;

import com.anhtester.common.BaseTest;
import com.anhtester.pages.DashboardPage;
import com.anhtester.pages.SignInPage;
import com.anhtester.utils.AccountManager;
import com.anhtester.utils.AccountManager.Account;
import com.anhtester.utils.LogUtils;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Thao tác bằng bàn phím trên app desktop: Enter để gửi form, Tab để chuyển ô.
 * Người dùng desktop quen đăng nhập bằng Enter thay vì bấm nút, nên cần test riêng.
 */
@Epic("Anh Tester Book App")
@Feature("Desktop - Keyboard")
public class DesktopKeyboardTest extends BaseTest {

   private Account getOrCreateAccount() {
      if (!AccountManager.exists()) {
         LogUtils.warn("Chưa có account.properties -> đăng ký tài khoản mới trước khi login.");
         new DashboardPage().openRegister().registerNewAccount().backToHome();
      }
      return AccountManager.load();
   }

   @Test(priority = 1)
   @Story("Enter key")
   @Severity(SeverityLevel.NORMAL)
   @Description("Form Sign in để trống, nhấn Enter trong ô Password: form được gửi và hiện lỗi bắt buộc nhập")
   public void testEnterKeySubmitsEmptySignInForm() {
      new DashboardPage()
              .openSignIn()
              .submitByEnterKey()
              .verifyEmailError("Email is required.")
              .verifyPasswordError("Password is required.");
   }

   @Test(priority = 2)
   @Story("Enter key")
   @Severity(SeverityLevel.CRITICAL)
   @Description("Nhập email, mật khẩu đúng rồi nhấn Enter (không bấm nút Login account): đăng nhập thành công")
   public void testLoginWithEnterKey() {
      Account account = getOrCreateAccount();

      new DashboardPage()
              .openSignIn()
              .enterCredentials(account.email(), account.password())
              .submitByEnterKey();

      // verifyWelcomeUser có assertion: thấy lời chào theo tên, không còn thẻ Sign in
      new DashboardPage()
              .verifyWelcomeUser(account.name())
              .logout(); // Dọn dẹp: các test sau bắt đầu ở trạng thái chưa đăng nhập
   }

   @Test(priority = 3)
   @Story("Tab key")
   @Severity(SeverityLevel.MINOR)
   @Description("Đứng ở ô Email nhấn Tab thì con trỏ chuyển sang ô Password")
   public void testTabMovesFocusFromEmailToPassword() {
      SignInPage signInPage = new DashboardPage()
              .openSignIn()
              .pressTabFromEmail();

      Assert.assertTrue(signInPage.isPasswordFieldFocused(), "Nhấn Tab từ ô Email nhưng ô Password không nhận focus.");
   }
}
