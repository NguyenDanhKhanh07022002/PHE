package com.lineage.service;

import com.lineage.web.ApiException;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PdfExportService {

    private final PersonService personService;
    private final LifeEventService lifeEventService;

    @Transactional(readOnly = true)
    public byte[] exportPersonPdf(Long treeId, Long personId) {
        var p = personService.get(treeId, personId);
        var events = lifeEventService.listPerson(treeId, personId);
        try {
            var buffer = new ByteArrayOutputStream();
            var doc = new Document();
            PdfWriter.getInstance(doc, buffer);
            doc.open();
            doc.add(new Paragraph("Gia Phả Số — Chi tiết thành viên"));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Họ tên: " + p.displayName()));
            if (p.nickname() != null && !p.nickname().isBlank()) {
                doc.add(new Paragraph("Biệt danh: " + p.nickname()));
            }
            if (p.birthDate() != null) {
                doc.add(new Paragraph("Ngày sinh: " + p.birthDate()));
            }
            if (!p.hideSensitive() && p.deathDate() != null) {
                doc.add(new Paragraph("Ngày mất: " + p.deathDate()));
            }
            if (p.gender() != null) {
                doc.add(new Paragraph("Giới tính: " + p.gender()));
            }
            if (p.job() != null) {
                doc.add(new Paragraph("Nghề nghiệp: " + p.job()));
            }
            if (p.address() != null) {
                doc.add(new Paragraph("Địa chỉ: " + p.address()));
            }
            if (p.notes() != null) {
                doc.add(new Paragraph("Ghi chú: " + p.notes()));
            }
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Sự kiện:"));
            for (var e : events) {
                doc.add(
                        new Paragraph(
                                "- "
                                        + e.title()
                                        + " ("
                                        + e.eventType()
                                        + ") "
                                        + (e.eventDate() != null ? e.eventDate().toString() : "")));
            }
            doc.close();
            return buffer.toByteArray();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "PDF error");
        }
    }
}
