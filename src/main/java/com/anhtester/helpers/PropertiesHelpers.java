package com.anhtester.helpers;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Properties;

/**
 * Đọc / ghi file .properties (đường dẫn tương đối tính từ thư mục project).
 */
public final class PropertiesHelpers {

    private static final String DEFAULT_FILE = "src/test/resources/configs/config.properties";

    // Thêm tất cả file Properties cần load vào đây theo mẫu (file sau ghi đè key trùng của file trước)
    private static final List<String> FILES = List.of(
            DEFAULT_FILE
            // "src/test/resources/configs/local.properties",
            // "src/test/resources/configs/production.properties"
    );

    private static Properties properties;
    // File được set gần nhất, setValue(key, value) ghi lại vào file này
    private static String linkFile;

    private PropertiesHelpers() {
    }

    public static synchronized Properties loadAllFiles() {
        Properties merged = new Properties();
        try {
            for (String f : FILES) {
                linkFile = absolutePath(f);
                merged.putAll(read(linkFile));
            }
            properties = merged;
            return properties;
        } catch (IOException ioe) {
            return new Properties();
        }
    }

    public static synchronized void setFile(String relPropertiesFilePath) {
        linkFile = absolutePath(relPropertiesFilePath);
        try {
            properties = read(linkFile);
        } catch (IOException e) {
            properties = new Properties();
            e.printStackTrace();
        }
    }

    public static void setDefaultFile() {
        setFile(DEFAULT_FILE);
    }

    /**
     * Đọc giá trị cấu hình. Truyền -D<KEY>=<giá trị> khi chạy Maven thì ghi đè giá trị trong file,
     * VD: mvnw test -DAPPIUM_DRIVER_LOCAL_SERVICE=false (dùng Appium server đã bật sẵn).
     */
    public static synchronized String getValue(String key) {
        String override = System.getProperty(key);
        if (override != null) {
            return override;
        }
        if (properties == null) {
            setDefaultFile();
        }
        return properties.getProperty(key);
    }

    /**
     * Ghi key vào file đang được set (mặc định là config.properties).
     */
    public static synchronized void setValue(String key, String keyValue) {
        if (properties == null) {
            setDefaultFile();
        }
        properties.setProperty(key, keyValue);
        try {
            write(linkFile, properties);
            System.out.println("Set value '" + keyValue + "' to file " + linkFile);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void setValue(String filePropertiesRelativePath, String key, String keyValue) {
        String path = absolutePath(filePropertiesRelativePath);
        try {
            Properties fileProperties = read(path);
            fileProperties.setProperty(key, keyValue);
            write(path, fileProperties);
            System.out.println("Set value '" + keyValue + "' to file " + filePropertiesRelativePath);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void removeKey(String filePropertiesRelativePath, String key) {
        String path = absolutePath(filePropertiesRelativePath);
        try {
            Properties fileProperties = read(path);
            if (fileProperties.remove(key) != null) {
                System.out.println("🔑 Đã xoá key: " + key);
            } else {
                System.out.println("⚠️ Key không tồn tại: " + key);
            }
            write(path, fileProperties);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String absolutePath(String relativePath) {
        return SystemHelpers.getCurrentDir() + relativePath;
    }

    private static Properties read(String path) throws IOException {
        Properties result = new Properties();
        try (InputStream in = new FileInputStream(path)) {
            result.load(in);
        }
        return result;
    }

    private static void write(String path, Properties props) throws IOException {
        try (OutputStream out = new FileOutputStream(path)) {
            props.store(out, null);
        }
    }
}
