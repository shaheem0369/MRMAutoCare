package com.mrmautocare.service;

import com.mrmautocare.entity.InvoiceItem;
import com.mrmautocare.exception.BusinessRuleException;
import com.mrmautocare.exception.ResourceNotFoundException;
import com.mrmautocare.mongodb.document.JobCardPart;
import com.mrmautocare.repository.InvoiceItemRepository;
import com.mrmautocare.repository.InvoiceRepository;
import com.mrmautocare.repository.SparePartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InvoiceItemService {
    private final InvoiceItemRepository repository;
    private final InvoiceRepository invoiceRepository;
    private final SparePartRepository partRepository;
    private final InvoiceService invoiceService;

    public InvoiceItemService(InvoiceItemRepository repository, InvoiceRepository invoiceRepository,
                              SparePartRepository partRepository, InvoiceService invoiceService) {
        this.repository = repository;
        this.invoiceRepository = invoiceRepository;
        this.partRepository = partRepository;
        this.invoiceService = invoiceService;
    }
    public List<InvoiceItem> findByInvoice(Long invoiceId) { return repository.findByInvoiceIdOrderById(invoiceId); }
    public InvoiceItem findById(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice item " + id + " was not found.")); }
    @Transactional public InvoiceItem save(InvoiceItem item) {
        if (!invoiceRepository.existsById(item.getInvoiceId())) throw new BusinessRuleException("Select an existing invoice.");
        if (item.getSparePartId() != null && !partRepository.existsById(item.getSparePartId())) throw new BusinessRuleException("Select an existing spare part.");
        if (item.getId() != null) item.preserveAuditFrom(findById(item.getId()));
        item.calculateLineTotal();
        InvoiceItem saved = repository.save(item);
        repository.flush();
        recalculate(item.getInvoiceId());
        return saved;
    }
    @Transactional public void delete(Long id) {
        InvoiceItem item = findById(id);
        Long invoiceId = item.getInvoiceId();
        repository.delete(item);
        repository.flush();
        recalculate(invoiceId);
    }
    @Transactional public void importJobCardParts(Long invoiceId, List<JobCardPart> parts) {
        if (!invoiceRepository.existsById(invoiceId)) throw new BusinessRuleException("Select an existing invoice.");
        List<InvoiceItem> imported = new ArrayList<>();
        for (JobCardPart part : parts) {
            if (!partRepository.existsById(part.getSparePartId())) {
                throw new BusinessRuleException("Spare part " + part.getPartCode() + " no longer exists in Oracle.");
            }
            InvoiceItem item = new InvoiceItem();
            item.setInvoiceId(invoiceId);
            item.setSparePartId(part.getSparePartId());
            item.setDescription(part.getPartCode() + " - " + part.getPartName());
            item.setQuantity(part.getQuantity());
            item.setUnitPrice(part.getUnitPrice());
            item.calculateLineTotal();
            imported.add(item);
        }
        repository.saveAll(imported);
        repository.flush();
        recalculate(invoiceId);
    }
    private void recalculate(Long invoiceId) {
        BigDecimal subtotal = repository.findByInvoiceIdOrderById(invoiceId).stream()
                .map(InvoiceItem::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        invoiceService.updateTotals(invoiceId, subtotal);
    }
}
