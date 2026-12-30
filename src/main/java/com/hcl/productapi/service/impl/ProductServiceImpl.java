package com.hcl.productapi.service.impl;

import com.hcl.productapi.dto.PagedResponseDTO;
import com.hcl.productapi.dto.ProductRequestDTO;
import com.hcl.productapi.dto.ProductResponseDTO;
import com.hcl.productapi.entity.Product;
import com.hcl.productapi.exception.ResourceNotFoundException;
import com.hcl.productapi.repository.ProductRepository;
import com.hcl.productapi.service.ProductMapper;
import com.hcl.productapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO requestDTO) {
        Product product = productMapper.toEntity(requestDTO);
        Product saved = productRepository.save(product);
        return productMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<ProductResponseDTO> getAllProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(pageable);
        Page<ProductResponseDTO> dtoPage = productPage.map(productMapper::toResponseDto);
        return PagedResponseDTO.fromPage(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return productMapper.toResponseDto(product);
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        Product existing = findProductOrThrow(id);
        productMapper.updateEntityFromDto(requestDTO, existing);
        Product updated = productRepository.save(existing);
        return productMapper.toResponseDto(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        Product existing = findProductOrThrow(id);
        productRepository.delete(existing);
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forProduct(id));
    }
}
