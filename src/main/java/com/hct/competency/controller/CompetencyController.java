package com.hct.competency.controller;

import com.hct.competency.dto.CompetencyRequest;
import com.hct.competency.dto.CompetencyResponse;
import com.hct.competency.dto.ImportResult;
import com.hct.competency.service.CompetencyService;
import com.hct.competency.service.ExportService;
import com.hct.competency.service.ImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/competencies")
@Tag(name = "Competencies", description = "Create, edit, delete/restore, import and export competencies")
public class CompetencyController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final CompetencyService service;
    private final ImportService importService;
    private final ExportService exportService;

    public CompetencyController(CompetencyService service, ImportService importService, ExportService exportService) {
        this.service = service;
        this.importService = importService;
        this.exportService = exportService;
    }

    // ---------------- 1) Register and edit ----------------

    @Operation(summary = "Register a new competency")
    @PostMapping
    public ResponseEntity<CompetencyResponse> create(@Valid @RequestBody CompetencyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @Operation(summary = "Edit an existing (active) competency")
    @PutMapping("/{id}")
    public CompetencyResponse update(@PathVariable Long id, @Valid @RequestBody CompetencyRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "List all active competencies")
    @GetMapping
    public List<CompetencyResponse> findAll() {
        return service.findAllActive();
    }

    @Operation(summary = "Get one active competency by id")
    @GetMapping("/{id}")
    public CompetencyResponse findById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ---------------- 2) Delete and restore ----------------

    @Operation(summary = "Delete a competency (soft delete - it can be restored)")
    @DeleteMapping("/{id}")
    public CompetencyResponse delete(@PathVariable Long id) {
        return service.softDelete(id);
    }

    @Operation(summary = "List deleted competencies (recycle bin)")
    @GetMapping("/deleted")
    public List<CompetencyResponse> findDeleted() {
        return service.findAllDeleted();
    }

    @Operation(summary = "Restore a previously deleted competency")
    @PatchMapping("/{id}/restore")
    public CompetencyResponse restore(@PathVariable Long id) {
        return service.restore(id);
    }

    // ---------------- 3) Import CSV / Excel ----------------

    @Operation(summary = "Import competencies from a CSV or Excel file (columns: code,name,description,area,level)")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importFile(@RequestParam("file") MultipartFile file) {
        return importService.importFile(file);
    }

    // ---------------- 4) Export PDF ----------------

    @Operation(summary = "Export active competencies to PDF")
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() {
        return download(exportService.exportPdf(), MediaType.APPLICATION_PDF, "competencies.pdf");
    }

    // ---------------- 5) Export Excel ----------------

    @Operation(summary = "Export active competencies to Excel (.xlsx)")
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel() {
        return download(exportService.exportExcel(), XLSX, "competencies.xlsx");
    }

    private ResponseEntity<byte[]> download(byte[] content, MediaType type, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        return ResponseEntity.ok().headers(headers).body(content);
    }
}
