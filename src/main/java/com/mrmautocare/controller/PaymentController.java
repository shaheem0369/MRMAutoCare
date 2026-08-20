package com.mrmautocare.controller;

import com.mrmautocare.entity.Payment;
import com.mrmautocare.service.InvoiceService;
import com.mrmautocare.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;
    private final InvoiceService invoices;
    public PaymentController(PaymentService service, InvoiceService invoices) { this.service = service; this.invoices = invoices; }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Payments"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "payments/list"; }
    @GetMapping("/new") public String create(@RequestParam(required = false) Long invoiceId, Model model) { Payment payment = new Payment(); payment.setInvoiceId(invoiceId); payment.setPaymentDate(LocalDateTime.now().withSecond(0).withNano(0)); base(model, "Record Payment"); model.addAttribute("payment", payment); lookups(model); return "payments/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Payment"); model.addAttribute("payment", service.findById(id)); lookups(model); return "payments/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute Payment payment, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { base(model, payment.getId() == null ? "Record Payment" : "Edit Payment"); lookups(model); return "payments/form"; }
        Payment saved = service.save(payment); flash.addFlashAttribute("success", "Payment saved and invoice status updated."); return "redirect:/invoices/" + saved.getInvoiceId();
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Payment deleted."); return "redirect:/payments"; }
    private void lookups(Model model) { model.addAttribute("invoices", invoices.findAll(null)); }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "payments"); }
}
