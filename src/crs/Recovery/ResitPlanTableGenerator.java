package crs.Recovery;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.util.List;

public class ResitPlanTableGenerator {

    public PdfPTable createPlanTable(ResitComponentPlan plan) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setSpacingBefore(10);
        table.setSpacingAfter(15);
        PdfPCell dateHeader = createHeaderCell("Due Date");
        PdfPCell taskHeader = createHeaderCell("Task Description");
        table.addCell(dateHeader);
        table.addCell(taskHeader);
        List<ResitTask> tasks = plan.getSortedTasks();
        for (ResitTask task : tasks) {
            String date = task.getFormattedDate();
            String description = task.getTaskDescription();
            if (description == null || description.trim().isEmpty()) {
                description = "Task " + task.getTaskNumber();
            }
            PdfPCell dateCell = createDataCell(date);
            PdfPCell descCell = createDataCell(description);
            table.addCell(dateCell);
            table.addCell(descCell);
        }
        return table;
    }

    private PdfPCell createHeaderCell(String text) {
        Font headerFont = FontFactory.getFont("Times-Roman", 14, Font.BOLD, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setBackgroundColor(new BaseColor(240, 240, 240));
        cell.setBorderWidth(1);
        cell.setBorderColor(BaseColor.BLACK);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private PdfPCell createDataCell(String text) {
        Font cellFont = FontFactory.getFont("Times-Roman", 12, Font.NORMAL, BaseColor.BLACK);
        PdfPCell cell = new PdfPCell(new Phrase(text, cellFont));
        cell.setBorderWidth(1);
        cell.setBorderColor(BaseColor.BLACK);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        return cell;
    }

    public Paragraph createPlanHeader(ResitComponentPlan plan) {
        Font headerFont = FontFactory.getFont("Times-Roman", 14, Font.BOLD, BaseColor.BLACK);
        String newCourseID = plan.getNewCourseID();
        String courseInfo = (newCourseID == null || newCourseID.trim().isEmpty()) ? "" : " (" + newCourseID + ")";
        String headerText = String.format("%s%s", plan.getDisplayName(), courseInfo);
        Paragraph header = new Paragraph(headerText, headerFont);
        header.setSpacingAfter(5);
        header.setAlignment(Element.ALIGN_LEFT);
        return header;
    }
}