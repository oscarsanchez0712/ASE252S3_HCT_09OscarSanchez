package com.hct.competency.service;

import com.hct.competency.dto.ImportResult;
import com.hct.competency.model.Competency;
import com.hct.competency.model.Level;
import com.hct.competency.repository.CompetencyRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Imports competencies from CSV or Excel (.xlsx / .xls).
 * Expected columns (header row, case-insensitive): code, name, description, area, level
 */
@Service
public class ImportService {

    private static final List<String> HEADERS = List.of("code", "name", "description", "area", "level");

    private final CompetencyRepository repository;

    public ImportService(CompetencyRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ImportResult importFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();

        List<Map<String, String>> rows;
        try {
            if (filename.endsWith(".csv")) {
                rows = readCsv(file.getInputStream());
            } else if (filename.endsWith(".xlsx") || filename.endsWith(".xls")) {
                rows = readExcel(file.getInputStream());
            } else {
                throw new IllegalArgumentException("Unsupported file type. Use .csv, .xlsx or .xls");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read the file: " + e.getMessage());
        }

        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        Set<String> seenCodes = new HashSet<>();

        int rowNumber = 1; // header is row 1
        for (Map<String, String> row : rows) {
            rowNumber++;
            try {
                String code = required(row, "code");
                String name = required(row, "name");
                String area = required(row, "area");
                Level level = parseLevel(required(row, "level"));
                String description = row.get("description");

                String key = code.toLowerCase();
                if (!seenCodes.add(key) || repository.existsByCodeIgnoreCase(code)) {
                    skipped++;
                    errors.add("Row " + rowNumber + ": code '" + code + "' already exists, skipped");
                    continue;
                }

                Competency c = new Competency();
                c.setCode(code);
                c.setName(name);
                c.setDescription(description == null || description.isBlank() ? null : description);
                c.setArea(area);
                c.setLevel(level);
                repository.save(c);
                imported++;
            } catch (IllegalArgumentException ex) {
                skipped++;
                errors.add("Row " + rowNumber + ": " + ex.getMessage());
            }
        }
        return new ImportResult(rows.size(), imported, skipped, errors);
    }

    // ---------- CSV ----------
    private List<Map<String, String>> readCsv(InputStream in) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .setIgnoreHeaderCase(true)
                .build();
        List<Map<String, String>> rows = new ArrayList<>();
        try (CSVParser parser = format.parse(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            Set<String> present = new HashSet<>();
            parser.getHeaderNames().forEach(h -> present.add(h.trim().toLowerCase().replace("\uFEFF", "")));
            checkHeaders(present);
            for (CSVRecord record : parser) {
                Map<String, String> row = new HashMap<>();
                for (String h : HEADERS) {
                    String value = null;
                    for (String actual : parser.getHeaderNames()) {
                        if (actual.trim().replace("\uFEFF", "").equalsIgnoreCase(h)) {
                            value = record.get(actual);
                            break;
                        }
                    }
                    row.put(h, value == null ? null : value.trim());
                }
                rows.add(row);
            }
        }
        return rows;
    }

    // ---------- Excel ----------
    private List<Map<String, String>> readExcel(InputStream in) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                throw new IllegalArgumentException("The Excel sheet has no header row");
            }
            Map<String, Integer> columns = new HashMap<>();
            for (Cell cell : headerRow) {
                columns.put(formatter.formatCellValue(cell).trim().toLowerCase(), cell.getColumnIndex());
            }
            checkHeaders(columns.keySet());

            for (int i = sheet.getFirstRowNum() + 1; i <= sheet.getLastRowNum(); i++) {
                Row excelRow = sheet.getRow(i);
                if (excelRow == null) {
                    continue;
                }
                Map<String, String> row = new HashMap<>();
                boolean empty = true;
                for (String h : HEADERS) {
                    Integer idx = columns.get(h);
                    String value = idx == null ? null : formatter.formatCellValue(excelRow.getCell(idx)).trim();
                    if (value != null && !value.isEmpty()) {
                        empty = false;
                    }
                    row.put(h, value);
                }
                if (!empty) {
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    // ---------- helpers ----------
    private void checkHeaders(Set<String> present) {
        List<String> missing = new ArrayList<>();
        for (String h : List.of("code", "name", "area", "level")) {
            if (!present.contains(h)) {
                missing.add(h);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing required column(s): " + missing
                    + ". Expected header: code,name,description,area,level");
        }
    }

    private String required(Map<String, String> row, String key) {
        String value = row.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("'" + key + "' is required");
        }
        return value.trim();
    }

    private Level parseLevel(String raw) {
        try {
            return Level.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("invalid level '" + raw + "' (use BASIC, INTERMEDIATE or ADVANCED)");
        }
    }
}
