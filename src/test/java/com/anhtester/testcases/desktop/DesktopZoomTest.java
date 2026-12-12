package com.anhtester.testcases.desktop;

import com.anhtester.common.BaseTest;
import com.anhtester.drivers.DriverManager;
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

/**
 * Tỉ lệ giao diện của app desktop Book AnhTester (Appium 4 + WinCore trên Windows).
 * <p>
 * App lưu tỉ lệ cho lần mở sau, nên mỗi test tự đưa về 100% (Ctrl + 0) trước khi kiểm tra
 * và trả về 100% sau khi xong, để các test độc lập với nhau.
 */
@Epic("Anh Tester Book App")
@Feature("Desktop - Interface scale")
public class DesktopZoomTest extends BaseTest {

   private ZoomPage resetZoom() {
      ZoomPage zoomPage = new ZoomPage().pressResetShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(100), "Không đưa được tỉ lệ giao diện về 100% trước khi test.");
      return zoomPage;
   }

   @AfterMethod(alwaysRun = true)
   public void restoreZoom() {
      if (DriverManager.getDriver() != null) {
         new ZoomPage().pressResetShortcut();
      }
   }

   @Test(priority = 1)
   @Story("UI")
   @Severity(SeverityLevel.NORMAL)
   @Description("Bấm nút tỉ lệ trên header mở bảng Interface scale có nút -, thanh trượt, nút +, % hiện tại và Reset; mặc định 100%")
   public void testZoomPanelDisplayed() {
      ZoomPage zoomPage = resetZoom()
              .openPanel()
              .verifyPanelControlsDisplayed();

      Assert.assertEquals(zoomPage.getPanelPercent(), 100, "Tỉ lệ mặc định phải là 100%.");
      Assert.assertTrue(zoomPage.isZoomInEnabled(), "Nút Zoom in phải bấm được ở 100%.");
      Assert.assertTrue(zoomPage.isZoomOutEnabled(), "Nút Zoom out phải bấm được ở 100%.");
   }

   @Test(priority = 2)
   @Story("Buttons")
   @Severity(SeverityLevel.CRITICAL)
   @Description("Bấm + hai lần thành 120%, bấm - một lần còn 110%; % trên header đổi theo; Reset về 100%")
   public void testZoomInOutByButtons() {
      ZoomPage zoomPage = resetZoom().openPanel();

      zoomPage.clickZoomIn().clickZoomIn();
      Assert.assertTrue(zoomPage.waitForPanelPercent(120), "Bấm + hai lần phải thành 120%. Thực tế: " + zoomPage.getPanelPercent() + "%");

      zoomPage.clickZoomOut();
      Assert.assertTrue(zoomPage.waitForPanelPercent(110), "Bấm - một lần phải còn 110%. Thực tế: " + zoomPage.getPanelPercent() + "%");

      zoomPage.closePanel();
      Assert.assertEquals(zoomPage.getHeaderPercent(), 110, "Nút trên header phải hiện 110%.");

      zoomPage.openPanel().clickReset();
      Assert.assertTrue(zoomPage.waitForPanelPercent(100), "Reset phải đưa về 100%.");
   }

   @Test(priority = 3)
   @Story("Keyboard shortcuts")
   @Severity(SeverityLevel.CRITICAL)
   @Description("Nhấn Ctrl + = ba lần thành 130%, Ctrl + - một lần còn 120%, Ctrl + 0 về 100%")
   public void testZoomByKeyboardShortcuts() {
      ZoomPage zoomPage = resetZoom();

      zoomPage.pressZoomInShortcut().pressZoomInShortcut().pressZoomInShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(130), "Ctrl + = ba lần phải thành 130%. Thực tế: " + zoomPage.getHeaderPercent() + "%");

      zoomPage.pressZoomOutShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(120), "Ctrl + - phải còn 120%. Thực tế: " + zoomPage.getHeaderPercent() + "%");

      zoomPage.pressResetShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(100), "Ctrl + 0 phải về 100%. Thực tế: " + zoomPage.getHeaderPercent() + "%");
   }

   @Test(priority = 4)
   @Story("Boundary")
   @Severity(SeverityLevel.NORMAL)
   @Description("Giá trị biên: thu nhỏ quá mức dừng ở 80% và nút - bị vô hiệu hoá")
   public void testZoomStopsAtMinimum() {
      ZoomPage zoomPage = resetZoom();

      // 100% -> 90% -> 80% -> vẫn 80% (không nhỏ hơn mức tối thiểu)
      zoomPage.pressZoomOutShortcut().pressZoomOutShortcut().pressZoomOutShortcut();
      Assert.assertTrue(zoomPage.waitForHeaderPercent(80), "Tỉ lệ nhỏ nhất phải là 80%. Thực tế: " + zoomPage.getHeaderPercent() + "%");

      zoomPage.openPanel();
      Assert.assertFalse(zoomPage.isZoomOutEnabled(), "Ở 80% nút Zoom out phải bị vô hiệu hoá.");
      Assert.assertTrue(zoomPage.isZoomInEnabled(), "Ở 80% nút Zoom in vẫn phải bấm được.");
   }
}
