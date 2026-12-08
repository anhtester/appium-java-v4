package com.anhtester.drivers;

import io.appium.java_client.AppiumDriver;

/**
 * Giữ AppiumDriver riêng cho từng thread (chạy song song nhiều device).
 */
public final class DriverManager {
    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void setDriver(AppiumDriver driverInstance) {
        DRIVER.set(driverInstance);
    }

    public static AppiumDriver getDriver() {
        return DRIVER.get();
    }

    public static void closeDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver != null) {
            driver.close();
        }
    }

    public static void quitDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                // Luôn gỡ driver khỏi thread kể cả khi quit lỗi (session đã chết)
                DRIVER.remove();
            }
        }
    }
}
