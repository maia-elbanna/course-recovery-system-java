package crs.Academic;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.util.stream.Stream;
import crs.Eligibility.EligibilityCheckEnrolment;

public class ReportGenerator {

    public static void exportToPDF(Student student, String semester, String filePath) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Paragraph title = new Paragraph("Academic Performance Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(Chunk.NEWLINE);

        Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);

        // Ensure you are using the correct getters here:
        document.add(new Paragraph("Student Name: " + student.getName(), infoFont));
        document.add(new Paragraph("Student ID:   " + student.getStudentId(), infoFont));
        document.add(new Paragraph("Year/Level:   " + student.getYear(), infoFont));
        document.add(new Paragraph("Program:      " + student.getProgram(), infoFont));
        document.add(new Paragraph("Semester:     " + semester, infoFont));
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        float[] columnWidths = {1.5f, 4f, 1f, 1f, 1f};
        table.setWidths(columnWidths);

        addTableHeader(table);

        for (Course c : student.getCourses()) {
            table.addCell(c.getCode());
            table.addCell(c.getTitle());
            table.addCell(String.valueOf(c.getCreditHours()));
            table.addCell(c.getGrade());
            table.addCell(c.getGradePoint());
        }

        document.add(table);

        document.add(Chunk.NEWLINE);
        // Create an instance of the class first
        crs.Eligibility.EligibilityCheckEnrolment calculator = new crs.Eligibility.EligibilityCheckEnrolment();

// Call the method using the instance variable 'calculator'
        double CGPA = calculator.calculateCGPA(student.getStudentId());
        document.add(new Paragraph("Cumulative GPA (CGPA): " + String.format("%.2f", CGPA), infoFont));

        document.close();
        System.out.println("PDF generated successfully at " + filePath);
    }

    private static void addTableHeader(PdfPTable table) {
        Stream.of("Course Code", "Course Title", "Credits", "Grade", "Point")
                .forEach(columnTitle -> {
                    PdfPCell header = new PdfPCell();
                    header.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    header.setPhrase(new Phrase(columnTitle));
                    header.setHorizontalAlignment(Element.ALIGN_CENTER);
                    table.addCell(header);
                });
    }
}