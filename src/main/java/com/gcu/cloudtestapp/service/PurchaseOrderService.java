package com.gcu.cloudtestapp.service;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
import com.gcu.cloudtestapp.repository.PurchaseOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for purchase orders (Create, Read, Update, Delete).
 */
@Service
public class PurchaseOrderService {


    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public List<PurchaseOrder> findAll() {
        List<PurchaseOrder> orders = purchaseOrderRepository.findAllByOrderByOrderDateDescIdDesc();
        return orders;
    }

    public List<PurchaseOrder> findByVendor(Long vendorId) {
        List<PurchaseOrder> orders = purchaseOrderRepository.findByVendorIdOrderByOrderDateDesc(vendorId);
        return orders;
    }

    public Optional<PurchaseOrder> findById(Long id) {
        Optional<PurchaseOrder> order = purchaseOrderRepository.findById(id);
        return order;
    }

    /** True if another PO (not this one) already uses the PO number. */
    public boolean isPoNumberTaken(String poNumber, Long currentId) {
        if (poNumber == null) {
            return false;
        }
        return currentId == null
                ? purchaseOrderRepository.existsByPoNumber(poNumber.trim())
                : purchaseOrderRepository.existsByPoNumberAndIdNot(poNumber.trim(), currentId);
    }

    @Transactional
    public PurchaseOrder save(PurchaseOrder order) {
        order.setPoNumber(order.getPoNumber().trim().toUpperCase());
        PurchaseOrder saved = purchaseOrderRepository.save(order);
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        purchaseOrderRepository.deleteById(id);
    }

    public long count() {
        return purchaseOrderRepository.count();
    }

    public long countByStatus(PoStatus status) {
        return purchaseOrderRepository.countByStatus(status);
    }

    public BigDecimal openTotal() {
        BigDecimal total = purchaseOrderRepository.sumAmountByStatus(PoStatus.OPEN);
        return total == null ? BigDecimal.ZERO : total;
    }
}
