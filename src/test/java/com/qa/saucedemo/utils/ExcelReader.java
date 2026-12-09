package com.qa.saucedemo.utils;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/** Row 1 = headers, each following row = one data set. Used by TestNG DataProviders. */
public final class ExcelReader {

    private static final String FILE = "src/test/resources/testdata/TestData.xlsx";

    private ExcelReader() {}

    public static Object[][] provider(String sheetName) {
        List<Map<String, String>> rows = read(sheetName);
        Object[][] out = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) out[i][0] = rows.get(i);
        return out;
    }

    public static List<Map<String, String>> read(String sheetName) {
        List<Map<String, String>> rows = new ArrayList<>();
        DataFormatter fmt = new DataFormatter();
        try (FileInputStream in = new FileInputStream(FILE); Workbook wb = WorkbookFactory.create(in)) {
            Sheet sheet = wb.getSheet(sheetName);
            if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);
            Row head = sheet.getRow(0);
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Map<String, String> m = new LinkedHashMap<>();
                boolean any = false;
                for (int c = 0; c < head.getLastCellNum(); c++) {
                    String v = fmt.formatCellValue(row.getCell(c)).trim();
                    any |= !v.isEmpty();
                    m.put(fmt.formatCellValue(head.getCell(c)).trim(), v);
                }
                if (any) rows.add(m);
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException("Cannot read " + FILE, e);
        }
        return rows;
    }
}
