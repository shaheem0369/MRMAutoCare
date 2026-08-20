package com.mrmautocare.controller;

import com.mrmautocare.entity.Vehicle;
import com.mrmautocare.service.CustomerService;
import com.mrmautocare.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {
    private final VehicleService service;
    private final CustomerService customers;
    public VehicleController(VehicleService service, CustomerService customers) { this.service = service; this.customers = customers; }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Vehicles"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "vehicles/list"; }
    @GetMapping("/new") public String create(Model model) { base(model, "Register Vehicle"); model.addAttribute("vehicle", new Vehicle()); lookups(model); return "vehicles/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Vehicle"); model.addAttribute("vehicle", service.findById(id)); lookups(model); return "vehicles/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute Vehicle vehicle, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { base(model, vehicle.getId() == null ? "Register Vehicle" : "Edit Vehicle"); lookups(model); return "vehicles/form"; }
        service.save(vehicle); flash.addFlashAttribute("success", "Vehicle saved successfully."); return "redirect:/vehicles";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Vehicle deleted."); return "redirect:/vehicles"; }
    private void lookups(Model model) { model.addAttribute("customers", customers.findAll(null)); }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "vehicles"); }
}
