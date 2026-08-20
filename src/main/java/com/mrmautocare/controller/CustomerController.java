package com.mrmautocare.controller;

import com.mrmautocare.entity.Customer;
import com.mrmautocare.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        String query = q == null ? "" : q.trim();
        List<Customer> items = service.findAll(query);
        base(model, "Customers");
        model.addAttribute("items", items);
        model.addAttribute("q", query);
        model.addAttribute("totalCustomers", service.count());
        model.addAttribute("resultCount", items.size());
        model.addAttribute("completeProfiles", items.stream().filter(Customer::isProfileComplete).count());
        return "customers/list";
    }
    @GetMapping("/new") public String create(Model model) { base(model, "New Customer"); model.addAttribute("customer", new Customer()); return "customers/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Customer"); model.addAttribute("customer", service.findById(id)); return "customers/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute Customer customer, BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasFieldErrors("email") && service.emailInUse(customer.getEmail(), customer.getId())) {
            result.rejectValue("email", "customer.email.duplicate", "A customer with this email address already exists.");
        }
        if (result.hasErrors()) { base(model, customer.getId() == null ? "New Customer" : "Edit Customer"); return "customers/form"; }
        service.save(customer); flash.addFlashAttribute("success", "Customer saved successfully."); return "redirect:/customers";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Customer deleted."); return "redirect:/customers"; }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "customers"); }
}
