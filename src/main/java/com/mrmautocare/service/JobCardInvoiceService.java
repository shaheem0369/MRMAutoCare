package com.mrmautocare.service;

import com.mrmautocare.entity.Invoice;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.service.JobCardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class JobCardInvoiceService {
    private final InvoiceService invoices;
    private final InvoiceItemService invoiceItems;
    private final JobCardService jobCards;

    public JobCardInvoiceService(InvoiceService invoices, InvoiceItemService invoiceItems, JobCardService jobCards) {
        this.invoices = invoices;
        this.invoiceItems = invoiceItems;
        this.jobCards = jobCards;
    }

    @Transactional
    public Invoice save(Invoice invoice, String jobCardId) {
        boolean importParts = invoice.getId() == null && jobCardId != null && !jobCardId.isBlank();
        JobCard jobCard = null;
        if (importParts) {
            jobCard = jobCards.findById(jobCardId);
            if (!Objects.equals(jobCard.getBookingId(), invoice.getBookingId())) {
                throw new BusinessRuleException("The invoice booking must match the selected job card.");
            }
            invoice.setSubtotal(jobCard.getPartsTotal());
        }
        Invoice saved = invoices.save(invoice);
        if (importParts) invoiceItems.importJobCardParts(saved.getId(), jobCard.getParts());
        return invoices.findById(saved.getId());
    }
}
