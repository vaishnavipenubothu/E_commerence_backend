package com.hcl.productapi.service;

import com.hcl.productapi.dto.FakeStoreProductDTO;
import com.hcl.productapi.dto.ProductResponseDTO;

import java.util.List;

public interface FakeStoreService {

    /**
     * Calls the public FakeStore API (https://fakestoreapi.com/products) and
     * returns the raw list of products exactly as FakeStore exposes them.
     */
    List<FakeStoreProductDTO> fetchAllProductsFromFakeStore();

    /**
     * Calls the public FakeStore API for a single product by its FakeStore id.
     */
    FakeStoreProductDTO fetchProductFromFakeStore(Long fakeStoreId);

    /**
     * Fetches every product from FakeStore and persists each one into our own
     * Product table (so they become manageable through the CRUD endpoints).
     */
    List<ProductResponseDTO> importProductsFromFakeStore();
}
