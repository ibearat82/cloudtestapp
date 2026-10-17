package com.gcu.cloudtestapp.controller;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.service.PurchaseOrderService;
import com.gcu.cloudtestapp.service.VendorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home page: a small dashboard with counts and the most recent orders.
 */
@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private final VendorService vendorService;
    private final PurchaseOrderService purchaseOrderService;

    public HomeController(VendorService vendorService, PurchaseOrderService purchaseOrderService) {
        this.vendorService = vendorService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping("/")
    public String home(Model model) {
        logger.info("Entering HomeController.home()");
        model.addAttribute("vendorCount", vendorService.count());
        model.addAttribute("orderCount", purchaseOrderService.count());
        model.addAttribute("openCount", purchaseOrderService.countByStatus(PoStatus.OPEN));
        model.addAttribute("openTotal", purchaseOrderService.openTotal());
        model.addAttribute("recentOrders",
                purchaseOrderService.findAll().stream().limit(5).toList());
        logger.info("Exiting HomeController.home()");
        return "index";
    }
}
