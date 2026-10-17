package com.gcu.cloudtestapp.controller;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Purchase order pages: list (Read), add/edit form (Create/Update) and delete (Delete).
 */
@Controller
@RequestMapping("/orders")
public class PurchaseOrderController {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseOrderController.class);

    private final PurchaseOrderService purchaseOrderService;
    private final VendorService vendorService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService, VendorService vendorService) {
        this.purchaseOrderService = purchaseOrderService;
        this.vendorService = vendorService;
    }

    /** Dropdown data shared by the form views. */
    @ModelAttribute
    public void formOptions(Model model) {
        model.addAttribute("statuses", PoStatus.values());
    }

    @GetMapping
    public String list(Model model) {
        logger.info("Entering PurchaseOrderController.list()");
        model.addAttribute("orders", purchaseOrderService.findAll());
        return "orders/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long vendorId, Model model,
                             RedirectAttributes redirect) {
        logger.info("Entering PurchaseOrderController.createForm() vendorId={}", vendorId);
        if (vendorService.count() == 0) {
            redirect.addFlashAttribute("error", "Add a vendor before creating a purchase order.");
            return "redirect:/vendors/new";
        }
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderDate(LocalDate.now());
        if (vendorId != null) {
            vendorService.findById(vendorId).ifPresent(order::setVendor);
        }
        model.addAttribute("order", order);
        model.addAttribute("vendors", vendorService.findAll());
        return "orders/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        logger.info("Entering PurchaseOrderController.editForm() id={}", id);
        return purchaseOrderService.findById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    model.addAttribute("vendors", vendorService.findAll());
                    return "orders/form";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("error", "Purchase order not found.");
                    return "redirect:/orders";
                });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("order") PurchaseOrder order, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        logger.info("Entering PurchaseOrderController.save() {}", order);
        if (purchaseOrderService.isPoNumberTaken(order.getPoNumber(), order.getId())) {
            result.rejectValue("poNumber", "duplicate", "That PO number is already in use");
        }
        if (result.hasErrors()) {
            logger.warn("PurchaseOrderController.save() validation failed: {} errors", result.getErrorCount());
            model.addAttribute("vendors", vendorService.findAll());
            return "orders/form";
        }
        boolean isNew = order.getId() == null;
        PurchaseOrder saved = purchaseOrderService.save(order);
        redirect.addFlashAttribute("success",
                "PO " + saved.getPoNumber() + " was " + (isNew ? "created." : "updated."));
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        logger.info("Entering PurchaseOrderController.delete() id={}", id);
        purchaseOrderService.delete(id);
        redirect.addFlashAttribute("success", "Purchase order was deleted.");
        return "redirect:/orders";
    }
}
