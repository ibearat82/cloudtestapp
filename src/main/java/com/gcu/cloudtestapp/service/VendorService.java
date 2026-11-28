package com.gcu.cloudtestapp.service;

import com.gcu.cloudtestapp.model.Vendor;
import com.gcu.cloudtestapp.repository.PurchaseOrderRepository;
import com.gcu.cloudtestapp.repository.VendorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for vendors (Create, Read, Update, Delete).
 */
@Service
public class VendorService {

    private static final Logger logger = LoggerFactory.getLogger(VendorService.class);

    private final VendorRepository vendorRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public VendorService(VendorRepository vendorRepository, PurchaseOrderRepository purchaseOrderRepository) {
        this.vendorRepository = vendorRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public List<Vendor> findAll() {
        List<Vendor> vendors = vendorRepository.findAllByOrderByNameAsc();
        return vendors;
    }

    public Optional<Vendor> findById(Long id) {
        Optional<Vendor> vendor = vendorRepository.findById(id);
        return vendor;
    }

    @Transactional
    public Vendor save(Vendor vendor) {
        if (vendor.getId() != null) {
            // Keep the original created date when editing
            vendorRepository.findById(vendor.getId())
                    .ifPresent(existing -> vendor.setCreatedAt(existing.getCreatedAt()));
        }
        if (vendor.getState() != null) {
            vendor.setState(vendor.getState().trim().toUpperCase());
        }
        Vendor saved = vendorRepository.save(vendor);
        return saved;
    }

    public long countPurchaseOrders(Long vendorId) {
        return purchaseOrderRepository.countByVendorId(vendorId);
    }

    /**
     * Deletes a vendor only when no purchase orders point to it.
     *
     * @return true if deleted, false if the vendor still has purchase orders
     */
    @Transactional
    public boolean delete(Long id) {
        long poCount = purchaseOrderRepository.countByVendorId(id);
        if (poCount > 0) {
            logger.warn("VendorService.delete() blocked: vendor id={} has {} purchase orders", id, poCount);
            return false;
        }
        vendorRepository.deleteById(id);
        return true;
    }

    public long count() {
        return vendorRepository.count();
    }
}
