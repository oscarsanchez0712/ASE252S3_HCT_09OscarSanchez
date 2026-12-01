package com.hct.competency.service;

import com.hct.competency.model.Competency;
import com.hct.competency.repository.CompetencyRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    private static final String[] COLUMNS = {"ID", "Code", "Name", "Description", "Area", "Level", "Created At"};
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CompetencyRepository repository;

    public ExportService(CompetencyRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public byte[] exportPdf() {
        try {
            return buildPdf();
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate the PDF file", e);
        }
    }

    private byte[] buildPdf() throws Exception {
        List<Competency> data = repository.findByDeletedFalseOrderByIdAsc();

        Document document = new Document(PageSize.A4.rotate(), 30, 30, 40, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(30, 58, 138));
        Font subFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
        Font headFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
        Font cellFont = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

        Paragraph title = new Paragraph("Competency Report", titleFont);
        title.setSpacingAfter(4);
        document.add(title);
        Paragraph sub = new Paragraph("Generated: " + LocalDateTime.now().format(DATE_FORMAT)
                + "   |   Total records: " + data.size(), subFont);
        sub.setSpacingAfter(12);
        document.add(sub);

        PdfPTable table = new PdfPTable(new float[]{0.6f, 1.2f, 2.2f, 4.2f, 2f, 1.4f, 1.8f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        for (String col : COLUMNS) {
            PdfPCell cell = new PdfPCell(new Phrase(col, headFont));
            cell.setBackgroundColor(new Color(30, 58, 138));
            cell.setPadding(6);
            table.addCell(cell);
        }

        boolean alternate = false;
        for (Competency c : data) {
            Color bg = alternate ? new Color(239, 243, 251) : Color.WHITE;
            addCell(table, String.valueOf(c.getId()), cellFont, bg);
            addCell(table, c.getCode(), cellFont, bg);
            addCell(table, c.getName(), cellFont, bg);
            addCell(table, c.getDescription() == null ? "" : c.getDescription(), cellFont, bg);
            addCell(table, c.getArea(), cellFont, bg);
            addCell(table, c.getLevel().name(), cellFont, bg);
            addCell(table, c.getCreatedAt() == null ? "" : c.getCreatedAt().format(DATE_FORMAT), cellFont, bg);
            alternate = !alternate;
        }
        document.add(table);
        document.close();
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] exportExcel() {
        List<Competency> data = repository.findByDeletedFalseOrderByIdAsc();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Competencies");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row header = sheet.createRow(0);
            for (int i = 0; i < COLUMNS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(COLUMNS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Competency c : data) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(c.getId());
                row.createCell(1).setCellValue(c.getCode());
                row.createCell(2).setCellValue(c.getName());
                row.createCell(3).setCellValue(c.getDescription() == null ? "" : c.getDescription());
                row.createCell(4).setCellValue(c.getArea());
                row.createCell(5).setCellValue(c.getLevel().name());
                row.createCell(6).setCellValue(c.getCreatedAt() == null ? "" : c.getCreatedAt().format(DATE_FORMAT));
            }
            for (int i = 0; i < COLUMNS.length; i++) {
                sheet.autoSizeColumn(i);
            }
            sheet.createFreezePane(0, 1);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Could not generate the Excel file", e);
        }
    }

    private void addCell(PdfPTable table, String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        table.addCell(cell);
    }
}
