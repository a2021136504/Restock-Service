package com.restockservice;

import com.restockservice.client.InventoryClient;
import com.restockservice.exception.BusinessException;
import com.restockservice.exception.InventoryUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs without Eureka or inventory: the inventory call is replaced by a mock. */
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class RestockServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryClient inventoryClient;

    private String body(String sku, int quantity) {
        return "{\"skuCode\":\"" + sku + "\",\"quantity\":" + quantity + "}";
    }

    @Test
    void createsRestockWhenInventoryConfirms() throws Exception {
        when(inventoryClient.restock("iphone13_mini", 20)).thenReturn(120);

        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                        .content(body("iphone13_mini", 20)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.skuCode").value("iphone13_mini"))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.newStockLevel").value(120))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void unknownSkuIs404AndNothingIsRecorded() throws Exception {
        when(inventoryClient.restock(eq("ghost"), any()))
                .thenThrow(new BusinessException(HttpStatus.NOT_FOUND, "Unknown SKU: ghost"));

        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                        .content(body("ghost", 5)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Unknown SKU: ghost"));

        mockMvc.perform(get("/api/restocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.skuCode=='ghost')]").isEmpty());
    }

    @Test
    void invalidQuantityIs400() throws Exception {
        when(inventoryClient.restock(eq("iphone13_mini"), eq(0)))
                .thenThrow(new BusinessException(HttpStatus.BAD_REQUEST, "Invalid quantity: 0"));

        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                        .content(body("iphone13_mini", 0)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingSkuIs400WithoutCallingInventory() throws Exception {
        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryClient);
    }

    @Test
    void listsNewestFirst() throws Exception {
        when(inventoryClient.restock("first", 1)).thenReturn(1);
        when(inventoryClient.restock("second", 2)).thenReturn(3);

        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                .content(body("first", 1))).andExpect(status().isCreated());
        Thread.sleep(5);
        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                .content(body("second", 2))).andExpect(status().isCreated());

        mockMvc.perform(get("/api/restocks"))
                .andExpect(jsonPath("$[0].skuCode").value("second"))
                .andExpect(jsonPath("$[1].skuCode").value("first"));
    }

    @Test
    void inventoryDownIs503AndNothingIsRecorded() throws Exception {
        when(inventoryClient.restock(eq("down-sku"), any()))
                .thenThrow(new InventoryUnavailableException("Inventory is unavailable", new RuntimeException()));

        mockMvc.perform(post("/api/restocks").contentType(MediaType.APPLICATION_JSON)
                        .content(body("down-sku", 5)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/api/restocks"))
                .andExpect(jsonPath("$[?(@.skuCode=='down-sku')]").isEmpty());
    }
}