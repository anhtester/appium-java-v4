package com.anhtester.keywords;

import com.anhtester.constants.ConfigData;
import com.anhtester.reports.AllureManager;
import com.anhtester.utils.LogUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.anhtester.drivers.DriverManager.getDriver;

/**
 * Keyword dùng chung cho thao tác mobile: gesture (W3C Actions), click, nhập text, đọc text/attribute, verify, wait.
 * <p>
 * Mỗi hàm có 2 bản: truyền timeout (giây) hoặc dùng TIMEOUT_EXPLICIT_DEFAULT trong config.properties.
 * Trước mỗi thao tác chờ STEP_ACTION_TIMEOUT giây (config.properties).
 */
public final class MobileUI {

   private static final int DEFAULT_TIMEOUT = Integer.parseInt(ConfigData.TIMEOUT_EXPLICIT_DEFAULT);
   private static final double STEP_ACTION_TIMEOUT = Double.parseDouble(ConfigData.STEP_ACTION_TIMEOUT);

   private MobileUI() {
   }

   public static void sleep(double second) {
      LogUtils.info("[MobileUI] Sleeping for " + second + " seconds.");
      try {
         Thread.sleep((long) (1000 * second));
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
   }

   // ===================== Gesture (W3C Actions) =====================

   public static void swipe(int startX, int startY, int endX, int endY, int durationMillis) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Executing swipe from (" + startX + "," + startY + ") to (" + endX + "," + endY + ") with duration " + durationMillis + "ms.");
      drag(startX, startY, endX, endY, durationMillis);
   }

   public static void swipeLeft() {
      Dimension size = getDriver().manage().window().getSize();
      int y = (int) (size.height * 0.3);
      LogUtils.info("[MobileUI] Executing swipeLeft.");
      swipe((int) (size.width * 0.8), y, (int) (size.width * 0.2), y, 200);
   }

   public static void swipeRight() {
      Dimension size = getDriver().manage().window().getSize();
      int y = (int) (size.height * 0.3);
      LogUtils.info("[MobileUI] Executing swipeRight.");
      swipe((int) (size.width * 0.2), y, (int) (size.width * 0.8), y, 200);
   }

   public static void scroll(int startX, int startY, int endX, int endY, int durationMillis) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Executing scroll from (" + startX + "," + startY + ") to (" + endX + "," + endY + ") with duration " + durationMillis + "ms.");
      drag(startX, startY, endX, endY, durationMillis);
   }

   /**
    * Chạm vào giữa element, giữ 500ms.
    */
   public static void tap(WebElement element) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Executing tap on element: " + element);
      Point location = element.getLocation();
      Dimension size = element.getSize();
      press(location.getX() + size.getWidth() / 2, location.getY() + size.getHeight() / 2, 500);
   }

   /**
    * Chạm nhẹ nhanh (200ms) tại toạ độ.
    */
   public static void tap(int x, int y) {
      tap(x, y, 200);
   }

   public static void tap(int x, int y, int milliSecondDuration) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Executing tap at coordinates (" + x + "," + y + ") with pause " + milliSecondDuration + "ms.");
      press(x, y, milliSecondDuration);
   }

   /**
    * Zoom bằng 2 ngón tay quanh tâm element: scale > 1 phóng to (2 ngón tách ra), scale < 1 thu nhỏ (2 ngón chụm lại).
    */
   public static void zoom(WebElement element, double scale) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Executing zoom " + (scale > 1 ? "in" : "out") + " on element: " + element + " with scale factor: " + scale);
      Point location = element.getLocation();
      Dimension size = element.getSize();
      int centerX = location.getX() + size.getWidth() / 2;
      int centerY = location.getY() + size.getHeight() / 2;
      int distance = 100; // Khoảng cách ban đầu từ mỗi ngón tới tâm
      int endDistance = (int) (distance * scale);

      PointerInput finger1 = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
      PointerInput finger2 = new PointerInput(PointerInput.Kind.TOUCH, "finger2");
      Sequence zoom1 = new Sequence(finger1, 1)
              .addAction(finger1.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX - distance, centerY))
              .addAction(finger1.createPointerDown(0));
      Sequence zoom2 = new Sequence(finger2, 1)
              .addAction(finger2.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX + distance, centerY))
              .addAction(finger2.createPointerDown(0));

      int steps = 10;
      for (int i = 1; i <= steps; i++) {
         int offset = distance + (endDistance - distance) * i / steps;
         zoom1.addAction(finger1.createPointerMove(Duration.ofMillis(50), PointerInput.Origin.viewport(), centerX - offset, centerY));
         zoom2.addAction(finger2.createPointerMove(Duration.ofMillis(50), PointerInput.Origin.viewport(), centerX + offset, centerY));
      }

      zoom1.addAction(finger1.createPointerUp(0));
      zoom2.addAction(finger2.createPointerUp(0));
      getDriver().perform(List.of(zoom1, zoom2));
   }

   /**
    * Android: cuộn xuống trong vùng cố định bằng "mobile: scrollGesture".
    */
   public static void scrollGestureCommand() {
      sleep(STEP_ACTION_TIMEOUT);
      Map<String, Object> scrollParams = Map.of(
              "left", 670, "top", 500, "width", 200, "height", 2000,
              "direction", "down", "percent", 1);
      LogUtils.info("[MobileUI] Executing scrollGesture command with params: " + scrollParams);
      getDriver().executeScript("mobile: scrollGesture", scrollParams);
   }

   private static void drag(int startX, int startY, int endX, int endY, int durationMillis) {
      PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
      Sequence swipe = new Sequence(finger, 1)
              .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY))
              .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
              .addAction(finger.createPointerMove(Duration.ofMillis(durationMillis), PointerInput.Origin.viewport(), endX, endY))
              .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
      getDriver().perform(List.of(swipe));
   }

   private static void press(int x, int y, int pauseMillis) {
      PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
      Sequence tap = new Sequence(finger, 1)
              .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y))
              .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
              .addAction(new Pause(finger, Duration.ofMillis(pauseMillis)))
              .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
      getDriver().perform(List.of(tap));
   }

   // ===================== Click / Text / Attribute =====================

   @Step("Click element {0} within {1}s")
   public static void clickElement(By locator, int second) {
      click(locator, second, () -> waitForElementToBeClickable(locator, second));
   }

   @Step("Click element {0}")
   public static void clickElement(By locator) {
      click(locator, DEFAULT_TIMEOUT, () -> waitForElementToBeClickable(locator, DEFAULT_TIMEOUT));
   }

   @Step("Click element {0} within {1}s")
   public static void clickElement(WebElement element, int second) {
      click(element, second, () -> waitForElementToBeClickable(element, second));
   }

   @Step("Click element {0}")
   public static void clickElement(WebElement element) {
      click(element, DEFAULT_TIMEOUT, () -> waitForElementToBeClickable(element, DEFAULT_TIMEOUT));
   }

   @Step("Set text '{1}' on element {0}")
   public static void setText(By locator, String text) {
      typeText(locator, text, DEFAULT_TIMEOUT, () -> waitForElementVisible(locator, DEFAULT_TIMEOUT));
   }

   @Step("Set text '{1}' on element {0} within {2}s")
   public static void setText(By locator, String text, int second) {
      typeText(locator, text, second, () -> waitForElementVisible(locator, second));
   }

   @Step("Set text '{1}' on element {0}")
   public static void setText(WebElement element, String text) {
      typeText(element, text, DEFAULT_TIMEOUT, () -> waitForElementVisible(element, DEFAULT_TIMEOUT));
   }

   @Step("Set text '{1}' on element {0} within {2}s")
   public static void setText(WebElement element, String text, int second) {
      typeText(element, text, second, () -> waitForElementVisible(element, second));
   }

   @Step("Clear text on element {0}")
   public static void clearText(By locator) {
      clear(locator, DEFAULT_TIMEOUT, () -> waitForElementVisible(locator, DEFAULT_TIMEOUT));
   }

   @Step("Clear text on element {0} within {1}s")
   public static void clearText(By locator, int second) {
      clear(locator, second, () -> waitForElementVisible(locator, second));
   }

   @Step("Clear text on element {0}")
   public static void clearText(WebElement element) {
      clear(element, DEFAULT_TIMEOUT, () -> waitForElementVisible(element, DEFAULT_TIMEOUT));
   }

   @Step("Clear text on element {0} within {1}s")
   public static void clearText(WebElement element, int second) {
      clear(element, second, () -> waitForElementVisible(element, second));
   }

   @Step("Get text from element {0}")
   public static String getElementText(By locator) {
      return readText(locator, DEFAULT_TIMEOUT, () -> waitForElementVisible(locator, DEFAULT_TIMEOUT));
   }

   @Step("Get text from element {0} within {1}s")
   public static String getElementText(By locator, int second) {
      return readText(locator, second, () -> waitForElementVisible(locator, second));
   }

   public static String getElementText(WebElement element) {
      return readText(element, DEFAULT_TIMEOUT, () -> waitForElementVisible(element, DEFAULT_TIMEOUT));
   }

   public static String getElementText(WebElement element, int second) {
      return readText(element, second, () -> waitForElementVisible(element, second));
   }

   public static String getElementAttribute(By locator, String attribute) {
      return readAttribute(locator, attribute, DEFAULT_TIMEOUT, () -> waitForElementVisible(locator, DEFAULT_TIMEOUT));
   }

   public static String getElementAttribute(By locator, String attribute, int second) {
      return readAttribute(locator, attribute, second, () -> waitForElementVisible(locator, second));
   }

   public static String getElementAttribute(WebElement element, String attribute) {
      return readAttribute(element, attribute, DEFAULT_TIMEOUT, () -> waitForElementVisible(element, DEFAULT_TIMEOUT));
   }

   public static String getElementAttribute(WebElement element, String attribute, int second) {
      return readAttribute(element, attribute, second, () -> waitForElementVisible(element, second));
   }

   private static void click(Object target, int timeout, Supplier<WebElement> clickable) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Clicking element: " + target + " within " + timeout + "s.");
      screenshotIfEnabled();
      clickable.get().click();
   }

   private static void typeText(Object target, String text, int timeout, Supplier<WebElement> visible) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Setting text '" + text + "' on element: " + target + " with timeout " + timeout + "s.");
      screenshotIfEnabled();
      WebElement element = visible.get();
      element.click(); // Often needed before clear/sendKeys
      element.clear();
      element.sendKeys(text);
      LogUtils.info("[MobileUI] Set text completed for: " + target);
   }

   private static void clear(Object target, int timeout, Supplier<WebElement> visible) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Clearing text on element: " + target + " with timeout " + timeout + "s.");
      WebElement element = visible.get();
      element.click();
      element.clear();
      LogUtils.info("[MobileUI] Clear text completed for: " + target);
   }

   private static String readText(Object target, int timeout, Supplier<WebElement> visible) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Getting text from element: " + target + " with timeout " + timeout + "s.");
      String text = visible.get().getText();
      LogUtils.info("[MobileUI] Retrieved text: '" + text + "'");
      AllureManager.saveTextLog("➡️ TEXT: " + text);
      return text;
   }

   private static String readAttribute(Object target, String attribute, int timeout, Supplier<WebElement> visible) {
      sleep(STEP_ACTION_TIMEOUT);
      LogUtils.info("[MobileUI] Getting attribute '" + attribute + "' from element: " + target + " with timeout " + timeout + "s.");
      String value = visible.get().getAttribute(attribute);
      LogUtils.info("[MobileUI] Retrieved attribute value: '" + value + "'");
      return value;
   }

   private static void screenshotIfEnabled() {
      if (ConfigData.SCREENSHOT_ALL_STEP.equalsIgnoreCase("true")) {
         AllureManager.saveScreenshotPNG();
      }
   }

   // ===================== Check trạng thái (không ném lỗi, trả về true/false) =====================

   public static boolean isElementPresentAndDisplayed(WebElement element) {
      return check("present and displayed", element, () -> element != null && element.isDisplayed());
   }

   public static boolean isElementPresentAndDisplayed(By locator) {
      return check("present and displayed", locator, () -> getDriver().findElement(locator).isDisplayed());
   }

   public static boolean isElementEnabled(WebElement element) {
      return check("enabled", element, () -> element != null && element.isEnabled());
   }

   public static boolean isElementEnabled(By locator) {
      // Chờ element hiển thị trước khi kiểm tra
      return check("enabled", locator, () -> waitForElementVisible(locator).isEnabled());
   }

   public static boolean isElementSelected(WebElement element) {
      return check("selected", element, () -> element != null && element.isSelected());
   }

   public static boolean isElementSelected(By locator) {
      // Chờ element hiển thị trước khi kiểm tra
      return check("selected", locator, () -> waitForElementVisible(locator).isSelected());
   }

   private static boolean check(String state, Object target, Supplier<Boolean> condition) {
      LogUtils.info("[MobileUI] Checking if element is " + state + ": " + target);
      try {
         boolean result = condition.get();
         LogUtils.info("[MobileUI] Element " + state + " check result: " + result + " for: " + target);
         return result;
      } catch (Exception e) {
         LogUtils.info("[MobileUI] Element " + state + " check failed for: " + target + " - " + e.getMessage());
         return false;
      }
   }

   // ===================== Verify (Assert, dừng test nếu sai) =====================

   public static void verifyElementPresentAndDisplayed(WebElement element, String message) {
      LogUtils.info("[MobileUI] Verifying element is present and displayed: " + element + ". Message if failed: " + message);
      Assert.assertTrue(isElementPresentAndDisplayed(element), message);
   }

   public static void verifyElementPresentAndDisplayed(By locator, String message) {
      LogUtils.info("[MobileUI] Verifying element is present and displayed: " + locator + ". Message if failed: " + message);
      Assert.assertTrue(isElementPresentAndDisplayed(locator), message);
   }

   public static void verifyElementEnabled(WebElement element, String message) {
      LogUtils.info("[MobileUI] Verifying element is enabled: " + element + ". Message if failed: " + message);
      Assert.assertTrue(isElementEnabled(element), message);
   }

   public static void verifyElementEnabled(By locator, String message) {
      LogUtils.info("[MobileUI] Verifying element is enabled: " + locator + ". Message if failed: " + message);
      Assert.assertTrue(isElementEnabled(locator), message);
   }

   public static void verifyElementSelected(WebElement element, String message) {
      LogUtils.info("[MobileUI] Verifying element is selected: " + element + ". Message if failed: " + message);
      Assert.assertTrue(isElementSelected(element), message);
   }

   public static void verifyElementSelected(By locator, String message) {
      LogUtils.info("[MobileUI] Verifying element is selected: " + locator + ". Message if failed: " + message);
      Assert.assertTrue(isElementSelected(locator), message);
   }

   public static void verifyElementText(WebElement element, String expectedText, String message) {
      LogUtils.info("[MobileUI] Verifying text of element: " + element + " equals '" + expectedText + "'. Message if failed: " + message);
      Assert.assertEquals(getElementText(element), expectedText, message);
   }

   public static void verifyElementText(By locator, String expectedText, String message) {
      LogUtils.info("[MobileUI] Verifying text of element: " + locator + " equals '" + expectedText + "'. Message if failed: " + message);
      Assert.assertEquals(getElementText(locator), expectedText, message);
   }

   public static void verifyElementAttribute(WebElement element, String attribute, String expectedValue, String message) {
      LogUtils.info("[MobileUI] Verifying attribute '" + attribute + "' of element: " + element + " equals '" + expectedValue + "'. Message if failed: " + message);
      Assert.assertEquals(getElementAttribute(element, attribute), expectedValue, message);
   }

   public static void verifyElementAttribute(By locator, String attribute, String expectedValue, String message) {
      LogUtils.info("[MobileUI] Verifying attribute '" + attribute + "' of element: " + locator + " equals '" + expectedValue + "'. Message if failed: " + message);
      Assert.assertEquals(getElementAttribute(locator, attribute), expectedValue, message);
   }

   public static void assertTrueCondition(boolean condition, String message) {
      LogUtils.info("[MobileUI] Asserting condition: " + condition + ". Message if failed: " + message);
      Assert.assertTrue(condition, message);
      LogUtils.info("[MobileUI] Assertion passed for condition: " + condition);
   }

   // ===================== Wait =====================

   public static WebElement waitForElementToBeClickable(By locator, int timeout) {
      return waitUntil(ExpectedConditions.elementToBeClickable(locator), timeout, "element to be clickable: " + locator);
   }

   public static WebElement waitForElementToBeClickable(By locator) {
      return waitForElementToBeClickable(locator, DEFAULT_TIMEOUT);
   }

   public static WebElement waitForElementToBeClickable(WebElement element, int timeout) {
      return waitUntil(ExpectedConditions.elementToBeClickable(element), timeout, "element to be clickable: " + element);
   }

   public static WebElement waitForElementToBeClickable(WebElement element) {
      return waitForElementToBeClickable(element, DEFAULT_TIMEOUT);
   }

   public static WebElement waitForElementVisible(By locator, int timeout) {
      return waitUntil(ExpectedConditions.visibilityOfElementLocated(locator), timeout, "element to be visible: " + locator);
   }

   public static WebElement waitForElementVisible(By locator) {
      return waitForElementVisible(locator, DEFAULT_TIMEOUT);
   }

   public static WebElement waitForElementVisible(WebElement element, int timeout) {
      return waitUntil(ExpectedConditions.visibilityOf(element), timeout, "element to be visible: " + element);
   }

   public static WebElement waitForElementVisible(WebElement element) {
      return waitForElementVisible(element, DEFAULT_TIMEOUT);
   }

   public static boolean waitForElementInvisible(By locator, int timeout) {
      return waitUntil(ExpectedConditions.invisibilityOfElementLocated(locator), timeout, "element to be invisible: " + locator);
   }

   public static boolean waitForElementInvisible(By locator) {
      return waitForElementInvisible(locator, DEFAULT_TIMEOUT);
   }

   public static boolean waitForElementInvisible(WebElement element, int timeout) {
      return waitUntil(ExpectedConditions.invisibilityOf(element), timeout, "element to be invisible: " + element);
   }

   public static boolean waitForElementInvisible(WebElement element) {
      return waitForElementInvisible(element, DEFAULT_TIMEOUT);
   }

   public static WebElement waitForElementPresent(By locator, int timeout) {
      return waitUntil(ExpectedConditions.presenceOfElementLocated(locator), timeout, "element to be present: " + locator);
   }

   public static WebElement waitForElementPresent(By locator) {
      return waitForElementPresent(locator, DEFAULT_TIMEOUT);
   }

   public static boolean waitForTextToBePresent(By locator, String text, int timeout) {
      return waitUntil(ExpectedConditions.textToBePresentInElementLocated(locator, text), timeout, "text '" + text + "' to be present in element: " + locator);
   }

   public static boolean waitForTextToBePresent(By locator, String text) {
      return waitForTextToBePresent(locator, text, DEFAULT_TIMEOUT);
   }

   public static boolean waitForTextToBePresent(WebElement element, String text, int timeout) {
      return waitUntil(ExpectedConditions.textToBePresentInElement(element, text), timeout, "text '" + text + "' to be present in element: " + element);
   }

   public static boolean waitForTextToBePresent(WebElement element, String text) {
      return waitForTextToBePresent(element, text, DEFAULT_TIMEOUT);
   }

   public static boolean waitForAttributeToBe(By locator, String attribute, String value, int timeout) {
      return waitUntil(ExpectedConditions.attributeToBe(locator, attribute, value), timeout, "attribute '" + attribute + "' to be '" + value + "' in element: " + locator);
   }

   public static boolean waitForAttributeToBe(By locator, String attribute, String value) {
      return waitForAttributeToBe(locator, attribute, value, DEFAULT_TIMEOUT);
   }

   public static boolean waitForAttributeToBe(WebElement element, String attribute, String value, int timeout) {
      return waitUntil(ExpectedConditions.attributeToBe(element, attribute, value), timeout, "attribute '" + attribute + "' to be '" + value + "' in element: " + element);
   }

   public static boolean waitForAttributeToBe(WebElement element, String attribute, String value) {
      return waitForAttributeToBe(element, attribute, value, DEFAULT_TIMEOUT);
   }

   public static List<WebElement> waitForNumberOfElements(By locator, int expectedCount, int timeout) {
      return waitUntil(ExpectedConditions.numberOfElementsToBe(locator, expectedCount), timeout, "number of elements to be " + expectedCount + " for locator: " + locator);
   }

   public static List<WebElement> waitForNumberOfElements(By locator, int expectedCount) {
      return waitForNumberOfElements(locator, expectedCount, DEFAULT_TIMEOUT);
   }

   public static boolean waitForUrlContains(String text, int timeout) {
      return waitUntil(ExpectedConditions.urlContains(text), timeout, "URL to contain: '" + text + "'");
   }

   public static boolean waitForUrlContains(String text) {
      return waitForUrlContains(text, DEFAULT_TIMEOUT);
   }

   public static boolean waitForNumberOfWindows(int expectedWindows, int timeout) {
      return waitUntil(ExpectedConditions.numberOfWindowsToBe(expectedWindows), timeout, "number of windows to be: " + expectedWindows);
   }

   public static boolean waitForNumberOfWindows(int expectedWindows) {
      return waitForNumberOfWindows(expectedWindows, DEFAULT_TIMEOUT);
   }

   private static <T> T waitUntil(ExpectedCondition<T> condition, int timeout, String description) {
      LogUtils.info("[MobileUI] Waiting up to " + timeout + "s for " + description);
      return new WebDriverWait(getDriver(), Duration.ofSeconds(timeout)).until(condition);
   }
}
