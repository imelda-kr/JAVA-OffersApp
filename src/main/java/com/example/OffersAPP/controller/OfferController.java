package com.example.OffersAPP.controller;

import com.example.OffersAPP.dto.OfferDTO;
import com.example.OffersAPP.dto.OfferItemDTO;
import com.example.OffersAPP.model.Offer;
import com.example.OffersAPP.model.OfferItem;
import com.example.OffersAPP.model.OfferStatus;
import com.example.OffersAPP.model.Currency;
import com.example.OffersAPP.service.OfferService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import com.lowagie.text.Chunk;
import com.example.OffersAPP.service.ProductService;
import com.example.OffersAPP.service.ClientService;


/*import za pdf*/

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.IOException;


import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/offers")
public class OfferController {

    private final OfferService offerService;
    private final ProductService productService;
    private final  ClientService clientService;

    public OfferController(OfferService offerService, ClientService clientService,  ProductService productService) {
        this.offerService = offerService;
        this.clientService = clientService;
        this.productService = productService;
    }

    @GetMapping
    public String listOffers(@RequestParam(required = false) String nameClient,
                             @RequestParam(required = false) OfferStatus status,
                             Model model) {

        List<Offer> offers = offerService.getOffers(nameClient, status);

        long acceptedCount = offers.stream()
                .filter(o -> o.getStatus() == OfferStatus.ACCEPTED)
                .count();

        // Računamo sumu SAMO za ponude koje su ACCEPTED
        double totalValueInEur = offers.stream()
                .filter(o -> o.getStatus() == OfferStatus.ACCEPTED) //filter za racunanje total value
                .mapToDouble(o -> {
                    double priceAsDouble = o.getOfferTotalPrice() != null ? o.getOfferTotalPrice().doubleValue() : 0.0;
                    return convertToEur(priceAsDouble, String.valueOf(o.getCurrency()));
                })
                .sum();

        model.addAttribute("offers", offers);
        model.addAttribute("statuses", OfferStatus.values());
        model.addAttribute("selectedClientName", nameClient);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("acceptedCount", acceptedCount);
        model.addAttribute("totalValueEur", totalValueInEur);

        return "offers/list";
    }

    // Pomoćna metoda za konverziju valuta za prikaz ukupnih prihoda od accepted ponuda
    private double convertToEur(double amount, Object currency) {
        if (currency == null) return amount;

        // Pretvaramo valutu u String bez obzira je li Enum ili String
        String currStr = currency.toString().toUpperCase();

        if (currStr.equals("EUR")) return amount;

        return switch (currStr) {
            case "USD" -> amount * 0.94;
            case "GBP" -> amount * 1.20;
            case "BAM", "KM" -> amount * 0.51;
            default -> amount;
        };
    }

    @PostMapping("/create")
    public String createOffer(@ModelAttribute OfferDTO offerDTO) {
        Offer offer = offerService.createOffer(offerDTO);
        return "redirect:/offers/" + offer.getIdOffer();
    }

    @GetMapping("/{offerId}")
    public String viewOffer(@PathVariable Long offerId, Model model) {
        Offer offer = offerService.getOfferById(offerId);
        model.addAttribute("offer", offer);
        model.addAttribute("products", productService.getAllProducts());

        return "offers/detail";
    }

    @PostMapping("/{offerId}/items/add")
    public String addItemToOffer(@PathVariable Long offerId,
                                 @ModelAttribute OfferItemDTO itemDTO) {
        offerService.addItemToOffer(offerId, itemDTO);
        return "redirect:/offers/" + offerId;
    }

    @PostMapping("/items/{itemId}/update")
    public String updateItemQuantity(@PathVariable Long itemId,
                                     @RequestParam int quantity) {
        OfferItem item = offerService.updateItemQuantity(itemId, quantity);
        return "redirect:/offers/" + item.getOffer().getIdOffer();
    }

    @PostMapping("/items/{itemId}/delete")
    public String removeItemFromOffer(@PathVariable Long itemId) {

        OfferItem item = offerService.getItemById(itemId);
        Long offerId = item.getOffer().getIdOffer();

        offerService.removeItemFromOffer(itemId);


        return "redirect:/offers/" + offerId;
    }


    @PostMapping("/{offerId}/status")
    public String changeOfferStatus(@PathVariable Long offerId,
                                    @RequestParam OfferStatus status) {
        offerService.changeOfferStatus(offerId, status);

        return "redirect:/offers";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("offer", new OfferDTO()); // DTO za novu ponudu
        model.addAttribute("clients", clientService.getAllClients()); // lista klijenata za dropdown
        model.addAttribute("currencies", Currency.values()); //za dropdown valute
        return "offers/form";
    }

    @GetMapping("/{id}/pdf")
    public void exportOfferToPdf(@PathVariable Long id, HttpServletResponse response) throws IOException {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=EasyOffer_" + id + ".pdf");

        Offer offer = offerService.getOfferById(id);

        // Postavke margina (lijevo, desno, gore, dolje) - povećane za moderniji izgled
        Document document = new Document(PageSize.A4, 45, 45, 50, 50);
        PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // === DEFINICIJA BOJA I FONTOVA ===
        Color sigonBlue = new Color(0, 153, 255); // Tvoja plava s logotipa
        Color darkSlate = new Color(71, 85, 105); // Tamno siva za tekst
        Color lightGray = new Color(241, 245, 249); // Pozadina zaglavlja tablice

        Font mainTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, sigonBlue);
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkSlate);
        Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, darkSlate);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, darkSlate);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkSlate);
        Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, sigonBlue);

        // === TOP SECTION: LOGO & OFFER INFO ===
        PdfPTable topTable = new PdfPTable(2);
        topTable.setWidthPercentage(100);
        topTable.setWidths(new float[]{3, 2});

        // Lijeva strana: Logo i Brand
        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(Rectangle.NO_BORDER);
        Paragraph brandName = new Paragraph("EasyOffer", mainTitleFont);
        leftCell.addElement(brandName);
        leftCell.addElement(new Paragraph("Digital Solutions Provider", FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY)));
        topTable.addCell(leftCell);

        // Desna strana: Broj ponude i Datum
        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph offerId = new Paragraph("OFFER #" + offer.getIdOffer(), subTitleFont);
        offerId.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(offerId);
        Paragraph date = new Paragraph("Date: " + offer.getCreatedOn().toLocalDate(), FontFactory.getFont(FontFactory.HELVETICA, 9));
        date.setAlignment(Element.ALIGN_RIGHT);
        rightCell.addElement(date);
        topTable.addCell(rightCell);

        document.add(topTable);

        // Separator
        LineSeparator ls = new LineSeparator();
        ls.setLineColor(new Color(226, 232, 240));
        ls.setOffset(-10);
        document.add(new Chunk(ls));
        document.add(new Paragraph(" ")); // Razmak

// === CLIENT & PROVIDER INFO SECTION ===
        PdfPTable clientTable = new PdfPTable(2);
        clientTable.setWidthPercentage(100);
        clientTable.setWidths(new float[]{1, 1}); // Jednaka širina za lijevu i desnu stranu

// Lijeva strana: Ponuditelj (Tvoja firma koja koristi aplikaciju)
        PdfPCell c1 = new PdfPCell();
        c1.setBorder(Rectangle.NO_BORDER);
        c1.addElement(new Paragraph("PREPARED BY:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.GRAY)));
// Ovdje će ići podaci tvoje firme kad ih spojiš na bazu/postavke
        c1.addElement(new Paragraph("[Your Company Name]", boldFont));
// c1.addElement(new Paragraph("Address Info", normalFont)); // Primjer za kasnije
        clientTable.addCell(c1);

// Desna strana: Klijent (Primaoc ponude)
        PdfPCell c2 = new PdfPCell();
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph clientLabel = new Paragraph("CLIENT:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.GRAY));
        clientLabel.setAlignment(Element.ALIGN_RIGHT);
        c2.addElement(clientLabel);

        Paragraph clientName = new Paragraph(offer.getClient().getNameClient(), boldFont);
        clientName.setAlignment(Element.ALIGN_RIGHT);
        c2.addElement(clientName);

        clientTable.addCell(c2);

        document.add(clientTable);
        document.add(new Paragraph(" ")); // Razmak

        // === ITEMS TABLE ===
        // Povećano na 5 stupaca radi nove kolone za jedinicu mjere
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        // Omjeri širina stupaca: Product(3.5), Qty(1.0), Unit(1.0), Unit Price(2.0), Total(2.0)
        table.setWidths(new float[]{3.5f, 1.0f, 1.0f, 2.0f, 2.0f});
        table.setSpacingBefore(20);

        // Table Headers
        addModernHeader(table, "PRODUCT DESCRIPTION", tableHeaderFont, lightGray);
        addModernHeader(table, "QTY", tableHeaderFont, lightGray);
        addModernHeader(table, "UNIT", tableHeaderFont, lightGray);
        addModernHeader(table, "UNIT PRICE", tableHeaderFont, lightGray);
        addModernHeader(table, "TOTAL", tableHeaderFont, lightGray);

        // Table Rows
        for (OfferItem item : offer.getOfferItems()) {
            addModernCell(table, item.getProduct().getProductName(), normalFont, Element.ALIGN_LEFT);
            addModernCell(table, String.valueOf(item.getQuantity()), normalFont, Element.ALIGN_CENTER);
            addModernCell(table, item.getProduct().getMeasureUnit(), normalFont, Element.ALIGN_CENTER);
            addModernCell(table, item.getPricePerUnit() + " " + offer.getCurrency(), normalFont, Element.ALIGN_RIGHT);
            addModernCell(table, item.getTotalPrice() + " " + offer.getCurrency(), boldFont, Element.ALIGN_RIGHT);
        }

        document.add(table);

        // === TOTAL SECTION ===
        PdfPTable totalTable = new PdfPTable(2);
        totalTable.setWidthPercentage(100);
        totalTable.setSpacingBefore(30);
        totalTable.setWidths(new float[]{3, 2});

        PdfPCell empty = new PdfPCell(new Phrase(""));
        empty.setBorder(Rectangle.NO_BORDER);
        totalTable.addCell(empty);

        PdfPCell totalCell = new PdfPCell();
        totalCell.setBorder(Rectangle.TOP);
        totalCell.setBorderColorTop(sigonBlue);
        totalCell.setPaddingTop(10);
        totalCell.addElement(new Paragraph("GRAND TOTAL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.GRAY)));
        Paragraph totalVal = new Paragraph(offer.getOfferTotalPrice() + " " + offer.getCurrency(), totalFont);
        totalCell.addElement(totalVal);
        totalTable.addCell(totalCell);

        document.add(totalTable);

        // === FOOTER ===
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));
        Paragraph footer = new Paragraph("Thank you for your business. This offer is valid for 15 days.",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    // Pomoćna metoda za moderni Header
    private void addModernHeader(PdfPTable table, String text, Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(new Color(226, 232, 240));
        cell.setPadding(10);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    // Pomoćna metoda za modernu Celiju
    private void addModernCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(new Color(248, 250, 252));
        cell.setPadding(10);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    @PostMapping("/{id}/copy")
    public String copyOffer(@PathVariable Long id) {
        offerService.copyOffer(id);
        return "redirect:/offers";
    }

    @PostMapping("/{id}/delete")
    public String deleteOffer(@PathVariable Long id){

        offerService.deleteOffer(id);

        return "redirect:/offers";
    }

}
