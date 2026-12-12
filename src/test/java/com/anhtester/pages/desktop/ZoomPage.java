package com.anhtester.pages.desktop;

import com.anhtester.drivers.DriverManager;
import com.anhtester.pages.BasePage;
import com.anhtester.keywords.MobileUI;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tỉ lệ giao diện (Interface scale) - chỉ có ở app desktop Book AnhTester (Windows / macOS).
 * <p>
 * Giống Telegram Desktop: phóng to / thu nhỏ chữ và toàn bộ giao diện từ 80% đến 200%, mỗi nấc 10%.
 * Đổi được bằng nút trên thanh đầu trang, phím tắt Ctrl + / Ctrl - / Ctrl 0, Ctrl + lăn chuột hoặc menu View.
 * Giá trị được app lưu lại cho lần mở sau.
 * <pre>
 * id HTML (= AutomationId trên Windows)   Phần tử
 *   zoom-button                           Nút trên header, Name = "Interface scale: 110%"
 *   zoom-panel                            Bảng điều chỉnh (mở khi bấm zoom-button)
 *   zoom-out / zoom-in                    Nút - / + (disabled ở 80% / 200%)
 *   zoom-slider                           Thanh trượt (UIA Slider)
 *   zoom-value                            % hiện tại, Name = "110%"
 *   zoom-reset                            Về 100%
 * </pre>
 */
public class ZoomPage extends BasePage {

   private static final Pattern PERCENT = Pattern.compile("(\\d+)%");

   private final By zoomButton = testId("zoom-button");
   private final By zoomPanel = testId("zoom-panel");
   private final By zoomOutButton = testId("zoom-out");
   private final By zoomInButton = testId("zoom-in");
   private final By zoomSlider = testId("zoom-slider");
   private final By zoomValue = testId("zoom-value");
   private final By zoomResetButton = testId("zoom-reset");

   @Step("Mở bảng Interface scale")
   public ZoomPage openPanel() {
      click(zoomButton);
      verifyDisplayed(zoomPanel, "Không mở được bảng Interface scale.");
      return this;
   }

   @Step("Đóng bảng Interface scale (phím Esc)")
   public ZoomPage closePanel() {
      focusAppWindowOnWindows();
      new Actions(DriverManager.getDriver()).sendKeys(Keys.ESCAPE).perform();
      return this;
   }

   @Step("Verify bảng Interface scale có đủ nút -, thanh trượt, nút +, giá trị và Reset")
   public ZoomPage verifyPanelControlsDisplayed() {
      verifyDisplayed(zoomOutButton, "Không thấy nút Zoom out.");
      verifyDisplayed(zoomSlider, "Không thấy thanh trượt tỉ lệ.");
      verifyDisplayed(zoomInButton, "Không thấy nút Zoom in.");
      verifyDisplayed(zoomValue, "Không thấy % hiện tại.");
      verifyDisplayed(zoomResetButton, "Không thấy nút Reset to 100%.");
      return this;
   }

   @Step("Bấm nút Zoom in (+)")
   public ZoomPage clickZoomIn() {
      click(zoomInButton);
      return this;
   }

   @Step("Bấm nút Zoom out (-)")
   public ZoomPage clickZoomOut() {
      click(zoomOutButton);
      return this;
   }

   @Step("Bấm nút Reset to 100%")
   public ZoomPage clickReset() {
      click(zoomResetButton);
      return this;
   }

   @Step("Nhấn Ctrl + = (phóng to)")
   public ZoomPage pressZoomInShortcut() {
      pressCtrl("=");
      return this;
   }

   @Step("Nhấn Ctrl + - (thu nhỏ)")
   public ZoomPage pressZoomOutShortcut() {
      pressCtrl("-");
      return this;
   }

   @Step("Nhấn Ctrl + 0 (về 100%)")
   public ZoomPage pressResetShortcut() {
      pressCtrl("0");
      return this;
   }

   /**
    * % hiển thị trong bảng (zoom-value). Đọc thuộc tính Name của UI Automation.
    */
   public int getPanelPercent() {
      return parsePercent(MobileUI.getElementAttribute(zoomValue, "Name", DEFAULT_TIMEOUT));
   }

   /**
    * % trên nút header, đọc từ Name "Interface scale: 110%" (dùng được khi bảng đang đóng).
    */
   public int getHeaderPercent() {
      return parsePercent(MobileUI.getElementAttribute(zoomButton, "Name", DEFAULT_TIMEOUT));
   }

   /**
    * Chờ nút header hiện đúng % (giao diện đổi tỉ lệ bất đồng bộ sau khi bấm / nhấn phím).
    */
   public boolean waitForHeaderPercent(int expected) {
      return waitForPercent(zoomButton, expected);
   }

   public boolean waitForPanelPercent(int expected) {
      return waitForPercent(zoomValue, expected);
   }

   public boolean isZoomInEnabled() {
      return MobileUI.isElementEnabled(zoomInButton);
   }

   public boolean isZoomOutEnabled() {
      return MobileUI.isElementEnabled(zoomOutButton);
   }

   // ===================== Helpers =====================

   private void pressCtrl(String key) {
      focusAppWindowOnWindows();
      new Actions(DriverManager.getDriver())
              .keyDown(Keys.CONTROL)
              .sendKeys(key)
              .keyUp(Keys.CONTROL)
              .perform();
   }

   private boolean waitForPercent(By locator, int expected) {
      try {
         new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(DEFAULT_TIMEOUT))
                 .until(driver -> parsePercent(driver.findElement(locator).getAttribute("Name")) == expected);
         return true;
      } catch (TimeoutException e) {
         return false;
      }
   }

   private static int parsePercent(String text) {
      Matcher matcher = PERCENT.matcher(text == null ? "" : text);
      return matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;
   }
}
