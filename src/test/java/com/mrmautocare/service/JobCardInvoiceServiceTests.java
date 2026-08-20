package com.mrmautocare.service;

import com.mrmautocare.entity.Invoice;
import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.document.JobCardPart;
import com.mrmautocare.mongodb.service.JobCardService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class JobCardInvoiceServiceTests {

    @Test
    void importsJobCardPartsAndTotalWhenCreatingAnInvoice() {
        InvoiceService invoices = mock(InvoiceService.class);
        InvoiceItemService items = mock(InvoiceItemService.class);
        JobCardService jobCards = mock(JobCardService.class);
        JobCardInvoiceService service = new JobCardInvoiceService(invoices, items, jobCards);

        JobCardPart part = new JobCardPart();
        part.setSparePartId(1001L);
        part.setPartCode("OIL-001");
        part.setPartName("Engine oil");
        part.setQuantity(2);
        part.setUnitPrice(new BigDecimal("4500.00"));
        part.calculateLineTotal();
        JobCard card = new JobCard();
        card.setId("job-1");
        card.setBookingId(1002L);
        card.setParts(List.of(part));
        card.calculatePartsTotal();

        Invoice invoice = new Invoice();
        invoice.setBookingId(1002L);
        Invoice saved = new Invoice();
        saved.setId(2001L);
        when(jobCards.findById("job-1")).thenReturn(card);
        when(invoices.save(invoice)).thenReturn(saved);
        when(invoices.findById(2001L)).thenReturn(saved);

        Invoice result = service.save(invoice, "job-1");

        assertThat(invoice.getSubtotal()).isEqualByComparingTo("9000.00");
        verify(items).importJobCardParts(2001L, card.getParts());
        assertThat(result).isSameAs(saved);
    }
}
