package com.hcl.productapi.service;

import com.hcl.productapi.dto.PagedResponseDTO;
import com.hcl.productapi.dto.ProductRequestDTO;
import com.hcl.productapi.dto.ProductResponseDTO;

public interface ProductService {

    ProductResponseDTO createProduct(ProductRequestDTO requestDTO);

    PagedResponseDTO<ProductResponseDTO> getAllProducts(int page, int size, String sortBy, String sortDir);

    ProductResponseDTO getProductById(Long id);

    ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO);

    void deleteProduct(Long id);
}
