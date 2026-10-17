package com.gcu.cloudtestapp.controller;

import com.gcu.cloudtestapp.model.Vendor;
import com.gcu.cloudtestapp.service.PurchaseOrderService;
import com.gcu.cloudtestapp.service.VendorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Vendor pages: list (Read), detail (Read), add/edit form (Create/Update) and delete (Delete).
 */
@Controller
@RequestMapping("/vendors")
public class VendorController {

    private static final Logger logger = LoggerFactory.getLogger(VendorController.class);

    private final VendorService vendorService;
    private final PurchaseOrderService purchaseOrderService;

    public VendorController(VendorService vendorService, PurchaseOrderService purchaseOrderService) {
        this.vendorService = vendorService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping
    public String list(Model model) {
        logger.info("Entering VendorController.list()");
        model.addAttribute("vendors", vendorService.findAll());
        return "vendors/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        logger.info("Entering VendorController.detail() id={}", id);
        return vendorService.findById(id)
                .map(vendor -> {
                    model.addAttribute("vendor", vendor);
                    model.addAttribute("orders", purchaseOrderService.findByVendor(id));
                    return "vendors/detail";
                })
                .orElseGet(() -> notFound(redirect, id));
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        logger.info("Entering VendorController.createForm()");
        model.addAttribute("vendor", new Vendor());
        return "vendors/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        logger.info("Entering VendorController.editForm() id={}", id);
        return vendorService.findById(id)
                .map(vendor -> {
                    model.addAttribute("vendor", vendor);
                    return "vendors/form";
                })
                .orElseGet(() -> notFound(redirect, id));
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("vendor") Vendor vendor, BindingResult result,
                       RedirectAttributes redirect) {
        logger.info("Entering VendorController.save() {}", vendor);
        if (result.hasErrors()) {
            logger.warn("VendorController.save() validation failed: {} errors", result.getErrorCount());
            return "vendors/form";
        }
        boolean isNew = vendor.getId() == null;
        Vendor saved = vendorService.save(vendor);
        redirect.addFlashAttribute("success",
                "Vendor \"" + saved.getName() + "\" was " + (isNew ? "added." : "updated."));
        return "redirect:/vendors";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        logger.info("Entering VendorController.delete() id={}", id);
        if (vendorService.delete(id)) {
            redirect.addFlashAttribute("success", "Vendor was deleted.");
        } else {
            redirect.addFlashAttribute("error",
                    "This vendor still has purchase orders. Delete or reassign them first.");
        }
        return "redirect:/vendors";
    }

    private String notFound(RedirectAttributes redirect, Long id) {
        logger.warn("Vendor id={} not found", id);
        redirect.addFlashAttribute("error", "Vendor not found.");
        return "redirect:/vendors";
    }
}
