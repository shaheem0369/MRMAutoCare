package com.mrmautocare.controller;

import com.mrmautocare.mongodb.document.TechnicianNote;
import com.mrmautocare.mongodb.service.JobCardService;
import com.mrmautocare.mongodb.service.TechnicianNoteService;
import com.mrmautocare.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/technician-notes")
public class TechnicianNoteController {
    private final TechnicianNoteService service; private final JobCardService jobCards; private final TechnicianService technicians;
    public TechnicianNoteController(TechnicianNoteService service,JobCardService jobCards,TechnicianService technicians){this.service=service;this.jobCards=jobCards;this.technicians=technicians;}
    @GetMapping public String list(@RequestParam(required=false)String q,Model model){base(model,"Technician Notes");model.addAttribute("items",service.findAll(q));model.addAttribute("q",q);return "technician-notes/list";}
    @GetMapping("/new") public String create(@RequestParam(required=false)String jobCardId,Model model){TechnicianNote note=new TechnicianNote();note.setJobCardId(jobCardId);base(model,"New Technician Note");model.addAttribute("technicianNote",note);lookups(model);return "technician-notes/form";}
    @GetMapping("/{id}/edit") public String edit(@PathVariable String id,Model model){base(model,"Edit Technician Note");model.addAttribute("technicianNote",service.findById(id));lookups(model);return "technician-notes/form";}
    @PostMapping("/save") public String save(@Valid @ModelAttribute TechnicianNote technicianNote,BindingResult result,Model model,RedirectAttributes flash){if(result.hasErrors()){base(model,technicianNote.getId()==null?"New Technician Note":"Edit Technician Note");lookups(model);return "technician-notes/form";}service.save(technicianNote);flash.addFlashAttribute("success","Technician note saved in MongoDB.");return "redirect:/technician-notes";}
    @PostMapping("/{id}/delete")public String delete(@PathVariable String id,RedirectAttributes flash){service.delete(id);flash.addFlashAttribute("success","Technician note deleted.");return "redirect:/technician-notes";}
    private void lookups(Model model){model.addAttribute("jobCards",jobCards.findAll(null));model.addAttribute("technicians",technicians.findActive());}
    private void base(Model model,String title){model.addAttribute("pageTitle",title);model.addAttribute("activePage","technician-notes");}
}
