package com.mrmautocare.repository;

import com.mrmautocare.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByInvoiceNoContainingIgnoreCaseOrStatusContainingIgnoreCaseOrderByInvoiceDateDesc(String invoiceNo, String status);
    Optional<Invoice> findByBookingId(Long bookingId);
    long countByStatus(String status);
}
