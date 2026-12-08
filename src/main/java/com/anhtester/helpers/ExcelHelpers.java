package com.anhtester.helpers;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

/**
 * Đọc / ghi dữ liệu test từ file Excel (.xlsx, .xls).
 * <p>
 * Dùng setExcelFile(...) trước rồi getCellData / setCellData, hoặc các hàm getExcelData / getDataHashTable...
 * để lấy dữ liệu cho TestNG DataProvider.
 */
public class ExcelHelpers {

    private Workbook workbook;
    private Sheet sheet;
    private String excelFilePath;
    private final Map<String, Integer> columns = new HashMap<>();
    // Style dùng lại cho setCellData (mỗi workbook giới hạn số lượng CellStyle)
    private final Map<String, CellStyle> cellStyles = new HashMap<>();

    public ExcelHelpers() {
    }

    //Set Excel File
    public void setExcelFile(String excelPath, String sheetName) {
        System.out.println("Set Excel File: " + excelPath);
        System.out.println("Sheet Name: " + sheetName);

        try {
            loadSheet(excelPath, sheetName);
            excelFilePath = excelPath;

            //adding all the column header names to the map 'columns'
            columns.clear();
            sheet.getRow(0).forEach(cell -> columns.put(cell.getStringCellValue(), cell.getColumnIndex()));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    //This method takes the row number as a parameter and returns the data for that row.
    public Row getRowData(int rowNum) {
        return sheet.getRow(rowNum);
    }

    //Get Excel data from the sheet (dòng 0 là header nên bỏ qua)
    public Object[][] getExcelData(String excelPath, String sheetName) {
        System.out.println("Set Excel file " + excelPath);
        System.out.println("Selected Sheet: " + sheetName);

        try (InputStream in = openFile(excelPath); Workbook wb = WorkbookFactory.create(in)) {
            Sheet dataSheet = requireSheet(wb, sheetName);

            int noOfRows = dataSheet.getPhysicalNumberOfRows();
            int noOfCols = dataSheet.getRow(0).getLastCellNum();
            System.out.println("Row: " + (noOfRows - 1) + " - Column: " + noOfCols);

            Object[][] data = new Object[noOfRows - 1][noOfCols];
            for (int i = 1; i < noOfRows; i++) {
                Row row = dataSheet.getRow(i);
                for (int j = 0; j < noOfCols; j++) {
                    Cell cell = row == null ? null : row.getCell(j);
                    data[i - 1][j] = toRawString(cell);
                }
            }
            return data;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Object[][] getDataHashTable(String excelPath, String sheetName, int startRow, int endRow) {
        System.out.println("Excel File: " + excelPath);
        System.out.println("Sheet Name: " + sheetName);

        try {
            loadSheet(excelPath, sheetName);

            int columnCount = getColumns();
            System.out.println("Row: " + getRows() + " - Column: " + columnCount);
            System.out.println("StartRow: " + startRow + " - EndRow: " + endRow);

            Object[][] data = new Object[(endRow - startRow) + 1][1];
            for (int rowNum = startRow; rowNum <= endRow; rowNum++) {
                data[rowNum - startRow][0] = rowToTable(rowNum, columnCount);
            }
            return data;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get data from specific rows
    public Object[][] getDataFromSpecificRows(String excelPath, String sheetName, int[] rowNumbers) {
        System.out.println("Excel File: " + excelPath);
        System.out.println("Sheet Name: " + sheetName);
        System.out.println("Reading data from specific rows: " + Arrays.toString(rowNumbers));

        try {
            loadSheet(excelPath, sheetName);
            int columnCount = getColumns();
            System.out.println("Column count: " + columnCount);

            Object[][] data = new Object[rowNumbers.length][columnCount];
            for (int i = 0; i < rowNumbers.length; i++) {
                int rowNum = rowNumbers[i];
                boolean exists = rowExists(rowNum);
                for (int j = 0; j < columnCount; j++) {
                    // Dòng không tồn tại thì gán giá trị rỗng
                    data[i][j] = exists ? getCellData(rowNum, j) : "";
                }
            }
            closeWorkbook();
            return data;
        } catch (Exception e) {
            System.out.println("Exception in getDataFromSpecificRows: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Get data from specific rows with Hashtable
    public Object[][] getDataHashTableFromSpecificRows(String excelPath, String sheetName, int[] rowNumbers) {
        System.out.println("Excel File: " + excelPath);
        System.out.println("Sheet Name: " + sheetName);
        System.out.println("Reading data from specific rows: " + Arrays.toString(rowNumbers));

        try {
            loadSheet(excelPath, sheetName);
            int columnCount = getColumns();

            Object[][] data = new Object[rowNumbers.length][1];
            for (int i = 0; i < rowNumbers.length; i++) {
                int rowNum = rowNumbers[i];
                data[i][0] = rowExists(rowNum) ? rowToTable(rowNum, columnCount) : new Hashtable<String, String>();
            }
            closeWorkbook();
            return data;
        } catch (Exception e) {
            System.out.println("Exception in getDataHashTableFromSpecificRows: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public int getRowContains(String sTestCaseName, int colNum) {
        int rowCount = getRows();
        int i;
        for (i = 0; i < rowCount; i++) {
            if (getCellData(i, colNum).equalsIgnoreCase(sTestCaseName)) {
                break;
            }
        }
        return i;
    }

    public int getRows() {
        return sheet.getLastRowNum();
    }

    public int getColumns() {
        return sheet.getRow(0).getLastCellNum();
    }

    // Get cell data (ô trống, ô lỗi hoặc không đọc được trả về "")
    public String getCellData(int rowNum, int colNum) {
        try {
            Row row = sheet.getRow(rowNum);
            return toDisplayString(row == null ? null : row.getCell(colNum));
        } catch (Exception e) {
            return "";
        }
    }

    public String getCellData(int rowNum, String columnName) {
        return getCellData(rowNum, columns.get(columnName));
    }

    public String getCellData(String columnName, int rowNum) {
        return getCellData(rowNum, columns.get(columnName));
    }

    // Write data to excel sheet
    public void setCellData(String text, int rowNumber, int colNumber) {
        try {
            writeCell(text, rowNumber, colNumber);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void setCellData(String text, int rowNumber, String columnName) {
        Integer colNumber = columns.get(columnName);
        if (colNumber == null) {
            System.out.println("Error: column name not found.");
            return;
        }
        try {
            writeCell(text, rowNumber, colNumber);
            System.out.println("Write data to excel file successfully.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // ===================== Helpers =====================

    private static InputStream openFile(String excelPath) throws FileNotFoundException {
        if (!new File(excelPath).exists()) {
            throw new FileNotFoundException("File Excel path not found: " + excelPath);
        }
        return new FileInputStream(excelPath);
    }

    private static Sheet requireSheet(Workbook wb, String sheetName) {
        if (sheetName == null || sheetName.isEmpty()) {
            throw new IllegalArgumentException("The Sheet Name is empty.");
        }
        Sheet result = wb.getSheet(sheetName);
        if (result == null) {
            throw new IllegalArgumentException("Sheet name not found: " + sheetName);
        }
        return result;
    }

    /**
     * Mở workbook và sheet vào field để dùng cho getCellData / setCellData.
     * WorkbookFactory đọc hết file vào bộ nhớ nên đóng InputStream ngay được.
     */
    private void loadSheet(String excelPath, String sheetName) throws IOException {
        try (InputStream in = openFile(excelPath)) {
            workbook = WorkbookFactory.create(in);
        }
        cellStyles.clear();
        sheet = requireSheet(workbook, sheetName);
    }

    private void closeWorkbook() throws IOException {
        if (workbook != null) {
            workbook.close();
        }
    }

    private boolean rowExists(int rowNum) {
        if (rowNum > sheet.getLastRowNum()) {
            System.out.println("WARNING: Row " + rowNum + " does not exist in the sheet.");
            return false;
        }
        return true;
    }

    // Tên cột lấy từ dòng header (dòng 0)
    private Hashtable<String, String> rowToTable(int rowNum, int columnCount) {
        Hashtable<String, String> table = new Hashtable<>();
        for (int colNum = 0; colNum < columnCount; colNum++) {
            table.put(getCellData(0, colNum), getCellData(rowNum, colNum));
        }
        return table;
    }

    private void writeCell(String text, int rowNumber, int colNumber) throws IOException {
        Row row = sheet.getRow(rowNumber);
        if (row == null) {
            row = sheet.createRow(rowNumber);
        }
        Cell cell = row.getCell(colNumber);
        if (cell == null) {
            cell = row.createCell(colNumber);
        }
        cell.setCellValue(text);
        cell.setCellStyle(styleFor(text));

        try (OutputStream out = new FileOutputStream(excelFilePath)) {
            workbook.write(out);
        }
    }

    /**
     * Căn giữa; tô nền xanh cho pass/passed/success, đỏ cho fail/failed/failure.
     */
    private CellStyle styleFor(String text) {
        String normalized = text.trim().toLowerCase();
        IndexedColors color;
        switch (normalized) {
            case "pass", "passed", "success" -> color = IndexedColors.BRIGHT_GREEN;
            case "fail", "failed", "failure" -> color = IndexedColors.RED;
            default -> color = null;
        }
        String key = color == null ? "normal" : color.name();
        return cellStyles.computeIfAbsent(key, k -> {
            CellStyle style = workbook.createCellStyle();
            if (color != null) {
                style.setFillForegroundColor(color.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            return style;
        });
    }

    /**
     * Dùng cho getExcelData: số giữ nguyên dạng double (vd "1.0"), ô kiểu khác trả về null.
     */
    private static Object toRawString(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BLANK -> "";
            default -> null;
        };
    }

    /**
     * Dùng cho getCellData: số nguyên bỏ phần thập phân, ngày giờ dạng Date.toString(), công thức lấy giá trị đã tính.
     */
    private static String toDisplayString(Cell cell) {
        if (cell == null) {
            return "";
        }
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        return switch (type) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? String.valueOf(cell.getDateCellValue())
                    : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> Boolean.toString(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
