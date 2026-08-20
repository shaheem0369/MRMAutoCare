package com.mrmautocare.controller;

import com.mrmautocare.mongodb.document.DiagnosticSummary;
import com.mrmautocare.mongodb.service.DiagnosticSummaryService;
import com.mrmautocare.mongodb.service.JobCardService;
import com.mrmautocare.service.ServiceBookingService;
import com.mrmautocare.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/diagnostics")
public class DiagnosticController {
    private final DiagnosticSummaryService service; private final VehicleService vehicles; private final ServiceBookingService bookings; private final JobCardService jobCards;
    public DiagnosticController(DiagnosticSummaryService service,VehicleService vehicles,ServiceBookingService bookings,JobCardService jobCards){this.service=service;this.vehicles=vehicles;this.bookings=bookings;this.jobCards=jobCards;}
    @GetMapping public String list(@RequestParam(required=false)String q,Model model){base(model,"Diagnostics");model.addAttribute("items",service.findAll(q));model.addAttribute("q",q);return "diagnostics/list";}
    @GetMapping("/new")public String create(@RequestParam(required=false)Long bookingId,Model model){DiagnosticSummary summary=new DiagnosticSummary();summary.setBookingId(bookingId);if(bookingId!=null)summary.setVehicleId(bookings.findById(bookingId).getVehicleId());base(model,"New Diagnostic Summary");model.addAttribute("diagnostic",summary);lookups(model);return "diagnostics/form";}
    @GetMapping("/{id}/edit")public String edit(@PathVariable String id,Model model){base(model,"Edit Diagnostic Summary");model.addAttribute("diagnostic",service.findById(id));lookups(model);return "diagnostics/form";}
    @PostMapping("/save")public String save(@Valid @ModelAttribute("diagnostic")DiagnosticSummary diagnostic,BindingResult result,Model model,RedirectAttributes flash){if(result.hasErrors()){base(model,diagnostic.getId()==null?"New Diagnostic Summary":"Edit Diagnostic Summary");lookups(model);return "diagnostics/form";}service.save(diagnostic);flash.addFlashAttribute("success","Diagnostic summary saved in MongoDB.");return "redirect:/diagnostics";}
    @PostMapping("/{id}/delete")public String delete(@PathVariable String id,RedirectAttributes flash){service.delete(id);flash.addFlashAttribute("success","Diagnostic summary deleted.");return "redirect:/diagnostics";}
    private void lookups(Model model){model.addAttribute("vehicles",vehicles.findAll(null));model.addAttribute("bookings",bookings.findAll(null));model.addAttribute("jobCards",jobCards.findAll(null));}
    private void base(Model model,String title){model.addAttribute("pageTitle",title);model.addAttribute("activePage","diagnostics");}
}
