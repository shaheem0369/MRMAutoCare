package com.mrmautocare.controller;

import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.service.JobCardService;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/job-cards")
public class JobCardController {
    private final JobCardService service;
    private final VehicleService vehicles; private final ServiceBookingService bookings; private final SparePartService parts;
    public JobCardController(JobCardService service, VehicleService vehicles, ServiceBookingService bookings, SparePartService parts) { this.service=service; this.vehicles=vehicles; this.bookings=bookings; this.parts=parts; }
    @GetMapping public String list(@RequestParam(required=false) String q, Model model) { base(model,"Job Cards"); model.addAttribute("items",service.findAll(q)); model.addAttribute("q",q); return "job-cards/list"; }
    @GetMapping("/new") public String create(@RequestParam(required=false) Long bookingId, Model model) { JobCard card=new JobCard(); card.setBookingId(bookingId); card.setOpenedAt(LocalDateTime.now().withSecond(0).withNano(0)); if(bookingId!=null){var b=bookings.findById(bookingId); card.setVehicleId(b.getVehicleId()); card.setTitle(b.getServiceType());} base(model,"New Job Card"); model.addAttribute("jobCard",card); lookups(model); return "job-cards/form"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable String id,Model model){base(model,"Edit Job Card");model.addAttribute("jobCard",service.findById(id));lookups(model);return "job-cards/form";}
    @PostMapping("/save") public String save(@Valid @ModelAttribute JobCard jobCard,BindingResult result,Model model,RedirectAttributes flash){
        if(!result.hasErrors()){
            try{service.save(jobCard);flash.addFlashAttribute("success","Job card saved with a spare-parts total of LKR "+jobCard.getPartsTotal()+".");return "redirect:/job-cards";}
            catch(BusinessRuleException ex){result.rejectValue("parts","jobCard.parts",ex.getMessage());}
        }
        base(model,jobCard.getId()==null?"New Job Card":"Edit Job Card");lookups(model);return "job-cards/form";
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable String id,RedirectAttributes flash){return deleteById(id,flash);}
    @PostMapping("/delete") public String deleteByQuery(@RequestParam(defaultValue = "") String id,RedirectAttributes flash){return deleteById(id,flash);}
    private String deleteById(String id,RedirectAttributes flash){service.delete(id);flash.addFlashAttribute("success","Job card deleted.");return "redirect:/job-cards";}
    private void lookups(Model model){model.addAttribute("vehicles",vehicles.findAll(null));model.addAttribute("bookings",bookings.findAll(null));model.addAttribute("spareParts",parts.findAll(null));}
    private void base(Model model,String title){model.addAttribute("pageTitle",title);model.addAttribute("activePage","job-cards");}
}
