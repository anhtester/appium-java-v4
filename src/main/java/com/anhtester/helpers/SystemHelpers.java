package com.anhtester.helpers;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class SystemHelpers {

    private static final Pattern NONLATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("\\s");

    private SystemHelpers() {
    }

    public static String makeSlug(String input) {
        if (input == null) {
            throw new IllegalArgumentException("input không được null");
        }
        String noWhiteSpace = WHITESPACE.matcher(input).replaceAll("_");
        String normalized = Normalizer.normalize(noWhiteSpace, Normalizer.Form.NFD);
        String slug = NONLATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase(Locale.ENGLISH);
    }

    /**
     * @return Get the path to your source directory with a / at the end
     */
    public static String getCurrentDir() {
        return System.getProperty("user.dir") + File.separator;
    }

    public static boolean createFolder(String path) {
        File folder = new File(path);

        // Kiểm tra xem đã tồn tại và có phải là folder không
        if (folder.isDirectory()) {
            return false;
        }

        // Tạo folder và các thư mục cha
        boolean created = folder.mkdirs();
        System.out.println((created ? "Tạo folder thành công: " : "Tạo folder thất bại: ") + path);
        return created;
    }

    /**
     * @param str        string to be split based on condition
     * @param valueSplit the character to split the string into an array of values
     * @return array of string values after splitting
     */
    public static ArrayList<String> splitString(String str, String valueSplit) {
        return new ArrayList<>(Arrays.asList(str.split(valueSplit)));
    }

    public static boolean checkValueInListString(String expected, String[] listValues) {
        return Arrays.asList(listValues).contains(expected);
    }

    public static boolean checkValueInListString(String expected, List<String> listValues) {
        return listValues.contains(expected);
    }

    /**
     * Kill các process đang LISTEN trên port (Windows: netstat + taskkill, macOS/Linux: lsof + kill).
     */
    public static void killProcessOnPort(String port) {
        boolean windows = isWindows();
        List<String> findCommand = windows
                ? List.of("netstat", "-ano")
                : List.of("lsof", "-t", "-i", "TCP:" + port, "-sTCP:LISTEN");

        try {
            Set<String> pids = new LinkedHashSet<>();
            Process process = new ProcessBuilder(findCommand).redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] tokens = line.trim().split("\\s+");
                    if (windows) {
                        // TCP    127.0.0.1:4723    0.0.0.0:0    LISTENING    1234
                        // Foreign address kết thúc bằng ":0" = đang listen (không phụ thuộc ngôn ngữ của cột State)
                        if (tokens.length >= 5 && tokens[0].startsWith("TCP")
                                && tokens[1].endsWith(":" + port) && tokens[2].endsWith(":0")) {
                            pids.add(tokens[tokens.length - 1]);
                        }
                    } else if (tokens[0].matches("\\d+")) {
                        pids.add(tokens[0]); // lsof -t chỉ in PID
                    }
                }
            }
            process.waitFor();

            pids.remove("0");
            pids.remove(String.valueOf(ProcessHandle.current().pid()));
            if (pids.isEmpty()) {
                System.out.println("####### Không có process nào đang chiếm port " + port);
                return;
            }
            for (String pid : pids) {
                List<String> killCommand = windows
                        ? List.of("taskkill", "/F", "/PID", pid)
                        : List.of("kill", "-9", pid);
                new ProcessBuilder(killCommand).redirectErrorStream(true).start().waitFor();
                System.out.println("####### Kill process " + pid + " on port " + port + " successfully.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void startAppiumWithPlugins(String server, String port) {
        ProcessBuilder processBuilder = new ProcessBuilder(
                "appium",
                "-a", server,
                "-p", port,
                "-ka", "800",
                "--use-plugins", "appium-reporter-plugin,element-wait,gestures,device-farm,appium-dashboard",
                "-pa", "/",
                "--plugin-device-farm-platform", "android"
        );

        // Redirect error and output streams
        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();
            System.out.println("Appium server started with plugins.");

            // In log của Appium ra console (chạy nền để không chặn luồng test)
            Thread logThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            logThread.setDaemon(true);
            logThread.start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("win");
    }
}
