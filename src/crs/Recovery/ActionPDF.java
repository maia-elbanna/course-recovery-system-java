package crs.Recovery;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ActionPDF {
    private Student student;
    private List<ResitComponentPlan> plans;
    private ResitPlanTableGenerator tableGenerator;

    public ActionPDF(Student student, List<ResitComponentPlan> plans) {
        this.student = student;
        this.plans = plans;
        this.tableGenerator = new ResitPlanTableGenerator();
    }

    public void generatePDF(String filePath) throws DocumentException {
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            document.addTitle("Resit Action Plan - " + student.getStudentId());
            document.addSubject("Academic Resit Plan");
            addTitle(document);
            addResitPlansSection(document);
            addFooter(document, writer);
            document.close();
            System.out.println("PDF generated: " + filePath);
        } catch (Exception e) {
            throw new DocumentException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }

    private void addTitle(Document document) throws DocumentException {
        Font titleFont = FontFactory.getFont("Times-Roman", 18, Font.BOLD, BaseColor.BLACK);
        Paragraph title = new Paragraph("RESIT ACTION PLAN", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(15);
        document.add(title);
        Font idFont = FontFactory.getFont("Times-Roman", 14, Font.BOLD, BaseColor.BLACK);
        Paragraph studentId = new Paragraph("Student ID: " + student.getStudentId(), idFont);
        studentId.setAlignment(Element.ALIGN_CENTER);
        studentId.setSpacingAfter(20);
        document.add(studentId);
        Paragraph line = new Paragraph("____________________________________________________________");
        line.setAlignment(Element.ALIGN_CENTER);
        line.setSpacingAfter(20);
        document.add(line);
    }

    private void addResitPlansSection(Document document) throws DocumentException {
        if (plans.isEmpty()) {
            Font font = FontFactory.getFont("Times-Roman", 12, Font.NORMAL, BaseColor.BLACK);
            document.add(new Paragraph("No resit plans found.", font));
            return;
        }
        for (ResitComponentPlan plan : plans) {
            document.add(tableGenerator.createPlanHeader(plan));
            PdfPTable table = tableGenerator.createPlanTable(plan);
            document.add(table);
            document.add(Chunk.NEWLINE);
        }
    }

    private void addFooter(Document document, PdfWriter writer) throws DocumentException {
        PdfPTable footer = new PdfPTable(1);
        footer.setTotalWidth(500);
        footer.setLockedWidth(true);
        Font footerFont = FontFactory.getFont("Times-Roman", 8, BaseColor.GRAY);
        Paragraph footerText = new Paragraph(
                String.format("Generated: %s | Page %d",
                        LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        writer.getPageNumber()),
                footerFont);
        footerText.setAlignment(Element.ALIGN_CENTER);
        PdfPCell cell = new PdfPCell(footerText);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        footer.addCell(cell);
        footer.writeSelectedRows(0, -1, 50, 30, writer.getDirectContent());
    }
}