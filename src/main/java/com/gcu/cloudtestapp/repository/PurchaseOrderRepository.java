package com.gcu.cloudtestapp.repository;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    List<PurchaseOrder> findAllByOrderByOrderDateDescIdDesc();

    List<PurchaseOrder> findByVendorIdOrderByOrderDateDesc(Long vendorId);

    long countByVendorId(Long vendorId);

    long countByStatus(PoStatus status);

    boolean existsByPoNumber(String poNumber);

    boolean existsByPoNumberAndIdNot(String poNumber, Long id);

    /** Total amount for one status; returns null when there are no matching orders. */
    @Query("select sum(p.amount) from PurchaseOrder p where p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") PoStatus status);
}
