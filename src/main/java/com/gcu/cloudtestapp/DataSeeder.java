package com.gcu.cloudtestapp;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
import com.gcu.cloudtestapp.model.Vendor;
import com.gcu.cloudtestapp.repository.PurchaseOrderRepository;
import com.gcu.cloudtestapp.repository.VendorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Loads a few sample rows the first time the app starts against an empty database,
 * so a fresh cloud deployment has something to show. Turn off with app.seed-data=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final VendorRepository vendorRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public DataSeeder(VendorRepository vendorRepository, PurchaseOrderRepository purchaseOrderRepository) {
        this.vendorRepository = vendorRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Override
    public void run(String... args) {
        if (vendorRepository.count() > 0) {
            logger.info("DataSeeder.run() skipped: database already has data");
            return;
        }
        logger.info("Entering DataSeeder.run(): loading sample vendors and purchase orders");

        Vendor desert = vendorRepository.save(new Vendor("Desert Industrial Supply", "Maria Lopez",
                "mlopez@desertindustrial.example", "602-555-0142", "Phoenix", "AZ"));
        Vendor canyon = vendorRepository.save(new Vendor("Canyon Pipe & Valve", "James Carter",
                "jcarter@canyonpipe.example", "480-555-0188", "Tempe", "AZ"));
        Vendor sonoran = vendorRepository.save(new Vendor("Sonoran Electric Motors", "Priya Shah",
                "pshah@sonoranmotors.example", "520-555-0117", "Tucson", "AZ"));

        purchaseOrderRepository.save(new PurchaseOrder("PO-10001", desert, LocalDate.now().minusDays(12),
                "Stainless steel fittings (box of 50)", new BigDecimal("1245.00"), PoStatus.RECEIVED));
        purchaseOrderRepository.save(new PurchaseOrder("PO-10002", canyon, LocalDate.now().minusDays(6),
                "2-inch PVC ball valves x 20", new BigDecimal("860.40"), PoStatus.OPEN));
        purchaseOrderRepository.save(new PurchaseOrder("PO-10003", sonoran, LocalDate.now().minusDays(3),
                "5 HP motor replacement", new BigDecimal("2310.75"), PoStatus.OPEN));
        purchaseOrderRepository.save(new PurchaseOrder("PO-10004", desert, LocalDate.now().minusDays(1),
                "Safety gloves and goggles", new BigDecimal("318.20"), PoStatus.CLOSED));

        logger.info("Exiting DataSeeder.run(): sample data loaded");
    }
}
