package com.anhtester.helpers;

import com.anhtester.constants.ConfigData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Đọc / ghi file JSON (test data). Hàm không có hậu tố _FilePath dùng file mặc định ConfigData.JSON_DATA_FILE_PATH.
 */
public final class JsonHelpers {

    // ObjectMapper và Gson đều thread-safe, dùng chung một instance
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Gson GSON = new Gson();

    private JsonHelpers() {
    }

    // ===================== Đọc giá trị =====================

    // Get value from JSON file with multiple keys
    public static String getValueJsonObject(String... keys) {
        return getValueJsonObject_FilePath(ConfigData.JSON_DATA_FILE_PATH, keys);
    }

    // Get value from JSON file in new file path with multiple keys
    public static String getValueJsonObject_FilePath(String filePath, String... keys) {
        try {
            String value = path(OBJECT_MAPPER.readTree(new File(filePath)), keys).asText();
            System.out.println("Value: " + value);
            return value;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get value from JSON array
    public static String getValueJsonArray(int itemIndex, String... keys) {
        return getValueJsonArray_FilePath(ConfigData.JSON_DATA_FILE_PATH, itemIndex, keys);
    }

    // Get value from JSON array in new file path
    public static String getValueJsonArray_FilePath(String filePath, int itemIndex, String... keys) {
        try {
            // Lấy item tại index từ mảng gốc
            JsonNode itemNode = OBJECT_MAPPER.readTree(new File(filePath)).get(itemIndex);
            if (itemNode == null || !itemNode.isObject()) {
                throw new IllegalArgumentException("Item index không hợp lệ hoặc không phải object.");
            }
            String value = path(itemNode, keys).asText();
            System.out.println("Value: " + value);
            return value;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ===================== Cập nhật JSON object =====================

    public static void updateValueJsonObject(String keyName, Number value) {
        updateValueJsonObject_FilePath(ConfigData.JSON_DATA_FILE_PATH, keyName, value);
    }

    public static void updateValueJsonObject(String keyName, String value) {
        JsonObject jsonObject = readJsonObject(ConfigData.JSON_DATA_FILE_PATH);
        System.out.println(jsonObject.has(keyName) ? "🔁 Update key: '" + keyName + "'" : "➕ Add new key: '" + keyName + "'");
        jsonObject.addProperty(keyName, value);
        writeJson(ConfigData.JSON_DATA_FILE_PATH, jsonObject);
    }

    public static void updateValueJsonObject(String parentKey, String keyName, Number value) {
        updateValueJsonObject_FilePath(ConfigData.JSON_DATA_FILE_PATH, parentKey, keyName, value);
    }

    public static void updateValueJsonObject(String parentKey, String keyName, String value) {
        updateValueJsonObject_FilePath(ConfigData.JSON_DATA_FILE_PATH, parentKey, keyName, value);
    }

    public static void updateValueJsonObject_FilePath(String filePath, String keyName, String value) {
        JsonObject jsonObject = readJsonObject(filePath);
        jsonObject.addProperty(keyName, value);
        writeJson(filePath, jsonObject);
    }

    public static void updateValueJsonObject_FilePath(String filePath, String keyName, Number value) {
        JsonObject jsonObject = readJsonObject(filePath);
        jsonObject.addProperty(keyName, value);
        writeJson(filePath, jsonObject);
    }

    public static void updateValueJsonObject_FilePath(String filePath, String parentKey, String keyName, String value) {
        JsonObject jsonObject = readJsonObject(filePath);
        childObject(jsonObject, parentKey).addProperty(keyName, value);
        writeJson(filePath, jsonObject);
    }

    public static void updateValueJsonObject_FilePath(String filePath, String parentKey, String keyName, Number value) {
        JsonObject jsonObject = readJsonObject(filePath);
        childObject(jsonObject, parentKey).addProperty(keyName, value);
        writeJson(filePath, jsonObject);
    }

    // ===================== Cập nhật JSON array =====================

    public static void updateValueJsonArray(String value, int index, String... keys) {
        updateValueJsonArray_FilePath(ConfigData.JSON_DATA_FILE_PATH, value, index, keys);
    }

    public static void updateValueJsonArray_FilePath(String filePath, String value, int index, String... keys) {
        if (keys == null || keys.length == 0) {
            throw new IllegalArgumentException("Phải cung cấp ít nhất một Key");
        }

        JsonArray jsonArray;
        try (Reader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            jsonArray = GSON.fromJson(reader, JsonArray.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (index < 0 || index >= jsonArray.size()) {
            throw new IndexOutOfBoundsException("Tham số index nằm ngoài giới hạn.");
        }

        // Duyệt từ key[0] đến key[n-2], tạo JsonObject nếu chưa có, rồi gán giá trị cho key cuối
        JsonObject current = jsonArray.get(index).getAsJsonObject();
        for (int i = 0; i < keys.length - 1; i++) {
            current = childObject(current, keys[i]);
        }
        current.addProperty(keys[keys.length - 1], value);

        writeJson(filePath, jsonArray);
        System.out.println("✅ Updated index " + index + ": " + String.join(" → ", keys) + " = " + value);
    }

    // ===================== Helpers =====================

    private static JsonNode path(JsonNode node, String... keys) {
        for (String key : keys) {
            node = node.path(key);
        }
        return node;
    }

    /**
     * Trả về object con theo key, tạo mới nếu chưa có hoặc không phải object.
     */
    private static JsonObject childObject(JsonObject parent, String key) {
        if (!parent.has(key) || !parent.get(key).isJsonObject()) {
            parent.add(key, new JsonObject());
        }
        return parent.getAsJsonObject(key);
    }

    private static JsonObject readJsonObject(String filePath) {
        try (Reader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            JsonObject jsonObject = GSON.fromJson(reader, JsonObject.class);
            System.out.println("Original JSON: " + jsonObject);
            return jsonObject;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void writeJson(String filePath, JsonElement json) {
        String content = GSON.toJson(json);
        System.out.println("Modified JSON: " + content);
        try {
            Files.writeString(Path.of(filePath), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
