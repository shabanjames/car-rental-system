package com.zanzibar.carrental.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.zanzibar.carrental.model.Booking;
import com.zanzibar.carrental.model.Car;
import com.zanzibar.carrental.repository.BookingRepository;
import com.zanzibar.carrental.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;

    public PdfService(BookingRepository bookingRepository, CarRepository carRepository) {
        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
    }

    public byte[] generateReceipt(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Uhifadhi haukupatikana."));

        Car car = carRepository.findById(booking.getCarId()).orElse(null);
        String carName = car != null ? car.getName() : "Gari #" + booking.getCarId();

        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, outputStream);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD, new Color(13, 35, 58));
        Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
        Font bodyFont = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.DARK_GRAY);
        Font labelFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(13, 35, 58));

        Paragraph title = new Paragraph("Kukodisha Gari Zanzibar", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(5);
        document.add(title);

        Paragraph subtitle = new Paragraph("Risiti ya Malipo", new Font(Font.HELVETICA, 14, Font.NORMAL, Color.GRAY));
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        document.add(subtitle);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(20);

        addRow(table, "Nambari ya Uhifadhi:", String.valueOf(booking.getId()), labelFont, bodyFont);
        addRow(table, "Jina la Mteja:", booking.getCustomerName(), labelFont, bodyFont);
        addRow(table, "Barua Pepe:", booking.getCustomerEmail(), labelFont, bodyFont);
        addRow(table, "Gari:", carName, labelFont, bodyFont);
        addRow(table, "Tarehe ya Kuchukua:", formatDate(booking.getPickupDate()), labelFont, bodyFont);
        addRow(table, "Tarehe ya Kurudisha:", formatDate(booking.getReturnDate()), labelFont, bodyFont);
        addRow(table, "Dereva:", booking.getWithDriver() ? "Ndiyo" : "Hapana", labelFont, bodyFont);
        addRow(table, "Jumla ya Malipo:", "TZS " + String.format("%,.0f", booking.getTotalAmount()), labelFont, bodyFont);

        document.add(table);

        PdfPTable footer = new PdfPTable(1);
        footer.setWidthPercentage(100);
        PdfPCell footerCell = new PdfPCell(new Phrase("Asante kwa kuchagua Kukodisha Gari Zanzibar!", headerFont));
        footerCell.setBackgroundColor(new Color(13, 35, 58));
        footerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        footerCell.setPadding(10);
        footer.addCell(footerCell);
        document.add(footer);

        document.close();
        return outputStream.toByteArray();
    }

    private void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(8);
        labelCell.setBackgroundColor(new Color(245, 247, 250));

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(8);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private String formatDate(java.time.LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
