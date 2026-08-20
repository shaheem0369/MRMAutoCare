package com.mrmautocare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAYMENT")
public class Payment extends BaseOracleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @SequenceGenerator(name = "payment_seq", sequenceName = "SEQ_PAYMENT", allocationSize = 1)
    @Column(name = "payment_id")
    private Long id;

    @NotNull @Positive
    @Column(name = "invoice_id", nullable = false)
    private Long invoiceId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id", insertable = false, updatable = false)
    private Invoice invoice;

    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate = LocalDateTime.now();

    @NotNull @DecimalMin(value = "0.01")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "CASH|CARD|BANK_TRANSFER|ONLINE")
    @Column(name = "payment_method", nullable = false, length = 20)
    private String paymentMethod = "CASH";

    @Size(max = 80)
    @Column(name = "reference_no", unique = true, length = 80)
    private String referenceNo;

    @NotBlank
    @Pattern(regexp = "PENDING|COMPLETED|FAILED|REFUNDED")
    @Column(name = "status", nullable = false, length = 20)
    private String status = "COMPLETED";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getInvoiceId() { return invoiceId; }
    public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo == null || referenceNo.isBlank() ? null : referenceNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
