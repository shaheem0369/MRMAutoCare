package com.mrmautocare.controller;

import com.mrmautocare.entity.Invoice;
import com.mrmautocare.entity.InvoiceItem;
import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.service.JobCardService;
import com.mrmautocare.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/invoices")
public class InvoiceController {
    private final InvoiceService service;
    private final InvoiceItemService items;
    private final PaymentService payments;
    private final ServiceBookingService bookings;
    private final CustomerService customers;
    private final SparePartService parts;
    private final JobCardService jobCards;
    private final JobCardInvoiceService jobCardInvoices;

    public InvoiceController(InvoiceService service, InvoiceItemService items, PaymentService payments,
                             ServiceBookingService bookings, CustomerService customers, SparePartService parts,
                             JobCardService jobCards, JobCardInvoiceService jobCardInvoices) {
        this.service = service; this.items = items; this.payments = payments;
        this.bookings = bookings; this.customers = customers; this.parts = parts;
        this.jobCards = jobCards; this.jobCardInvoices = jobCardInvoices;
    }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Invoices"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "invoices/list"; }
    @GetMapping("/new") public String create(@RequestParam(required = false) Long bookingId,
                                             @RequestParam(required = false) String jobCardId,
                                             Model model, RedirectAttributes flash) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNo("INV-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + System.currentTimeMillis() % 100000);
        if (jobCardId != null && !jobCardId.isBlank()) {
            JobCard jobCard = jobCards.findById(jobCardId);
            bookingId = jobCard.getBookingId();
            var existing = service.findByBookingId(bookingId);
            if (existing.isPresent()) {
                flash.addFlashAttribute("errorMessage", "An invoice already exists for this job card's booking.");
                return "redirect:/invoices/" + existing.get().getId();
            }
            invoice.setSubtotal(jobCard.getPartsTotal());
            addJobCardContext(model, jobCard);
        }
        if (bookingId != null) { var booking = bookings.findById(bookingId); invoice.setBookingId(bookingId); invoice.setCustomerId(booking.getCustomerId()); }
        base(model, "New Invoice"); model.addAttribute("invoice", invoice); lookups(model); return "invoices/form";
    }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Invoice"); model.addAttribute("invoice", service.findById(id)); lookups(model); return "invoices/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute Invoice invoice, BindingResult result,
                                             @RequestParam(required = false) String jobCardId,
                                             Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            base(model, invoice.getId() == null ? "New Invoice" : "Edit Invoice");
            if (jobCardId != null && !jobCardId.isBlank()) addJobCardContext(model, jobCards.findById(jobCardId));
            lookups(model); return "invoices/form";
        }
        Invoice saved = jobCardInvoices.save(invoice, jobCardId);
        flash.addFlashAttribute("success", jobCardId == null || jobCardId.isBlank()
                ? "Invoice saved successfully."
                : "Invoice created with the spare parts and total from the job card.");
        return "redirect:/invoices/" + saved.getId();
    }
    @GetMapping("/{id}") public String detail(@PathVariable Long id, Model model) { detailModel(id, model); return "invoices/detail"; }
    @GetMapping("/{id}/print") public String print(@PathVariable Long id, Model model) { detailModel(id, model); return "invoices/print"; }
    @PostMapping("/{invoiceId}/items") public String addItem(@PathVariable Long invoiceId, @Valid @ModelAttribute("newItem") InvoiceItem item,
                                                              BindingResult result, Model model, RedirectAttributes flash) {
        item.setInvoiceId(invoiceId);
        if (result.hasErrors()) { detailModel(invoiceId, model); model.addAttribute("newItem", item); return "invoices/detail"; }
        items.save(item); flash.addFlashAttribute("success", "Invoice item added and totals recalculated."); return "redirect:/invoices/" + invoiceId;
    }
    @PostMapping("/{invoiceId}/items/{itemId}/delete") public String deleteItem(@PathVariable Long invoiceId, @PathVariable Long itemId, RedirectAttributes flash) { items.delete(itemId); flash.addFlashAttribute("success", "Invoice item removed."); return "redirect:/invoices/" + invoiceId; }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Invoice deleted."); return "redirect:/invoices"; }
    private void detailModel(Long id, Model model) {
        Invoice invoice = service.findById(id); base(model, "Invoice " + invoice.getInvoiceNo()); model.addAttribute("invoice", invoice);
        model.addAttribute("invoiceItems", items.findByInvoice(id)); model.addAttribute("payments", payments.findByInvoice(id));
        if (!model.containsAttribute("newItem")) { InvoiceItem item = new InvoiceItem(); item.setInvoiceId(id); model.addAttribute("newItem", item); }
        model.addAttribute("parts", parts.findAll(null));
    }
    private void lookups(Model model) { model.addAttribute("bookings", bookings.findAll(null)); model.addAttribute("customers", customers.findAll(null)); }
    private void addJobCardContext(Model model, JobCard jobCard) { model.addAttribute("sourceJobCard", jobCard); model.addAttribute("jobCardId", jobCard.getId()); }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "invoices"); }
}
