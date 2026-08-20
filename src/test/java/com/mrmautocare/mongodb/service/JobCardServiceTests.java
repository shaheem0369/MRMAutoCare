package com.mrmautocare.mongodb.service;

import com.mrmautocare.entity.SparePart;
import com.mrmautocare.mongodb.document.JobCard;
import com.mrmautocare.mongodb.document.JobCardPart;
import com.mrmautocare.mongodb.repository.JobCardRepository;
import com.mrmautocare.repository.SparePartRepository;
import com.mrmautocare.service.OracleReferenceValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class JobCardServiceTests {

    @Test
    void convertsBlankFormIdToNullSoMongoGeneratesANewId() {
        JobCard card = new JobCard();

        card.setId("   ");

        assertThat(card.getId()).isNull();
    }

    @Test
    void validatesBookingAndVehicleReferencesBeforeSavingMongoDocument() {
        JobCardRepository repository = mock(JobCardRepository.class);
        OracleReferenceValidator references = mock(OracleReferenceValidator.class);
        SparePartRepository spareParts = mock(SparePartRepository.class);
        JobCardService service = new JobCardService(repository, references, spareParts);
        JobCard card = new JobCard();
        card.setVehicleId(1001L);
        card.setBookingId(1001L);
        card.setTitle("Full service");
        when(repository.save(card)).thenReturn(card);

        JobCard saved = service.save(card);

        verify(references).vehicle(1001L);
        verify(references).booking(1001L);
        verify(repository).save(card);
        assertSame(card, saved);
    }

    @Test
    void copiesTrustedOraclePartPricesAndCalculatesTheJobTotal() {
        JobCardRepository repository = mock(JobCardRepository.class);
        OracleReferenceValidator references = mock(OracleReferenceValidator.class);
        SparePartRepository spareParts = mock(SparePartRepository.class);
        JobCardService service = new JobCardService(repository, references, spareParts);
        SparePart part = new SparePart();
        part.setId(501L);
        part.setPartCode("FILTER-01");
        part.setPartName("Oil filter");
        part.setUnitPrice(new BigDecimal("3250.00"));
        part.setQuantityInStock(8);
        JobCardPart selection = new JobCardPart();
        selection.setSparePartId(501L);
        selection.setQuantity(2);
        JobCard card = new JobCard();
        card.setVehicleId(1001L);
        card.setBookingId(1001L);
        card.setTitle("Oil service");
        card.setParts(List.of(selection));
        when(spareParts.findById(501L)).thenReturn(Optional.of(part));
        when(repository.save(card)).thenReturn(card);

        service.save(card);

        assertThat(card.getPartsTotal()).isEqualByComparingTo("6500.00");
        assertThat(card.getParts().get(0).getPartCode()).isEqualTo("FILTER-01");
        assertThat(card.getParts().get(0).getUnitPrice()).isEqualByComparingTo("3250.00");
    }
}
