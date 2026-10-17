package com.gcu.cloudtestapp;

import com.gcu.cloudtestapp.model.PoStatus;
import com.gcu.cloudtestapp.model.PurchaseOrder;
import com.gcu.cloudtestapp.model.Vendor;
import com.gcu.cloudtestapp.repository.PurchaseOrderRepository;
import com.gcu.cloudtestapp.repository.VendorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Walks through Create, Read, Update and Delete for vendors and purchase orders
 * through the real web pages.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CrudFlowTests {

    @Autowired MockMvc mvc;
    @Autowired VendorRepository vendors;
    @Autowired PurchaseOrderRepository orders;

    @BeforeEach
    void clean() {
        orders.deleteAll();
        vendors.deleteAll();
    }

    @Test
    void vendorCrud() throws Exception {
        // Create
        mvc.perform(post("/vendors/save")
                        .param("name", "Test Vendor").param("email", "a@b.com")
                        .param("city", "Mesa").param("state", "az"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/vendors"));
        Vendor v = vendors.findAll().get(0);
        assertThat(v.getState()).isEqualTo("AZ");

        // Read
        mvc.perform(get("/vendors")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Vendor")));
        mvc.perform(get("/vendors/" + v.getId())).andExpect(status().isOk())
                .andExpect(content().string(containsString("a@b.com")));

        // Update
        mvc.perform(post("/vendors/save").param("id", v.getId().toString())
                        .param("name", "Renamed Vendor").param("email", "a@b.com"))
                .andExpect(status().is3xxRedirection());
        Vendor updated = vendors.findById(v.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Renamed Vendor");
        assertThat(updated.getCreatedAt()).isNotNull();

        // Delete
        mvc.perform(post("/vendors/" + v.getId() + "/delete")).andExpect(status().is3xxRedirection());
        assertThat(vendors.count()).isZero();
    }

    @Test
    void vendorValidationShowsErrors() throws Exception {
        mvc.perform(post("/vendors/save").param("name", "").param("email", "not-an-email"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vendor name is required")))
                .andExpect(content().string(containsString("Enter a valid email address")));
        assertThat(vendors.count()).isZero();
    }

    @Test
    void purchaseOrderCrud() throws Exception {
        Vendor v = vendors.save(new Vendor("Acme", null, "x@acme.com", null, null, null));

        // Create (vendor bound from its id)
        mvc.perform(post("/orders/save")
                        .param("poNumber", "po-500").param("vendor", v.getId().toString())
                        .param("orderDate", "2026-10-17").param("description", "Bolts")
                        .param("amount", "99.95").param("status", "OPEN"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/orders"));
        PurchaseOrder po = orders.findAll().get(0);
        assertThat(po.getPoNumber()).isEqualTo("PO-500");
        assertThat(po.getVendor().getId()).isEqualTo(v.getId());

        // Read: list, home and edit form (vendor preselected)
        mvc.perform(get("/orders")).andExpect(status().isOk())
                .andExpect(content().string(containsString("PO-500")));
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("$99.95")));
        mvc.perform(get("/orders/" + po.getId() + "/edit")).andExpect(status().isOk())
                .andExpect(content().string(containsString("selected=\"selected\"")));

        // Duplicate PO number is rejected
        mvc.perform(post("/orders/save")
                        .param("poNumber", "PO-500").param("vendor", v.getId().toString())
                        .param("orderDate", "2026-10-17").param("description", "Dup")
                        .param("amount", "1").param("status", "OPEN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("already in use")));

        // Vendor with a PO cannot be deleted
        mvc.perform(post("/vendors/" + v.getId() + "/delete")).andExpect(status().is3xxRedirection());
        assertThat(vendors.count()).isEqualTo(1);

        // Update
        mvc.perform(post("/orders/save").param("id", po.getId().toString())
                        .param("poNumber", "PO-500").param("vendor", v.getId().toString())
                        .param("orderDate", "2026-10-18").param("description", "Bolts and nuts")
                        .param("amount", "120.00").param("status", "RECEIVED"))
                .andExpect(status().is3xxRedirection());
        PurchaseOrder updated = orders.findById(po.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(PoStatus.RECEIVED);
        assertThat(updated.getAmount()).isEqualByComparingTo(new BigDecimal("120.00"));
        assertThat(updated.getOrderDate()).isEqualTo(LocalDate.of(2026, 10, 18));

        // Delete
        mvc.perform(post("/orders/" + po.getId() + "/delete")).andExpect(status().is3xxRedirection());
        assertThat(orders.count()).isZero();
    }
}
