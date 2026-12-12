package com.anhtester.testcases.desktop;

import com.anhtester.common.BaseTest;
import com.anhtester.pages.DashboardPage;
import com.anhtester.pages.desktop.DesktopAppPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Cửa sổ app desktop: tiêu đề cố định "Book AnhTester" dù chuyển trang
 * (app chặn tiêu đề đổi theo từng trang để automation bắt cửa sổ ổn định).
 */
@Epic("Anh Tester Book App")
@Feature("Desktop - Window")
public class DesktopWindowTest extends BaseTest {

   private static final String APP_TITLE = "Book AnhTester";

   @Test(priority = 1)
   @Story("Window title")
   @Severity(SeverityLevel.NORMAL)
   @Description("Tiêu đề cửa sổ là 'Book AnhTester' ở Dashboard và giữ nguyên khi chuyển sang màn Sign in")
   public void testWindowTitleStaysTheSame() {
      DesktopAppPage app = new DesktopAppPage();
      Assert.assertEquals(app.getWindowTitle(), APP_TITLE, "Tiêu đề cửa sổ ở Dashboard không đúng.");

      new DashboardPage().openSignIn().verifySignInPageDisplayed();
      Assert.assertEquals(app.getWindowTitle(), APP_TITLE, "Chuyển sang Sign in thì tiêu đề cửa sổ bị đổi.");
   }
}
