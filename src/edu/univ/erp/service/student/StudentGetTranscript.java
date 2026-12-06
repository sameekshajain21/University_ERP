package edu.univ.erp.service.student;

import edu.univ.erp.infrastructure.DatabaseConnector;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import edu.univ.erp.model.TranscriptEntry;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

public class StudentGetTranscript extends javax.swing.JFrame {

    public static List<TranscriptEntry> getCompletedCoursesForStudent(int studentId) throws SQLException {
        List<TranscriptEntry> out = new ArrayList<>();

        String q = """
            SELECT e.enrollment_id,
                   COALESCE(s.course_code, '') AS course_code,
                   COALESCE(c.title, '') AS course_title,
                   fg.final_marks,
                   fg.final_grade,
                   COALESCE(c.credits, 0) AS credits
            FROM Erp_db.enrollments e
            JOIN Erp_db.final_grades fg ON fg.enrollment_id = e.enrollment_id
            LEFT JOIN Erp_db.sections s ON s.section_id = e.section_id
            LEFT JOIN Erp_db.courses c ON c.course_code = s.course_code
            WHERE e.student_id = ? AND e.status = 'COMPLETED'
            ORDER BY c.course_code
            """;

        try (Connection con = new DatabaseConnector().getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long enrollmentId = rs.getLong("enrollment_id");
                    String courseCode = rs.getString("course_code");
                    String title = rs.getString("course_title");
                    double marks = rs.getDouble("final_marks");
                    String grade = rs.getString("final_grade");
                    int credits = rs.getInt("credits");
                    out.add(new TranscriptEntry(enrollmentId, courseCode, title, marks, grade, credits));
                }
            }
        }
        return out;
    }

        public static void exportCsv(List<TranscriptEntry> rows, File outFile) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outFile), "UTF-8"))) {
            // header
            w.write("Course Code,Course Title,Final Marks,Final Grade,Credits");
            w.newLine();
            for (TranscriptEntry r : rows) {
                // simple CSV escaping for commas & quotes
                String titleEsc = r.courseTitle == null ? "" : r.courseTitle.replace("\"", "\"\"");
                w.write(String.format(Locale.ROOT, "\"%s\",\"%s\",%.3f,%s,%d",
                        r.courseCode == null ? "" : r.courseCode,
                        titleEsc,
                        r.finalMarks,
                        r.finalGrade == null ? "" : r.finalGrade,
                        r.credits));
                w.newLine();
            }
            w.flush();
        }
    }

public static void exportPdf(List<TranscriptEntry> rows, File outFile, int studentId) throws IOException {
    Document document = new Document(PageSize.A4, 36, 36, 54, 36);
    try (FileOutputStream fos = new FileOutputStream(outFile)) {
        try {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10f);

            // Title
            Paragraph title = new Paragraph("Transcript - Student ID: " + studentId, titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            title.setSpacingAfter(12f);
            document.add(title);

            Paragraph meta = new Paragraph("Generated on: " + java.time.LocalDate.now().toString(), bodyFont);
            meta.setSpacingAfter(8f);
            document.add(meta);

            PdfPTable table = new PdfPTable(new float[]{2f, 6f, 2f, 1.5f, 1f});
            table.setWidthPercentage(100f);
            table.setSpacingBefore(8f);
            table.setHeaderRows(1);

            // Header row
            PdfPCell ch1 = new PdfPCell(new Phrase("Course Code", headerFont));
            ch1.setPadding(6f);
            ch1.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(ch1);

            PdfPCell ch2 = new PdfPCell(new Phrase("Course Title", headerFont));
            ch2.setPadding(6f);
            ch2.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(ch2);

            PdfPCell ch3 = new PdfPCell(new Phrase("Final Marks", headerFont));
            ch3.setPadding(6f);
            ch3.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(ch3);

            PdfPCell ch4 = new PdfPCell(new Phrase("Grade", headerFont));
            ch4.setPadding(6f);
            ch4.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(ch4);

            PdfPCell ch5 = new PdfPCell(new Phrase("Credits", headerFont));
            ch5.setPadding(6f);
            ch5.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(ch5);

            // Rows
            int totalCredits = 0;
            for (TranscriptEntry r : rows) {
                String code = r.courseCode == null ? "" : r.courseCode;
                String titleCell = r.courseTitle == null ? "" : r.courseTitle;
                String marks = String.format(java.util.Locale.ROOT, "%.2f", r.finalMarks);
                String grade = r.finalGrade == null ? "" : r.finalGrade;
                String credits = String.valueOf(r.credits);

                PdfPCell c1 = new PdfPCell(new Phrase(code, bodyFont));
                c1.setPadding(6f);
                table.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Phrase(titleCell, bodyFont));
                c2.setPadding(6f);
                table.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Phrase(marks, bodyFont));
                c3.setPadding(6f);
                c3.setHorizontalAlignment(Element.ALIGN_RIGHT);
                table.addCell(c3);

                PdfPCell c4 = new PdfPCell(new Phrase(grade, bodyFont));
                c4.setPadding(6f);
                c4.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(c4);

                PdfPCell c5 = new PdfPCell(new Phrase(credits, bodyFont));
                c5.setPadding(6f);
                c5.setHorizontalAlignment(Element.ALIGN_RIGHT);
                table.addCell(c5);

                totalCredits += r.credits;
            }

            document.add(table);

            Paragraph gap = new Paragraph(" ", bodyFont);
            gap.setSpacingBefore(8f);
            document.add(gap);

            Paragraph totals = new Paragraph(
                    String.format("Total completed courses: %d   |   Total credits earned: %d", rows.size(), totalCredits),
                    bodyFont
            );
            totals.setSpacingBefore(6f);
            document.add(totals);

        } catch (DocumentException de) {
            throw new IOException("PDF creation failed: " + de.getMessage(), de);
        } finally {
            document.close();
        }
    }
    }
}
