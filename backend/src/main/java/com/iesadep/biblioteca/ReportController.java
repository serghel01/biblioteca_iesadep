
package com.iesadep.biblioteca;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.io.ByteArrayOutputStream;
@RestController
public class ReportController {
    @GetMapping("/api/reports/summary")
    public ResponseEntity<byte[]> summary(@RequestParam(defaultValue="monthly") String period) throws Exception {
        Document doc = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("SISTEMA BIBLIOTECA IESADEP - Resumen: " + period));
        doc.add(new Paragraph("Generado: " + java.time.LocalDateTime.now().toString()));
        doc.close();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.set("Content-Disposition", "attachment; filename=reporte.pdf");
        return ResponseEntity.ok().headers(headers).body(out.toByteArray());
    }
}
