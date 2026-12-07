package com.quizmanagement.controller;

import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportExportService reportExportService;

    private static final MediaType XLSX_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    @GetMapping("/student/pdf")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<byte[]> studentPdf(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student-performance-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportExportService.exportStudentReportPdf(currentUser));
    }

    @GetMapping("/quiz/{quizId}/pdf")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ResponseEntity<byte[]> quizPdf(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quiz-" + quizId + "-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportExportService.exportQuizResultsPdf(quizId, currentUser));
    }

    @GetMapping("/quiz/{quizId}/xlsx")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ResponseEntity<byte[]> quizXlsx(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quiz-" + quizId + "-report.xlsx")
                .contentType(XLSX_TYPE)
                .body(reportExportService.exportQuizResultsXlsx(quizId, currentUser));
    }

    @GetMapping("/admin/pdf")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> adminPdf() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=platform-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportExportService.exportAdminPlatformPdf());
    }

    @GetMapping("/admin/xlsx")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> adminXlsx() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=platform-report.xlsx")
                .contentType(XLSX_TYPE)
                .body(reportExportService.exportAdminPlatformXlsx());
    }
}
