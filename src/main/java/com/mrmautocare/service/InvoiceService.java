package com.mrmautocare.service;

import com.mrmautocare.entity.Invoice;
import com.mrmautocare.entity.ServiceBooking;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.repository.CustomerRepository;
import com.mrmautocare.repository.InvoiceRepository;
import com.mrmautocare.repository.ServiceBookingRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class InvoiceService {
    private final InvoiceRepository repository;
    private final ServiceBookingRepository bookingRepository;
    private final CustomerRepository customerRepository;

    public InvoiceService(InvoiceRepository repository, ServiceBookingRepository bookingRepository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
    }
    public List<Invoice> findAll(String query) {
        if (query == null || query.isBlank()) return repository.findAll();
        return repository.findByInvoiceNoContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByInvoiceDateDesc(query, query);
    }
    public Invoice findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice " + id + " was not found.")); }
    public Optional<Invoice> findByBookingId(Long bookingId) { return repository.findByBookingId(bookingId); }
    public boolean exists(Long id) { return id != null && repository.existsById(id); }
    @Transactional public Invoice save(Invoice invoice) {
        ServiceBooking booking = bookingRepository.findById(invoice.getBookingId()).orElseThrow(() -> new BusinessRuleException("Select an existing Oracle booking."));
        if (!customerRepository.existsById(invoice.getCustomerId())) throw new BusinessRuleException("Select an existing Oracle customer.");
        if (!booking.getCustomerId().equals(invoice.getCustomerId())) throw new BusinessRuleException("Invoice customer must match the booking customer.");
        if (invoice.getId() != null) invoice.preserveAuditFrom(findById(invoice.getId()));
        invoice.calculateTotal();
        return repository.save(invoice);
    }
    @Transactional public void updateTotals(Long invoiceId, BigDecimal subtotal) {
        Invoice invoice = findById(invoiceId);
        invoice.setSubtotal(subtotal);
        invoice.calculateTotal();
        repository.save(invoice);
    }
    @Transactional public void delete(Long id) {
        try { repository.delete(findById(id)); repository.flush(); }
        catch (DataIntegrityViolationException ex) { throw new BusinessRuleException("Remove invoice payments before deleting this invoice."); }
    }
    public long count() { return repository.count(); }
    public long countUnpaid() { return repository.countByStatus("UNPAID") + repository.countByStatus("PARTIALLY_PAID"); }
}
