package com.mrmautocare.controller;

import com.mrmautocare.entity.SparePart;
import com.mrmautocare.service.SparePartService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/spare-parts")
public class SparePartController {
    private final SparePartService service;
    public SparePartController(SparePartService service) { this.service = service; }
    @GetMapping public String list(@RequestParam(required = false) String q, Model model) { base(model, "Spare Parts"); model.addAttribute("items", service.findAll(q)); model.addAttribute("q", q); return "spare-parts/list"; }
    @GetMapping("/new") public String create(Model model) { base(model, "New Spare Part"); model.addAttribute("part", new SparePart()); return "spare-parts/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model model) { base(model, "Edit Spare Part"); model.addAttribute("part", service.findById(id)); return "spare-parts/form"; }
    @PostMapping("/save") public String save(@Valid @ModelAttribute("part") SparePart part, BindingResult result, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) { base(model, part.getId() == null ? "New Spare Part" : "Edit Spare Part"); return "spare-parts/form"; }
        service.save(part); flash.addFlashAttribute("success", "Spare part saved successfully."); return "redirect:/spare-parts";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id, RedirectAttributes flash) { service.delete(id); flash.addFlashAttribute("success", "Spare part deleted."); return "redirect:/spare-parts"; }
    private void base(Model model, String title) { model.addAttribute("pageTitle", title); model.addAttribute("activePage", "spare-parts"); }
}
