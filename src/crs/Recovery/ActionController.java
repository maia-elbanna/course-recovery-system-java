package crs.Recovery;

import com.itextpdf.text.DocumentException;
import java.io.IOException;
import java.util.List;
import crs.Recovery.*;

public class ActionController {
    private ResitPlanService planService;
    private Student student;

    public ActionController(Student student) {
        this.student = student;
        this.planService = new ResitPlanService();
    }

    public void generateResitActionPlan(String outputFilePath) throws IOException, DocumentException {
        List<ResitComponentPlan> plans = planService.createResitPlansForStudent(student.getStudentId());
        if (plans.isEmpty()) {
            throw new IOException("No resit data found for student ID: " + student.getStudentId());
        }
        ActionPDF pdfGenerator = new ActionPDF(student, plans);
        pdfGenerator.generatePDF(outputFilePath);
    }
}