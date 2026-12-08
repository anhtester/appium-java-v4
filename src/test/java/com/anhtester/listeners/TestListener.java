package com.anhtester.listeners;

import com.anhtester.constants.ConfigData;
import com.anhtester.helpers.CaptureHelpers;
import com.anhtester.utils.LogUtils;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Log trạng thái test, bắt đầu quay video và lưu ảnh chụp màn hình ra exports/screenshots (bật/tắt trong config.properties).
 * <p>
 * Dừng quay video + đính kèm ảnh/video/log vào Allure nằm ở {@link AllureListener}
 * (phải chạy trước khi Allure đóng test case, TestNG không đảm bảo thứ tự giữa các listener).
 */
public class TestListener implements ITestListener {

   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

   @Override
   public void onStart(ITestContext result) {
      LogUtils.info("♻️ Setup môi trường: " + result.getStartDate());
   }

   @Override
   public void onFinish(ITestContext result) {
      LogUtils.info("🔆 Kết thúc chạy test: " + result.getEndDate());
   }

   @Override
   public void onTestStart(ITestResult result) {
      LogUtils.info("➡️ Bắt đầu chạy test case: " + result.getName());
      if (isEnabled(ConfigData.RECORD_VIDEO)) {
         CaptureHelpers.startRecording();
      }
   }

   @Override
   public void onTestSuccess(ITestResult result) {
      LogUtils.info("✅ Test case " + result.getName() + " is passed.");
      LogUtils.info("Thời gian: " + LocalDateTime.now().format(TIME_FORMAT));
      if (isEnabled(ConfigData.SCREENSHOT_PASS)) {
         CaptureHelpers.captureScreenshot(result.getName());
      }
   }

   @Override
   public void onTestFailure(ITestResult result) {
      // Nguyên nhân lỗi được AllureListener ghi vào log (dòng "Kết quả")
      LogUtils.error("❌ Test case " + result.getName() + " is failed.");
      if (isEnabled(ConfigData.SCREENSHOT_FAIL)) {
         CaptureHelpers.captureScreenshot(result.getName());
      }
   }

   @Override
   public void onTestSkipped(ITestResult result) {
      LogUtils.warn("⛔️ Test case " + result.getName() + " is skipped.");
   }

   private static boolean isEnabled(String configValue) {
      return "true".equalsIgnoreCase(configValue);
   }
}
