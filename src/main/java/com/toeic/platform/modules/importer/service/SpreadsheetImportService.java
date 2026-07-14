package com.toeic.platform.modules.importer.service;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.importer.dto.ImportedRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpreadsheetImportService {

    private final DataFormatter dataFormatter = new DataFormatter();

    public List<ImportedRow> readRows(MultipartFile file) {
        validateFile(file);

        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            if (filename.endsWith(".csv")) {
                return readCsv(file);
            }
            if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
                return readExcel(file);
            }
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT, "Only .xlsx, .xls, or .csv import files are supported.");
        } catch (IOException e) {
            throw new AppException(ErrorCode.FILE_IMPORT_ERROR);
        }
    }

    private List<ImportedRow> readExcel(MultipartFile file) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() < 2) {
                throw new AppException(ErrorCode.COURSE_IMPORT_EMPTY);
            }

            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            List<String> headers = readExcelHeaders(headerRow);
            List<ImportedRow> rows = new ArrayList<>();

            for (int index = sheet.getFirstRowNum() + 1; index <= sheet.getLastRowNum(); index++) {
                Row row = sheet.getRow(index);
                if (row == null || isExcelRowBlank(row)) {
                    continue;
                }
                Map<String, String> values = new LinkedHashMap<>();
                for (int column = 0; column < headers.size(); column++) {
                    Cell cell = row.getCell(column);
                    values.put(headers.get(column), cell == null ? "" : dataFormatter.formatCellValue(cell).trim());
                }
                rows.add(new ImportedRow(index + 1, values));
            }

            if (rows.isEmpty()) {
                throw new AppException(ErrorCode.COURSE_IMPORT_EMPTY);
            }
            return rows;
        }
    }

    private List<String> readExcelHeaders(Row headerRow) {
        if (headerRow == null) {
            throw new AppException(ErrorCode.UNSUPPORTED_EXCEL_TEMPLATE, "Import file must include a header row.");
        }

        List<String> headers = new ArrayList<>();
        for (int column = 0; column < headerRow.getLastCellNum(); column++) {
            String header = dataFormatter.formatCellValue(headerRow.getCell(column));
            if (!header.isBlank()) {
                headers.add(ImportedRow.normalizeKey(header));
            }
        }
        if (headers.isEmpty()) {
            throw new AppException(ErrorCode.UNSUPPORTED_EXCEL_TEMPLATE, "Import file header row is empty.");
        }
        return headers;
    }

    private boolean isExcelRowBlank(Row row) {
        for (int column = 0; column < row.getLastCellNum(); column++) {
            if (!dataFormatter.formatCellValue(row.getCell(column)).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private List<ImportedRow> readCsv(MultipartFile file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new AppException(ErrorCode.COURSE_IMPORT_EMPTY);
            }

            List<String> headers = parseCsvLine(headerLine).stream()
                    .map(ImportedRow::normalizeKey)
                    .toList();
            List<ImportedRow> rows = new ArrayList<>();
            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                List<String> cells = parseCsvLine(line);
                Map<String, String> values = new LinkedHashMap<>();
                for (int index = 0; index < headers.size(); index++) {
                    values.put(headers.get(index), index < cells.size() ? cells.get(index).trim() : "");
                }
                rows.add(new ImportedRow(rowNumber, values));
            }

            if (rows.isEmpty()) {
                throw new AppException(ErrorCode.COURSE_IMPORT_EMPTY);
            }
            return rows;
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int index = 0; index < line.length(); index++) {
            char ch = line.charAt(index);
            if (ch == '"') {
                if (inQuotes && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    current.append('"');
                    index++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values;
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_FILE_FORMAT);
        }
    }
}
