package com.gcu.cloudtestapp.service;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
import com.gcu.cloudtestapp.repository.PurchaseOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(PurchaseOrderService.class);

    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public List<PurchaseOrder> findAll() {
        logger.info("Entering PurchaseOrderService.findAll()");
        List<PurchaseOrder> orders = purchaseOrderRepository.findAllByOrderByOrderDateDescIdDesc();
        logger.info("Exiting PurchaseOrderService.findAll() with {} orders", orders.size());
        return orders;
    }

    public List<PurchaseOrder> findByVendor(Long vendorId) {
        logger.info("Entering PurchaseOrderService.findByVendor() vendorId={}", vendorId);
        List<PurchaseOrder> orders = purchaseOrderRepository.findByVendorIdOrderByOrderDateDesc(vendorId);
        logger.info("Exiting PurchaseOrderService.findByVendor() with {} orders", orders.size());
        return orders;
    }

    public Optional<PurchaseOrder> findById(Long id) {
        logger.info("Entering PurchaseOrderService.findById() id={}", id);
        Optional<PurchaseOrder> order = purchaseOrderRepository.findById(id);
        logger.info("Exiting PurchaseOrderService.findById() found={}", order.isPresent());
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
        logger.info("Entering PurchaseOrderService.save() {}", order);
        order.setPoNumber(order.getPoNumber().trim().toUpperCase());
        PurchaseOrder saved = purchaseOrderRepository.save(order);
        logger.info("Exiting PurchaseOrderService.save() saved id={}", saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        logger.info("Entering PurchaseOrderService.delete() id={}", id);
        purchaseOrderRepository.deleteById(id);
        logger.info("Exiting PurchaseOrderService.delete() id={}", id);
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
