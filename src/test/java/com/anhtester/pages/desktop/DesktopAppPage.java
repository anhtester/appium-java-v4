package com.anhtester.pages.desktop;

import com.anhtester.drivers.DriverManager;
import com.anhtester.keywords.MobileUI;
import com.anhtester.pages.BasePage;
import io.appium.java_client.AppiumBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

/**
 * Phần "vỏ" của app desktop Book AnhTester (Windows): menu cửa sổ, hộp thoại About, tiêu đề cửa sổ.
 * Đây là thành phần native của Electron, không phải trang React, nên locator theo UI Automation:
 * <pre>
 * MenuBar  > Button  Name = File | Edit | View | Help   (vi: Tệp | Sửa | Xem | Trợ giúp)
 * MenuItem           Name có kèm phím tắt: "Zoom in Ctrl+=", "About Book AnhTester"  ⇒ tìm bằng starts-with
 * Hộp thoại About    Text "Book AnhTester", Text "Version: x.y.z …", Button "OK" (nút Win32 CCPushButton)
 * </pre>
 * Chỉ dùng cho platform Windows (Appium 4 + driver WinCore).
 */
public class DesktopAppPage extends BasePage {

   private final By aboutVersionText = AppiumBy.xpath("//Text[starts-with(@Name, 'Version: ')]");
   private final By aboutOkButton = AppiumBy.xpath("//Button[@Name='OK']");
   private final By languageSwitch = AppiumBy.accessibilityId("language-switch");

   private static By menuBarItem(String name) {
      return AppiumBy.xpath("//MenuBar/*[@Name='" + name + "']");
   }

   private static By menuItemStartingWith(String prefix) {
      return AppiumBy.xpath("//MenuItem[starts-with(@Name, '" + prefix + "')]");
   }

   // ===================== Menu cửa sổ =====================

   @Step("Mở menu {0} trên thanh menu cửa sổ")
   public DesktopAppPage openMenu(String menuName) {
      MobileUI.clickElement(menuBarItem(menuName), DEFAULT_TIMEOUT);
      return this;
   }

   @Step("Chọn mục menu bắt đầu bằng: {0}")
   public DesktopAppPage clickMenuItem(String itemPrefix) {
      MobileUI.clickElement(menuItemStartingWith(itemPrefix), DEFAULT_TIMEOUT);
      return this;
   }

   public boolean isMenuBarItemDisplayed(String menuName) {
      return isDisplayed(menuBarItem(menuName), DEFAULT_TIMEOUT);
   }

   @Step("View → Zoom in")
   public DesktopAppPage zoomInFromViewMenu() {
      return openMenu("View").clickMenuItem("Zoom in");
   }

   @Step("View → Zoom out")
   public DesktopAppPage zoomOutFromViewMenu() {
      return openMenu("View").clickMenuItem("Zoom out");
   }

   // ===================== Hộp thoại About =====================

   @Step("Help → About Book AnhTester")
   public DesktopAppPage openAboutDialog() {
      return openMenu("Help").clickMenuItem("About");
   }

   /**
    * Dòng thông tin trong hộp thoại About, VD "Version: 1.0.0\nElectron: …\nAPI: …".
    */
   public String getAboutDetailText() {
      return MobileUI.getElementAttribute(aboutVersionText, "Name", DEFAULT_TIMEOUT);
   }

   @Step("Bấm OK để đóng hộp thoại About")
   public DesktopAppPage closeAboutDialog() {
      MobileUI.clickElement(aboutOkButton, DEFAULT_TIMEOUT);
      return this;
   }

   public boolean isAboutDialogOpen(int timeoutSeconds) {
      return isDisplayed(aboutOkButton, timeoutSeconds);
   }

   // ===================== Ngôn ngữ (nút EN / VI trên header) =====================

   /**
    * Nút ngôn ngữ có Name "Switch language: Tiếng Việt" khi app đang tiếng Anh (bấm để sang tiếng Việt).
    */
   public boolean isAppInEnglish() {
      String name = MobileUI.getElementAttribute(languageSwitch, "Name", DEFAULT_TIMEOUT);
      return name != null && name.contains("Tiếng Việt");
   }

   @Step("Bấm nút đổi ngôn ngữ trên header")
   public DesktopAppPage switchAppLanguage() {
      click(languageSwitch);
      return this;
   }

   /**
    * App nhớ ngôn ngữ cho lần mở sau ⇒ test nào đổi sang tiếng Việt phải trả về tiếng Anh
    * (các test khác assert chữ tiếng Anh).
    */
   @Step("Đưa app về tiếng Anh")
   public DesktopAppPage ensureEnglish() {
      if (!isAppInEnglish()) {
         switchAppLanguage();
      }
      return this;
   }

   // ===================== Cửa sổ =====================

   public String getWindowTitle() {
      return DriverManager.getDriver().getTitle();
   }
}
