package com.quizmanagement.service;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.entity.Result;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.QuizRepository;
import com.quizmanagement.repository.ResultRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final ResultRepository resultRepository;
    private final QuizRepository quizRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public byte[] exportStudentReportPdf(CustomUserDetails student) {
        List<Result> results = resultRepository.findAllByStudentIdOrderByCalculatedAtAsc(student.getId())
                .stream()
                .filter(r -> mapper.isResultVisibleToStudent(r.getAttempt().getQuiz()))
                .toList();
        return buildResultsPdf("QuizPro — Student Performance Report (" + student.getFullName() + ")", results);
    }

    @Transactional(readOnly = true)
    public byte[] exportQuizResultsPdf(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = assertQuizAccess(quizId, currentUser);
        return buildResultsPdf("QuizPro — Quiz Results Report: " + quiz.getTitle(), resultRepository.findAllByQuizId(quizId));
    }

    @Transactional(readOnly = true)
    public byte[] exportQuizResultsXlsx(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = assertQuizAccess(quizId, currentUser);
        return buildResultsXlsx(quiz.getTitle(), resultRepository.findAllByQuizId(quizId));
    }

    @Transactional(readOnly = true)
    public byte[] exportAdminPlatformPdf() {
        return buildResultsPdf("QuizPro — Platform Results & Institutional Report", resultRepository.findAll());
    }

    @Transactional(readOnly = true)
    public byte[] exportAdminPlatformXlsx() {
        return buildResultsXlsx("Platform Results", resultRepository.findAll());
    }

    private Quiz assertQuizAccess(Long quizId, CustomUserDetails currentUser) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                && !quiz.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Unauthorized to export report for this quiz");
        }
        return quiz;
    }

    private byte[] buildResultsPdf(String title, List<Result> results) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.addCell("Student");
            table.addCell("Quiz");
            table.addCell("Score");
            table.addCell("Percentage");
            table.addCell("Status");

            for (Result r : results) {
                table.addCell(r.getAttempt().getStudent().getFullName());
                table.addCell(r.getAttempt().getQuiz().getTitle());
                table.addCell(r.getObtainedMarks() + " / " + r.getTotalMarks());
                table.addCell(r.getPercentage() + "%");
                table.addCell(r.isPassed() ? "PASS" : "FAIL");
            }
            doc.add(table);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF report", e);
        }
    }

    private byte[] buildResultsXlsx(String sheetTitle, List<Result> results) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            String safeName = sheetTitle.replaceAll("[\\\\/?*\\[\\]:]", "_");
            if (safeName.length() > 30) safeName = safeName.substring(0, 30);
            Sheet sheet = wb.createSheet(safeName.isBlank() ? "Results" : safeName);

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Student Name");
            header.createCell(1).setCellValue("Student Email");
            header.createCell(2).setCellValue("Quiz Title");
            header.createCell(3).setCellValue("Obtained Marks");
            header.createCell(4).setCellValue("Total Marks");
            header.createCell(5).setCellValue("Percentage");
            header.createCell(6).setCellValue("Outcome");

            int rowIdx = 1;
            for (Result r : results) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(r.getAttempt().getStudent().getFullName());
                row.createCell(1).setCellValue(r.getAttempt().getStudent().getEmail());
                row.createCell(2).setCellValue(r.getAttempt().getQuiz().getTitle());
                row.createCell(3).setCellValue(r.getObtainedMarks().doubleValue());
                row.createCell(4).setCellValue(r.getTotalMarks());
                row.createCell(5).setCellValue(r.getPercentage().doubleValue());
                row.createCell(6).setCellValue(r.isPassed() ? "PASS" : "FAIL");
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate Excel report", e);
        }
    }
}
