package com.anhtester.common;

import com.anhtester.constants.ConfigData;
import com.anhtester.drivers.DriverManager;
import com.anhtester.helpers.SystemHelpers;
import com.anhtester.listeners.TestListener;
import com.anhtester.utils.LogUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import io.qameta.allure.Step;
import org.openqa.selenium.MutableCapabilities;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BaseTest cho Appium 4.x + java-client 11.x
 * <p>
 * - Appium server LOCAL được khởi động 1 lần cho mỗi thẻ &lt;test&gt; trong suite (@BeforeTest)
 * - Mỗi test method tạo 1 session mới (@BeforeMethod) với capability đọc từ device.json
 */
@Listeners({TestListener.class})
public class BaseTest {

   // static + key theo port: @BeforeTest/@AfterTest có thể chạy trên instance khác nhau
   // của các class test (cùng kế thừa BaseTest) trong một thẻ <test>
   private static final Map<String, AppiumDriverLocalService> SERVICES = new ConcurrentHashMap<>();

   // Service được giữ trong SERVICES và dừng ở @AfterTest, không đóng trong method này
   @SuppressWarnings("resource")
   @BeforeTest(alwaysRun = true)
   @Parameters({"host", "port"})
   public void startAppiumServer(@Optional("127.0.0.1") String host, @Optional("4723") String port) {
      if (!ConfigData.APPIUM_DRIVER_LOCAL_SERVICE.trim().equalsIgnoreCase("true")) {
         LogUtils.warn("Dùng Appium server từ xa hoặc đã bật sẵn tại " + host + ":" + port);
         return;
      }

      //Kill process đang chiếm port
      SystemHelpers.killProcessOnPort(port);

      AppiumServiceBuilder builder = new AppiumServiceBuilder();
      builder.withIPAddress(host);
      builder.usingPort(Integer.parseInt(port));
      // Appium 4 mặc định log level là "info" (Appium 3 là "debug")
      builder.withArgument(GeneralServerFlag.LOG_LEVEL, "info");
      builder.withTimeout(Duration.ofSeconds(Integer.parseInt(ConfigData.TIMEOUT_SERVICE)));

      AppiumDriverLocalService service = AppiumDriverLocalService.buildService(builder);
      service.start();
      SERVICES.put(port, service);

      if (service.isRunning()) {
         LogUtils.info("##### Appium server started on " + host + ":" + port);
      } else {
         LogUtils.error("Failed to start Appium server on LOCAL.");
      }
   }

   /**
    * Khởi tạo AppiumDriver cho luồng hiện tại.
    *
    * @param platformName Tên platform (Android/iOS)
    * @param deviceName   Tên thiết bị khai báo trong device.json
    * @param udid         UDID thiết bị (ưu tiên giá trị trong suite, nếu không có thì đọc device.json)
    * @param host         Host của Appium server
    * @param port         Port của Appium server
    * @param wdaLocalPort Port WDA (iOS parallel)
    * @param systemPort   Port System (Android parallel)
    */
   @Step("Set up Appium driver for {0} on {1}")
   @BeforeMethod(alwaysRun = true)
   @Parameters({"platformName", "deviceName", "udid", "host", "port", "wdaLocalPort", "systemPort"})
   public void setUpDriver(String platformName, String deviceName, @Optional String udid, @Optional("127.0.0.1") String host, @Optional("4723") String port, @Optional String wdaLocalPort, @Optional String systemPort) {
      // Bắt đầu gom log mới cho test case này (đính kèm vào Allure ở AllureListener)
      LogUtils.clearTestLog();
      AppiumDriver driver;

      try {
         if (platformName.equalsIgnoreCase("Android")) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName(platformName);
            options.setPlatformVersion(json(platformName, deviceName, "platformVersion"));
            options.setDeviceName(json(platformName, deviceName, "deviceName"));
            options.setAutomationName(Objects.requireNonNullElse(emptyToNull(json(platformName, deviceName, "automationName")), "UiAutomator2"));

            String udidValue = notEmpty(udid) ? udid : json(platformName, deviceName, "udid");
            if (notEmpty(udidValue)) {
               options.setUdid(udidValue);
            }

            String app = json(platformName, deviceName, "app");
            if (notEmpty(app)) {
               // Có file APK thì Appium tự đọc package/activity từ manifest
               options.setApp(app);
            }

            String appPackage = json(platformName, deviceName, "appPackage");
            if (notEmpty(appPackage)) {
               options.setAppPackage(appPackage);
            }

            String appActivity = json(platformName, deviceName, "appActivity");
            if (notEmpty(appActivity)) {
               options.setAppActivity(appActivity);
            }

            options.setNoReset(Boolean.parseBoolean(json(platformName, deviceName, "noReset")));
            options.setFullReset(Boolean.parseBoolean(json(platformName, deviceName, "fullReset")));
            options.setAutoGrantPermissions(Boolean.parseBoolean(json(platformName, deviceName, "autoGrantPermissions")));

            // Luôn khởi động lại app khi tạo session (kể cả khi noReset = true)
            setBooleanCapabilityIfPresent(options, platformName, deviceName, "forceAppLaunch");
            // Ẩn bàn phím ảo trong suốt session (tránh bàn phím che element)
            setBooleanCapabilityIfPresent(options, platformName, deviceName, "hideKeyboard");

            if (notEmpty(systemPort)) {
               options.setSystemPort(Integer.parseInt(systemPort));
            }

            driver = new AndroidDriver(serverUrl(host, port), options);
            LogUtils.info("Khởi tạo AndroidDriver cho thread: " + Thread.currentThread().getId() + " trên thiết bị: " + deviceName);

         } else if (platformName.equalsIgnoreCase("iOS")) {
            XCUITestOptions options = new XCUITestOptions();
            options.setPlatformName(platformName);
            options.setPlatformVersion(json(platformName, deviceName, "platformVersion"));
            options.setDeviceName(json(platformName, deviceName, "deviceName"));
            options.setAutomationName(Objects.requireNonNullElse(emptyToNull(json(platformName, deviceName, "automationName")), "XCUITest"));

            String udidValue = notEmpty(udid) ? udid : json(platformName, deviceName, "udid");
            if (notEmpty(udidValue)) {
               options.setUdid(udidValue);
            }

            String app = json(platformName, deviceName, "app");
            if (notEmpty(app)) {
               // File .app (simulator) hoặc .ipa (thiết bị thật)
               options.setApp(app);
            }

            String bundleId = json(platformName, deviceName, "bundleId");
            if (notEmpty(bundleId)) {
               options.setBundleId(bundleId);
            }

            options.setNoReset(Boolean.parseBoolean(json(platformName, deviceName, "noReset")));
            options.setFullReset(Boolean.parseBoolean(json(platformName, deviceName, "fullReset")));
            // XCUITest cũng hỗ trợ forceAppLaunch. iOS không có capability hideKeyboard,
            // bàn phím được đóng trong BasePage.setText() (hideKeyboardOnIOS)
            setBooleanCapabilityIfPresent(options, platformName, deviceName, "forceAppLaunch");

            if (notEmpty(wdaLocalPort)) {
               options.setWdaLocalPort(Integer.parseInt(wdaLocalPort));
            }

            driver = new IOSDriver(serverUrl(host, port), options);
            LogUtils.info("Khởi tạo IOSDriver cho thread: " + Thread.currentThread().getId() + " trên thiết bị: " + deviceName);

         } else {
            throw new IllegalArgumentException("Platform không hợp lệ: " + platformName);
         }

         DriverManager.setDriver(driver);

      } catch (Exception e) {
         LogUtils.error("❌ Lỗi khi khởi tạo driver trên device " + deviceName + ": " + e.getMessage());
         throw new RuntimeException("❌ Không thể khởi tạo Appium driver", e);
      }
   }

   @AfterMethod(alwaysRun = true)
   @Step("Close app")
   public void tearDownDriver() {
      if (DriverManager.getDriver() != null) {
         DriverManager.quitDriver();
         LogUtils.info("##### Driver quit and removed.");
      }
   }

   @SuppressWarnings("resource") // service.stop() giải phóng tài nguyên của AppiumDriverLocalService
   @AfterTest(alwaysRun = true)
   @Parameters({"port"})
   @Step("Stop Appium server")
   public void stopAppiumServer(@Optional("4723") String port) {
      AppiumDriverLocalService service = SERVICES.remove(port);
      if (service != null && service.isRunning()) {
         service.stop();
         LogUtils.info("##### Appium server stopped on port " + port);
      }
   }

   private static URL serverUrl(String host, String port) throws MalformedURLException {
      return URI.create("http://" + host + ":" + port).toURL();
   }

   private static String json(String platformName, String deviceName, String key) {
      return ConfigData.getValueJsonConfig(platformName, deviceName, key);
   }

   private static boolean notEmpty(String value) {
      return value != null && !value.trim().isEmpty();
   }

   private static String emptyToNull(String value) {
      return notEmpty(value) ? value : null;
   }

   private static void setBooleanCapabilityIfPresent(MutableCapabilities options, String platformName, String deviceName, String key) {
      String value = json(platformName, deviceName, key);
      if (notEmpty(value)) {
         options.setCapability("appium:" + key, Boolean.parseBoolean(value));
      }
   }
}
