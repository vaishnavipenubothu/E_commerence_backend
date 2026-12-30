package com.hcl.productapi.controller;

import com.hcl.productapi.dto.FakeStoreProductDTO;
import com.hcl.productapi.dto.ProductResponseDTO;
import com.hcl.productapi.service.FakeStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * "FakeStore API task": endpoints that talk to the public
 * https://fakestoreapi.com third-party API.
 */
@RestController
@RequestMapping("/api/fakestore")
@RequiredArgsConstructor
public class FakeStoreController {

    private final FakeStoreService fakeStoreService;

    // Raw passthrough of all FakeStore products
    @GetMapping("/products")
    public ResponseEntity<List<FakeStoreProductDTO>> getAllFakeStoreProducts() {
        return ResponseEntity.ok(fakeStoreService.fetchAllProductsFromFakeStore());
    }

    // Raw passthrough of a single FakeStore product
    @GetMapping("/products/{id}")
    public ResponseEntity<FakeStoreProductDTO> getFakeStoreProductById(@PathVariable Long id) {
        return ResponseEntity.ok(fakeStoreService.fetchProductFromFakeStore(id));
    }

    // Import every FakeStore product into our own database (available afterwards via /api/products)
    @PostMapping("/import")
    public ResponseEntity<List<ProductResponseDTO>> importFakeStoreProducts() {
        return ResponseEntity.ok(fakeStoreService.importProductsFromFakeStore());
    }
}
