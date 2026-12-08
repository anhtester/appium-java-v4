package com.anhtester.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

//final -> We do not want any class to extend this class
public final class DateUtils {

    // DateTimeFormatter thread-safe, dùng chung được (SimpleDateFormat thì không)
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private DateUtils() {
    }

    /**
     * @return lấy ra ngày tháng năm hiện tại của máy theo cấu trúc mặc định
     */
    public static String getCurrentDate() {
        return new Date().toString().replace(":", "_").replace(" ", "_");
    }

    /**
     * @return lấy ra ngày tháng năm và giờ phút giây hiện tại của máy theo cấu trúc dd/MM/yyyy HH:mm:ss
     */
    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(DATE_TIME);
    }

    public static String getCurrentDateTimeCustom(String separator_Character) {
        return getCurrentDateTime()
                .replace("/", separator_Character)
                .replace(" ", separator_Character)
                .replace(":", separator_Character);
    }
}
