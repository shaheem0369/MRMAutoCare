package com.mrmautocare.controller;

import com.mrmautocare.entity.Technician;
import com.mrmautocare.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/technicians")
public class TechnicianController {
    private final TechnicianService service;
    public TechnicianController(TechnicianService service) { this.service = service; }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Technicians"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "technicians/list"; }
    @GetMapping("/new") public String create(Model model) { base(model, "New Technician"); model.addAttribute("technician", new Technician()); return "technicians/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Technician"); model.addAttribute("technician", service.findById(id)); return "technicians/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute Technician technician, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { base(model, technician.getId() == null ? "New Technician" : "Edit Technician"); return "technicians/form"; }
        service.save(technician); flash.addFlashAttribute("success", "Technician saved successfully."); return "redirect:/technicians";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Technician deleted."); return "redirect:/technicians"; }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "technicians"); }
}
