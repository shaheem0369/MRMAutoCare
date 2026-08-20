package com.mrmautocare.service;

import com.mrmautocare.entity.Payment;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.InvoiceRepository;
import com.mrmautocare.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentService {
    private final PaymentRepository repository;
    private final InvoiceRepository invoiceRepository;
    public PaymentService(PaymentRepository repository, InvoiceRepository invoiceRepository) {
        this.repository = repository;
        this.invoiceRepository = invoiceRepository;
    }
    public List<Payment> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByReferenceNoContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByPaymentDateDesc(query, query);
    }
    public List<Payment> findByInvoice(Long invoiceId) { return repository.findByInvoiceIdOrderByPaymentDateDesc(invoiceId); }
    public Payment findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Payment " + id + " was not found.")); }
    @Transactional public Payment save(Payment payment) {
        if (!invoiceRepository.existsById(payment.getInvoiceId())) throw new BusinessRuleException("Select an existing Oracle invoice.");
        if (payment.getId() != null) payment.preserveAuditFrom(findById(payment.getId()));
        return repository.saveAndFlush(payment);
    }
    @Transactional public void delete(Long id) { repository.delete(findById(id)); repository.flush(); }
    public long count() { return repository.count(); }
}
