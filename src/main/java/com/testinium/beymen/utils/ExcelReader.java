package com.testinium.beymen.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;

public final class ExcelReader {
    private static final Logger log = LogManager.getLogger(ExcelReader.class);
    private ExcelReader(){}

    public static String readCell(String resourcePath, int rowIdx, int colIdx) {
        return readCell(resourcePath, 0, rowIdx, colIdx);
    }

    public static String readCell(String resourcePath, int sheetIndex, int rowIdx, int colIdx) {
        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            try (Workbook wb = new XSSFWorkbook(is)) {
                Sheet sheet = wb.getSheetAt(sheetIndex);
                Row row = sheet.getRow(rowIdx);
                Cell cell = (row != null) ? row.getCell(colIdx) : null;
                String value = (cell == null) ? "" : new DataFormatter().formatCellValue(cell).trim();
                log.info("Excel read [{}] sheet:{} R{}C{} -> '{}'",
                        resourcePath, sheetIndex, rowIdx + 1, colIdx + 1, value);
                return value;
            }
        } catch (Exception e) {
            log.error("Failed to read Excel cell from {} (sheet:{}, R{}C{})",
                    resourcePath, sheetIndex, rowIdx + 1, colIdx + 1, e);
            throw new RuntimeException(e);
        }
    }
}
