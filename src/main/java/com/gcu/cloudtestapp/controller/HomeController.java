package com.gcu.cloudtestapp.controller;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.service.PurchaseOrderService;
import com.gcu.cloudtestapp.service.VendorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home page: a small dashboard with counts and the most recent orders.
 */
@Controller
public class HomeController {


    private final VendorService vendorService;
    private final PurchaseOrderService purchaseOrderService;

    public HomeController(VendorService vendorService, PurchaseOrderService purchaseOrderService) {
        this.vendorService = vendorService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("vendorCount", vendorService.count());
        model.addAttribute("orderCount", purchaseOrderService.count());
        model.addAttribute("openCount", purchaseOrderService.countByStatus(PoStatus.OPEN));
        model.addAttribute("openTotal", purchaseOrderService.openTotal());
        model.addAttribute("recentOrders",
                purchaseOrderService.findAll().stream().limit(5).toList());
        return "index";
    }
}
