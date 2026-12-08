package com.anhtester.listeners;

import com.anhtester.drivers.DriverManager;
import com.anhtester.helpers.CaptureHelpers;
import com.anhtester.utils.LogUtils;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Allure;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;
import org.openqa.selenium.OutputType;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Đính kèm vào Allure report khi test kết thúc (trước khi Allure đóng test case):
 * <ul>
 *    <li>Ảnh chụp màn hình cuối: pass và fail/broken</li>
 *    <li>Video quay màn hình (RECORD_VIDEO = true): chỉ khi fail/broken, file video vẫn lưu ở exports/videos cho mọi test</li>
 *    <li>Log của test case (LogUtils): mọi trạng thái</li>
 * </ul>
 * Đăng ký qua src/main/resources/META-INF/services/io.qameta.allure.listener.TestLifecycleListener.
 */
public class AllureListener implements TestLifecycleListener {

    @Override
    public void beforeTestStop(TestResult result) {
        Status status = result.getStatus();
        boolean failed = status == Status.FAILED || status == Status.BROKEN;
        AppiumDriver driver = DriverManager.getDriver();

        if (driver != null) {
            if (failed || status == Status.PASSED) {
                attachScreenshot(driver, result.getName() + (failed ? "_Failed_Screenshot" : "_Passed_Screenshot"));
            }
            Path video = CaptureHelpers.stopRecordingForTest(result.getName());
            if (failed && video != null) {
                attachVideo(video, result.getName() + "_Video");
            }
        }

        logResult(status, result.getStatusDetails() == null ? null : result.getStatusDetails().getMessage());
        String log = LogUtils.getTestLog();
        if (!log.isEmpty()) {
            Allure.addAttachment("Log", "text/plain", log, ".log");
        }
        LogUtils.clearTestLog();
    }

    /**
     * Ghi dòng kết quả cuối vào log (kèm nguyên nhân lỗi nếu fail) để file Log trong report đầy đủ.
     */
    private static void logResult(Status status, String message) {
        String detail = message == null || message.isBlank() ? "" : " - " + message;
        if (status == Status.FAILED || status == Status.BROKEN) {
            LogUtils.error("❌ Kết quả: " + status + detail);
        } else if (status == Status.PASSED) {
            LogUtils.info("✅ Kết quả: " + status);
        } else {
            LogUtils.warn("⛔ Kết quả: " + status + detail);
        }
    }

    private static void attachScreenshot(AppiumDriver driver, String name) {
        try {
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)), ".png");
        } catch (Exception e) {
            // Session có thể đã chết khi test lỗi, không để việc chụp ảnh làm hỏng report
            System.err.println("Không chụp được ảnh cho Allure: " + e.getMessage());
        }
    }

    private static void attachVideo(Path video, String name) {
        try (InputStream in = Files.newInputStream(video)) {
            Allure.addAttachment(name, "video/mp4", in, ".mp4");
        } catch (Exception e) {
            System.err.println("Không đính kèm được video vào Allure: " + e.getMessage());
        }
    }
}
