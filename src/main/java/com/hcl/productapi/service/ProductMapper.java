package com.hcl.productapi.service;

import com.hcl.productapi.dto.FakeStoreProductDTO;
import com.hcl.productapi.dto.ProductRequestDTO;
import com.hcl.productapi.dto.ProductResponseDTO;
import com.hcl.productapi.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDTO dto) {
        return Product.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .category(dto.getCategory())
                .image(dto.getImage())
                .rating(dto.getRating())
                .ratingCount(dto.getRatingCount())
                .build();
    }

    public void updateEntityFromDto(ProductRequestDTO dto, Product product) {
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setCategory(dto.getCategory());
        product.setImage(dto.getImage());
        product.setRating(dto.getRating());
        product.setRatingCount(dto.getRatingCount());
    }

    public ProductResponseDTO toResponseDto(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .title(product.getTitle())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .image(product.getImage())
                .rating(product.getRating())
                .ratingCount(product.getRatingCount())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public Product fromFakeStoreDto(FakeStoreProductDTO dto) {
        return Product.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .category(dto.getCategory())
                .image(dto.getImage())
                .rating(dto.getRating() != null ? dto.getRating().getRate() : null)
                .ratingCount(dto.getRating() != null ? dto.getRating().getCount() : null)
                .build();
    }
}
