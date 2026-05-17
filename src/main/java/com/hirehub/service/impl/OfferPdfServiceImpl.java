package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.entity.User;
import com.hirehub.service.OfferPdfService;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class OfferPdfServiceImpl implements OfferPdfService {

    @Override
    public byte[] generateOfferLetterPdf(Offer offer, Application application, JobPosting job, User candidate) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfDocument pdf = new PdfDocument(new PdfWriter(out));
            Document document = new Document(pdf);
            var bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

            document.add(new Paragraph(job.getCompany().getName())
                    .setFont(bold)
                    .setFontSize(20)
                    .setFontColor(ColorConstants.BLUE));
            document.add(new Paragraph("Offer Letter").setFont(bold).setFontSize(16));
            document.add(new Paragraph("Date: " + LocalDate.now()));
            document.add(new Paragraph("Dear " + candidate.getFullName() + ","));
            document.add(new Paragraph("Congratulations. We are pleased to offer you the role of " + offer.getDesignation()
                    + " with " + job.getCompany().getName() + "."));

            document.add(new Paragraph("Position Details").setFont(bold).setMarginTop(16));
            Table position = new Table(UnitValue.createPercentArray(new float[]{1, 2})).useAllAvailableWidth();
            addRow(position, "Designation", offer.getDesignation());
            addRow(position, "Department", offer.getDepartment());
            addRow(position, "Location", job.getLocation());
            addRow(position, "Start Date", String.valueOf(offer.getJoiningDate()));
            document.add(position);

            document.add(new Paragraph("Compensation").setFont(bold).setMarginTop(16));
            Table compensation = new Table(UnitValue.createPercentArray(new float[]{1, 2})).useAllAvailableWidth();
            addRow(compensation, "Base Salary", job.getCurrency() + " " + offer.getBaseSalary());
            if (offer.getBonus() != null) addRow(compensation, "Bonus", job.getCurrency() + " " + offer.getBonus());
            if (offer.getEquity() != null && !offer.getEquity().isBlank()) addRow(compensation, "Equity", offer.getEquity());
            addRow(compensation, "Benefits", "Health insurance, paid time off, learning allowance, and company-standard benefits.");
            document.add(compensation);

            document.add(new Paragraph("Terms").setFont(bold).setMarginTop(16));
            document.add(new Paragraph("This offer is subject to successful completion of background checks, confidentiality obligations, and company policies. Your acceptance deadline is " + offer.getValidUntil() + "."));
            document.add(new Paragraph("Sincerely,").setMarginTop(24));
            document.add(new Paragraph(offer.getCreatedByUser().getFullName()).setFont(bold));
            document.add(new Paragraph("HR Manager"));
            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate offer PDF", ex);
        }
    }

    private void addRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label)).setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 1)));
        table.addCell(new Cell().add(new Paragraph(value == null ? "" : value)).setBorder(new SolidBorder(ColorConstants.LIGHT_GRAY, 1)));
    }
}
