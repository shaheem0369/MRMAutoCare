package com.mrmautocare.controller;

import com.mrmautocare.mongodb.service.*;
import com.mrmautocare.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.function.LongSupplier;

@Controller
public class HomeController {
    private final CustomerService customers;
    private final VehicleService vehicles;
    private final ServiceBookingService bookings;
    private final SparePartService parts;
    private final InvoiceService invoices;
    private final JobCardService jobCards;
    private final ComplaintFeedbackService complaints;
    private final DiagnosticSummaryService diagnostics;

    public HomeController(CustomerService customers, VehicleService vehicles, ServiceBookingService bookings,
                          SparePartService parts, InvoiceService invoices, JobCardService jobCards,
                          ComplaintFeedbackService complaints, DiagnosticSummaryService diagnostics) {
        this.customers = customers; this.vehicles = vehicles; this.bookings = bookings;
        this.parts = parts; this.invoices = invoices; this.jobCards = jobCards;
        this.complaints = complaints; this.diagnostics = diagnostics;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("customerCount", safe(customers::count));
        model.addAttribute("vehicleCount", safe(vehicles::count));
        model.addAttribute("todayBookings", safe(bookings::countToday));
        model.addAttribute("openJobCards", safe(jobCards::countOpen));
        model.addAttribute("lowStockParts", safe(parts::countLowStock));
        model.addAttribute("unpaidInvoices", safe(invoices::countUnpaid));
        model.addAttribute("openComplaints", safe(complaints::countOpenComplaints));
        model.addAttribute("diagnosticAlerts", safe(diagnostics::countAttention));
        try { model.addAttribute("recentBookings", bookings.recent()); } catch (Exception ex) { model.addAttribute("recentBookings", java.util.List.of()); }
        try { model.addAttribute("recentJobCards", jobCards.recent()); } catch (Exception ex) { model.addAttribute("recentJobCards", java.util.List.of()); }
        return "dashboard";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About");
        model.addAttribute("activePage", "about");
        return "about";
    }

    private long safe(LongSupplier supplier) {
        try { return supplier.getAsLong(); } catch (Exception ex) { return 0; }
    }
}
