package com.mrmautocare.controller;

import com.mrmautocare.entity.ServiceBooking;
import com.mrmautocare.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/bookings")
public class BookingController {
    private final ServiceBookingService service;
    private final CustomerService customers;
    private final VehicleService vehicles;
    private final TechnicianService technicians;
    public BookingController(ServiceBookingService service, CustomerService customers, VehicleService vehicles, TechnicianService technicians) {
        this.service = service; this.customers = customers; this.vehicles = vehicles; this.technicians = technicians;
    }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Service Bookings"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "bookings/list"; }
    @GetMapping("/new") public String create(Model model) { ServiceBooking booking = new ServiceBooking(); booking.setBookingDate(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0)); base(model, "New Booking"); model.addAttribute("booking", booking); lookups(model); return "bookings/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Booking"); model.addAttribute("booking", service.findById(id)); lookups(model); return "bookings/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute("booking") ServiceBooking booking, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { base(model, booking.getId() == null ? "New Booking" : "Edit Booking"); lookups(model); return "bookings/form"; }
        service.save(booking); flash.addFlashAttribute("success", "Booking saved successfully."); return "redirect:/bookings";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Booking deleted."); return "redirect:/bookings"; }
    private void lookups(Model model) { model.addAttribute("customers", customers.findAll(null)); model.addAttribute("vehicles", vehicles.findAll(null)); model.addAttribute("technicians", technicians.findActive()); }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "bookings"); }
}
