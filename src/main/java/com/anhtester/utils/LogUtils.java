package com.anhtester.utils;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Ghi log qua Log4j2, đồng thời gom log của test đang chạy (theo thread) để đính kèm vào Allure report.
 */
public final class LogUtils {
    //Initialize Log4j instance
    private static final Logger logger = LogManager.getLogger(LogUtils.class);

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    // Log của test case hiện tại trên thread này (mỗi device chạy song song một thread)
    private static final ThreadLocal<StringBuilder> TEST_LOG = ThreadLocal.withInitial(StringBuilder::new);

    private LogUtils() {
    }

    //Info Level Logs
    public static void info(String message) {
        log(Level.INFO, message);
    }

    public static void info(Object object) {
        log(Level.INFO, object);
    }

    //Warn Level Logs
    public static void warn(String message) {
        log(Level.WARN, message);
    }

    public static void warn(Object object) {
        log(Level.WARN, object);
    }

    //Error Level Logs
    public static void error(String message) {
        log(Level.ERROR, message);
    }

    public static void error(Object object) {
        log(Level.ERROR, object);
    }

    //Fatal Level Logs
    public static void fatal(String message) {
        log(Level.FATAL, message);
    }

    //Debug Level Logs
    public static void debug(String message) {
        log(Level.DEBUG, message);
    }

    public static void debug(Object object) {
        log(Level.DEBUG, object);
    }

    /**
     * Log đã gom của test hiện tại (dùng để đính kèm vào Allure report).
     */
    public static String getTestLog() {
        return TEST_LOG.get().toString();
    }

    /**
     * Xoá log đã gom, gọi khi bắt đầu một test case mới.
     */
    public static void clearTestLog() {
        TEST_LOG.get().setLength(0);
    }

    private static void log(Level level, Object message) {
        logger.log(level, message);
        if (level.isMoreSpecificThan(Level.INFO)) {
            TEST_LOG.get()
                    .append(LocalTime.now().format(TIME_FORMAT))
                    .append(' ').append(String.format("%-5s", level.name()))
                    .append(' ').append(message)
                    .append(System.lineSeparator());
        }
    }
}
