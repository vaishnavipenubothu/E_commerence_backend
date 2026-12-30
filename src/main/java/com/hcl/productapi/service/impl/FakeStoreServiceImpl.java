package com.hcl.productapi.service.impl;

import com.hcl.productapi.dto.FakeStoreProductDTO;
import com.hcl.productapi.dto.ProductResponseDTO;
import com.hcl.productapi.entity.Product;
import com.hcl.productapi.exception.FakeStoreApiException;
import com.hcl.productapi.repository.ProductRepository;
import com.hcl.productapi.service.FakeStoreService;
import com.hcl.productapi.service.ProductMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FakeStoreServiceImpl implements FakeStoreService {

    private final RestTemplate restTemplate;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final String baseUrl;

    public FakeStoreServiceImpl(RestTemplate restTemplate,
                                 ProductRepository productRepository,
                                 ProductMapper productMapper,
                                 @Value("${fakestore.api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.baseUrl = baseUrl;
    }

    @Override
    public List<FakeStoreProductDTO> fetchAllProductsFromFakeStore() {
        String url = baseUrl + "/products";
        try {
            ResponseEntity<FakeStoreProductDTO[]> response =
                    restTemplate.getForEntity(url, FakeStoreProductDTO[].class);
            FakeStoreProductDTO[] body = response.getBody();
            if (response.getStatusCode() != HttpStatus.OK || body == null) {
                throw new FakeStoreApiException("FakeStore API returned an unexpected response for: " + url);
            }
            return Arrays.stream(body).filter(Objects::nonNull).collect(Collectors.toList());
        } catch (RestClientException ex) {
            throw new FakeStoreApiException("Failed to fetch products from FakeStore API", ex);
        }
    }

    @Override
    public FakeStoreProductDTO fetchProductFromFakeStore(Long fakeStoreId) {
        String url = baseUrl + "/products/" + fakeStoreId;
        try {
            FakeStoreProductDTO product = restTemplate.getForObject(url, FakeStoreProductDTO.class);
            if (product == null || product.getId() == null) {
                throw new FakeStoreApiException("FakeStore product not found for id: " + fakeStoreId);
            }
            return product;
        } catch (RestClientException ex) {
            throw new FakeStoreApiException("Failed to fetch product " + fakeStoreId + " from FakeStore API", ex);
        }
    }

    @Override
    @Transactional
    public List<ProductResponseDTO> importProductsFromFakeStore() {
        List<FakeStoreProductDTO> fakeStoreProducts = fetchAllProductsFromFakeStore();
        List<Product> toSave = fakeStoreProducts.stream()
                .map(productMapper::fromFakeStoreDto)
                .collect(Collectors.toList());
        List<Product> saved = productRepository.saveAll(toSave);
        return saved.stream().map(productMapper::toResponseDto).collect(Collectors.toList());
    }
}
