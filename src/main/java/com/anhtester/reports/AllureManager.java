package com.anhtester.reports;

import com.anhtester.drivers.DriverManager;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;

public final class AllureManager {

   private AllureManager() {
   }

   //Text attachments for Allure
   @Attachment(value = "{0}", type = "text/plain")
   public static String saveTextLog(String message) {
      return message;
   }

   //Screenshot attachments for Allure
   @Attachment(value = "Page_Screenshot", type = "image/png")
   public static byte[] saveScreenshotPNG() {
      return DriverManager.getDriver().getScreenshotAs(OutputType.BYTES);
   }

   @Attachment(value = "{0}", type = "image/png")
   public static byte[] saveScreenshotPNG(String screenshotName) {
      return DriverManager.getDriver().getScreenshotAs(OutputType.BYTES);
   }
}