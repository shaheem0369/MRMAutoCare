package com.mrmautocare.controller;

import com.mrmautocare.mongodb.document.ServiceHistoryLog;
import com.mrmautocare.mongodb.service.ServiceHistoryService;
import com.mrmautocare.service.ServiceBookingService;
import com.mrmautocare.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/service-history")
public class ServiceHistoryController {
    private final ServiceHistoryService service; private final VehicleService vehicles; private final ServiceBookingService bookings;
    public ServiceHistoryController(ServiceHistoryService service,VehicleService vehicles,ServiceBookingService bookings){this.service=service;this.vehicles=vehicles;this.bookings=bookings;}
    @GetMapping public String list(@RequestParam(required=false)String q,Model model){base(model,"Service History");model.addAttribute("items",service.findAll(q));model.addAttribute("q",q);return "service-history/list";}
    @GetMapping("/new")public String create(@RequestParam(required=false)Long bookingId,Model model){ServiceHistoryLog log=new ServiceHistoryLog();log.setBookingId(bookingId);if(bookingId!=null){var b=bookings.findById(bookingId);log.setVehicleId(b.getVehicleId());log.setSummary(b.getServiceType());}base(model,"New Service History");model.addAttribute("history",log);lookups(model);return "service-history/form";}
    @GetMapping("/{id}/edit")public String edit(@PathVariable String id,Model model){base(model,"Edit Service History");model.addAttribute("history",service.findById(id));lookups(model);return "service-history/form";}
    @PostMapping("/save")public String save(@Valid @ModelAttribute("history")ServiceHistoryLog history,BindingResult result,Model model,RedirectAttributes flash){if(result.hasErrors()){base(model,history.getId()==null?"New Service History":"Edit Service History");lookups(model);return "service-history/form";}service.save(history);flash.addFlashAttribute("success","Service history saved in MongoDB.");return "redirect:/service-history";}
    @PostMapping("/{id}/delete")public String delete(@PathVariable String id,RedirectAttributes flash){service.delete(id);flash.addFlashAttribute("success","Service history deleted.");return "redirect:/service-history";}
    private void lookups(Model model){model.addAttribute("vehicles",vehicles.findAll(null));model.addAttribute("bookings",bookings.findAll(null));}
    private void base(Model model,String title){model.addAttribute("pageTitle",title);model.addAttribute("activePage","service-history");}
}
