package com.mrmautocare.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceCalculationTests {

    @Test
    void calculatesInvoiceTotalFromSubtotalTaxAndDiscount() {
        Invoice invoice = new Invoice();
        invoice.setSubtotal(new BigDecimal("10000.00"));
        invoice.setTaxAmount(new BigDecimal("1800.00"));
        invoice.setDiscountAmount(new BigDecimal("800.00"));

        invoice.calculateTotal();

        assertEquals(new BigDecimal("11000.00"), invoice.getTotalAmount());
    }

    @Test
    void calculatesInvoiceItemLineTotal() {
        InvoiceItem item = new InvoiceItem();
        item.setQuantity(3);
        item.setUnitPrice(new BigDecimal("4250.00"));

        item.calculateLineTotal();

        assertEquals(new BigDecimal("12750.00"), item.getLineTotal());
    }
}
