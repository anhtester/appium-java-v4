package com.anhtester.testcases.desktop;

import com.anhtester.common.BaseTest;
import com.anhtester.drivers.DriverManager;
import com.anhtester.pages.desktop.DesktopAppPage;
import com.anhtester.pages.desktop.ZoomPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Menu cửa sổ của app desktop (File / Edit / View / Help) và hộp thoại native About.
 * Menu và hộp thoại là thành phần native của Electron trên Windows, không có trên Android / iOS.
 */
@Epic("Anh Tester Book App")
@Feature("Desktop - Window menu")
public class DesktopMenuTest extends BaseTest {

   private static final List<String> MENUS_EN = List.of("File", "Edit", "View", "Help");
   private static final List<String> MENUS_VI = List.of("Tệp", "Sửa", "Xem", "Trợ giúp");

   @AfterMethod(alwaysRun = true)
   public void restoreLanguageAndZoom() {
      if (DriverManager.getDriver() == null) {
         return;
      }
      DesktopAppPage app = new DesktopAppPage();
      if (app.isAboutDialogOpen(1)) {
         app.closeAboutDialog();
      }
      app.ensureEnglish();
      new ZoomPage().pressResetShortcut();
   }

   @Test(priority = 1)
   @Story("Menu bar")
   @Severity(SeverityLevel.NORMAL)
   @Description("Thanh menu cửa sổ có đủ File, Edit, View, Help")
   public void testMenuBarShowsAllMenus() {
      DesktopAppPage app = new DesktopAppPage();

      for (String menu : MENUS_EN) {
         Assert.assertTrue(app.isMenuBarItemDisplayed(menu), "Thiếu menu '" + menu + "' trên thanh menu cửa sổ.");
      }
   }

   @Test(priority = 2)
   @Story("View menu")
   @Severity(SeverityLevel.CRITICAL)
   @Description("View → Zoom in đổi tỉ lệ giao diện lên 110%, View → Zoom out trả về 100%")
   public void testZoomFromViewMenu() {
      DesktopAppPage app = new DesktopAppPage();
      ZoomPage zoomPage = new ZoomPage().pressResetShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(100), "Không đưa được tỉ lệ về 100% trước khi test.");

      app.zoomInFromViewMenu();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(110),
              "View → Zoom in phải đổi tỉ lệ thành 110%. Thực tế: " + zoomPage.getHeaderPercent() + "%");

      app.zoomOutFromViewMenu();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(100),
              "View → Zoom out phải trả về 100%. Thực tế: " + zoomPage.getHeaderPercent() + "%");
   }

   @Test(priority = 3)
   @Story("About dialog")
   @Severity(SeverityLevel.NORMAL)
   @Description("Help → About mở hộp thoại native có số phiên bản; bấm OK thì hộp thoại đóng")
   public void testAboutDialogShowsVersion() {
      DesktopAppPage app = new DesktopAppPage().openAboutDialog();

      Assert.assertTrue(app.isAboutDialogOpen(10), "Hộp thoại About không mở.");
      String detail = app.getAboutDetailText();
      Assert.assertTrue(detail.matches("(?s)Version: \\d+\\.\\d+\\.\\d+.*"),
              "Hộp thoại About phải có dòng 'Version: x.y.z'. Thực tế: " + detail);

      app.closeAboutDialog();
      Assert.assertFalse(app.isAboutDialogOpen(2), "Bấm OK mà hộp thoại About vẫn mở.");
   }

   @Test(priority = 4)
   @Story("Language")
   @Severity(SeverityLevel.NORMAL)
   @Description("Đổi app sang tiếng Việt thì thanh menu cửa sổ đổi thành Tệp, Sửa, Xem, Trợ giúp; đổi lại thì về tiếng Anh")
   public void testMenuFollowsAppLanguage() {
      DesktopAppPage app = new DesktopAppPage().ensureEnglish();

      app.switchAppLanguage();
      for (String menu : MENUS_VI) {
         Assert.assertTrue(app.isMenuBarItemDisplayed(menu), "Sau khi đổi sang tiếng Việt không thấy menu '" + menu + "'.");
      }

      app.switchAppLanguage();
      for (String menu : MENUS_EN) {
         Assert.assertTrue(app.isMenuBarItemDisplayed(menu), "Sau khi đổi lại tiếng Anh không thấy menu '" + menu + "'.");
      }
   }
}
