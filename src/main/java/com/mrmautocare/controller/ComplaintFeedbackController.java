package com.mrmautocare.controller;

import com.mrmautocare.mongodb.document.ComplaintFeedback;
import com.mrmautocare.mongodb.service.ComplaintFeedbackService;
import com.mrmautocare.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/complaints")
public class ComplaintFeedbackController {
    private final ComplaintFeedbackService service; private final CustomerService customers; private final VehicleService vehicles; private final ServiceBookingService bookings;
    public ComplaintFeedbackController(ComplaintFeedbackService service,CustomerService customers,VehicleService vehicles,ServiceBookingService bookings){this.service=service;this.customers=customers;this.vehicles=vehicles;this.bookings=bookings;}
    @GetMapping public String list(@RequestParam(required=false)String q,Model model){base(model,"Complaints & Feedback");model.addAttribute("items",service.findAll(q));model.addAttribute("q",q);return "complaints/list";}
    @GetMapping("/new")public String create(Model model){base(model,"New Complaint or Feedback");model.addAttribute("complaint",new ComplaintFeedback());lookups(model);return "complaints/form";}
    @GetMapping("/{id}/edit")public String edit(@PathVariable String id,Model model){base(model,"Edit Complaint or Feedback");model.addAttribute("complaint",service.findById(id));lookups(model);return "complaints/form";}
    @PostMapping("/save")public String save(@Valid @ModelAttribute("complaint")ComplaintFeedback complaint,BindingResult result,Model model,RedirectAttributes flash){if(result.hasErrors()){base(model,complaint.getId()==null?"New Complaint or Feedback":"Edit Complaint or Feedback");lookups(model);return "complaints/form";}service.save(complaint);flash.addFlashAttribute("success","Complaint or feedback saved in MongoDB.");return "redirect:/complaints";}
    @PostMapping("/{id}/delete")public String delete(@PathVariable String id,RedirectAttributes flash){service.delete(id);flash.addFlashAttribute("success","Complaint or feedback deleted.");return "redirect:/complaints";}
    private void lookups(Model model){model.addAttribute("customers",customers.findAll(null));model.addAttribute("vehicles",vehicles.findAll(null));model.addAttribute("bookings",bookings.findAll(null));}
    private void base(Model model,String title){model.addAttribute("pageTitle",title);model.addAttribute("activePage","complaints");}
}
