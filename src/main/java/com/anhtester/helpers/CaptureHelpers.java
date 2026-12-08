package com.anhtester.helpers;

import com.anhtester.constants.ConfigData;
import com.anhtester.drivers.DriverManager;
import com.anhtester.keywords.MobileUI;
import com.anhtester.utils.DateUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.IOSStartScreenRecordingOptions;
import io.appium.java_client.screenrecording.CanRecordScreen;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.OutputType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Base64;

public final class CaptureHelpers {

   private CaptureHelpers() {
   }

   /**
    * Chụp ảnh màn hình và lưu vào ConfigData.SCREENSHOT_PATH.
    *
    * @param fileName Tên file ảnh (sẽ được thêm thread id + thời gian, đuôi .png).
    */
   public static void captureScreenshot(String fileName) {
      AppiumDriver driver = DriverManager.getDriver();
      if (driver == null) {
         System.err.println("Không chụp được ảnh màn hình: driver chưa được khởi tạo.");
         return;
      }
      try {
         File srcFile = driver.getScreenshotAs(OutputType.FILE);

         String folder = SystemHelpers.getCurrentDir() + ConfigData.SCREENSHOT_PATH;
         SystemHelpers.createFolder(folder);
         Path targetPath = Path.of(folder + fileName + "_" + Thread.currentThread().getId() + "_" + SystemHelpers.makeSlug(DateUtils.getCurrentDateTime()) + ".png");

         // Sao chép file từ nguồn sang đích, thay thế file nếu đã tồn tại
         Files.copy(srcFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
         System.out.println("Chụp ảnh màn hình thành công, lưu tại: " + targetPath.toAbsolutePath());
      } catch (IOException e) {
         System.err.println("Lỗi trong quá trình lưu file ảnh: " + e.getMessage());
      } catch (Exception e) {
         System.err.println("Lỗi trong quá trình chụp ảnh màn hình: " + e.getMessage());
      }
   }

   // Bắt đầu ghi video
   public static void startRecording() {
      AppiumDriver driver = DriverManager.getDriver();
      if (driver instanceof AndroidDriver androidDriver) {
         androidDriver.startRecordingScreen(
                 new AndroidStartScreenRecordingOptions()
                         .withBitRate(4000000)
                         .withVideoSize("1080x2400")
                         .withTimeLimit(Duration.ofMinutes(10)));
      } else if (driver instanceof IOSDriver iosDriver) {
         // Delay giúp simulator ổn định UI trước khi startRecording
         MobileUI.sleep(2);
         iosDriver.startRecordingScreen(
                 new IOSStartScreenRecordingOptions()
                         .withVideoQuality(IOSStartScreenRecordingOptions.VideoQuality.HIGH)
                         .withTimeLimit(Duration.ofMinutes(10)));
      } else {
         return;
      }
      System.out.println("Bắt đầu ghi video cho " + driver.getCapabilities().getCapability("deviceName"));
   }

   /**
    * Dừng ghi video và lưu vào file chỉ định.
    *
    * @return đường dẫn file video, hoặc null nếu không có video (driver null, chưa quay, lỗi).
    */
   public static Path stopRecording(String videoFileName) {
      if (!(DriverManager.getDriver() instanceof CanRecordScreen recorder)) {
         return null;
      }
      try {
         String base64Video = recorder.stopRecordingScreen();
         if (base64Video == null || base64Video.isEmpty()) {
            System.out.println("⚠️ Không có dữ liệu video để lưu.");
            return null;
         }

         byte[] videoBytes = Base64.getDecoder().decode(base64Video);
         Path videoFile = Files.write(Path.of(videoFileName), videoBytes);
         System.out.println("Video được lưu tại: " + videoFile.toAbsolutePath() + " (Size: " + videoBytes.length + " bytes)");
         return videoFile;
      } catch (Exception e) {
         System.err.println("Lỗi khi dừng ghi video: " + e.getMessage());
         return null;
      }
   }

   /**
    * Dừng ghi video của test case và lưu vào RECORD_VIDEO_PATH/&lt;platform&gt;/&lt;device&gt;/recording_&lt;test&gt;_...mp4.
    *
    * @return đường dẫn file video, hoặc null nếu tắt RECORD_VIDEO / driver null / không có video.
    */
   public static Path stopRecordingForTest(String testName) {
      AppiumDriver driver = DriverManager.getDriver();
      if (!"true".equalsIgnoreCase(ConfigData.RECORD_VIDEO) || driver == null) {
         return null;
      }
      Capabilities caps = driver.getCapabilities();
      String folder = SystemHelpers.getCurrentDir() + ConfigData.RECORD_VIDEO_PATH
              + File.separator + slug(caps.getCapability("platformName"))
              + File.separator + slug(caps.getCapability("deviceName"));
      SystemHelpers.createFolder(folder);
      String videoFileName = folder + File.separator + "recording_" + testName + "_"
              + Thread.currentThread().getId() + "_" + SystemHelpers.makeSlug(DateUtils.getCurrentDateTime()) + ".mp4";

      // Chờ thêm để video ghi được trạng thái cuối của màn hình
      MobileUI.sleep(2);
      return stopRecording(videoFileName);
   }

   private static String slug(Object capability) {
      return SystemHelpers.makeSlug(capability == null ? "unknown" : capability.toString());
   }
}
