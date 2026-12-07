package com.anhtester.utils;

import com.anhtester.helpers.SystemHelpers;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * Quản lý tài khoản test được tạo mới bởi RegisterTest.
 * <p>
 * Sau khi đăng ký thành công, tài khoản được lưu vào file:
 * src/test/resources/configs/account.properties
 * Các test case sau (LoginTest...) đọc lại tài khoản từ file này.
 */
public final class AccountManager {

   public static final String ACCOUNT_FILE = "src/test/resources/configs/account.properties";

   private static final String KEY_NAME = "ACCOUNT_NAME";
   private static final String KEY_EMAIL = "ACCOUNT_EMAIL";
   private static final String KEY_PASSWORD = "ACCOUNT_PASSWORD";
   private static final String KEY_CREATED_AT = "ACCOUNT_CREATED_AT";

   private AccountManager() {
   }

   /**
    * Sinh dữ liệu tài khoản mới (email duy nhất theo thời gian).
    */
   public static Account generateNewAccount() {
      String suffix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
      return new Account("Appium Four " + suffix, "appium4_" + suffix + "@auto.test", "Demo@123");
   }

   public static synchronized void save(Account account) {
      Properties properties = new Properties();
      properties.setProperty(KEY_NAME, account.name());
      properties.setProperty(KEY_EMAIL, account.email());
      properties.setProperty(KEY_PASSWORD, account.password());
      properties.setProperty(KEY_CREATED_AT, LocalDateTime.now().toString());

      Path path = filePath();
      try {
         Files.createDirectories(path.getParent());
         try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(path.toFile()), StandardCharsets.UTF_8)) {
            properties.store(writer, "Tài khoản test tạo tự động bởi RegisterTest - không cần sửa tay");
         }
         LogUtils.info("Đã lưu tài khoản test vào " + ACCOUNT_FILE + ": " + account.email());
      } catch (IOException e) {
         throw new RuntimeException("Không thể ghi file " + ACCOUNT_FILE, e);
      }
   }

   public static synchronized boolean exists() {
      Account account = loadOrNull();
      return account != null;
   }

   public static synchronized Account load() {
      Account account = loadOrNull();
      if (account == null) {
         throw new IllegalStateException("Chưa có tài khoản trong " + ACCOUNT_FILE + ". Hãy chạy RegisterTest.testRegisterSuccess trước.");
      }
      return account;
   }

   private static Account loadOrNull() {
      Path path = filePath();
      if (!Files.exists(path)) {
         return null;
      }
      Properties properties = new Properties();
      try (InputStreamReader reader = new InputStreamReader(new FileInputStream(path.toFile()), StandardCharsets.UTF_8)) {
         properties.load(reader);
      } catch (IOException e) {
         throw new RuntimeException("Không thể đọc file " + ACCOUNT_FILE, e);
      }
      String email = properties.getProperty(KEY_EMAIL, "").trim();
      String password = properties.getProperty(KEY_PASSWORD, "").trim();
      if (email.isEmpty() || password.isEmpty()) {
         return null;
      }
      return new Account(properties.getProperty(KEY_NAME, "").trim(), email, password);
   }

   private static Path filePath() {
      return Paths.get(SystemHelpers.getCurrentDir(), ACCOUNT_FILE);
   }

   public record Account(String name, String email, String password) {
   }
}
