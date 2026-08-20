package com.mrmautocare.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Pattern INVOICE_ITEM_DELETE = Pattern.compile("^/invoices/(\\d+)/items/[^/]+/delete/?$");
    private static final Pattern ENTITY_DELETE = Pattern.compile("^(/[^/]+)/[^/]+/delete/?$");

    @ExceptionHandler(ResourceNotFoundException.class)
    public String notFound(ResourceNotFoundException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("status", 404);
        model.addAttribute("error", "Not Found");
        model.addAttribute("message", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler({BusinessRuleException.class, DataIntegrityViolationException.class})
    public String businessError(RuntimeException ex, Model model, HttpServletResponse response,
                                HttpServletRequest request, RedirectAttributes flash) {
        String message = ex instanceof BusinessRuleException
                ? ex.getMessage()
                : "This record is linked to other data and cannot be deleted.";
        if ("POST".equalsIgnoreCase(request.getMethod()) && request.getServletPath().matches(".*/delete/?$")) {
            flash.addFlashAttribute("errorMessage", message);
            return "redirect:" + deleteReturnPath(request.getServletPath());
        }
        response.setStatus(HttpServletResponse.SC_CONFLICT);
        model.addAttribute("status", 409);
        model.addAttribute("error", "Operation could not be completed");
        model.addAttribute("message", message);
        return "error/500";
    }

    private String deleteReturnPath(String path) {
        Matcher invoiceItem = INVOICE_ITEM_DELETE.matcher(path);
        if (invoiceItem.matches()) return "/invoices/" + invoiceItem.group(1);
        Matcher entity = ENTITY_DELETE.matcher(path);
        return entity.matches() ? entity.group(1) : "/";
    }

    @ExceptionHandler(Exception.class)
    public String unexpected(Exception ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        model.addAttribute("status", 500);
        model.addAttribute("error", "Unexpected Error");
        model.addAttribute("message", ex.getMessage() == null ? "An unexpected error occurred." : ex.getMessage());
        return "error/500";
    }
}
