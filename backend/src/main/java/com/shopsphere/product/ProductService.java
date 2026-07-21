package com.shopsphere.product;

import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.config.AppProperties;
import com.shopsphere.product.dto.ProductResponse;
import com.shopsphere.storage.StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository products;
    private final StorageService storage;
    private final String placeholderUrl;

    public ProductService(ProductRepository products, StorageService storage, AppProperties props) {
        this.products = products;
        this.storage = storage;
        this.placeholderUrl = props.storage().placeholderUrl();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(String category, String search) {
        return products.search(emptyToNull(category), emptyToNull(search))
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return ProductResponse.from(findByIdOrThrow(id));
    }

    @Transactional
    public ProductResponse create(String name, String description, BigDecimal price,
                                  String category, Integer stock, MultipartFile image) {
        String imageUrl = (image != null && !image.isEmpty()) ? storage.upload(image) : placeholderUrl;
        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .category(category)
                .image(imageUrl)
                .stock(stock == null ? 0 : stock)
                .build();
        return ProductResponse.from(products.save(product));
    }

    @Transactional
    public ProductResponse update(UUID id, String name, String description, BigDecimal price,
                                  String category, Integer stock, MultipartFile image) {
        Product product = findByIdOrThrow(id);
        if (name != null) {
            product.setName(name);
        }
        if (description != null) {
            product.setDescription(description);
        }
        if (price != null) {
            product.setPrice(price);
        }
        if (category != null) {
            product.setCategory(category);
        }
        if (stock != null) {
            product.setStock(stock);
        }
        if (image != null && !image.isEmpty()) {
            product.setImage(storage.upload(image));
        }
        return ProductResponse.from(products.save(product));
    }

    @Transactional
    public void delete(UUID id) {
        if (!products.existsById(id)) {
            throw new ResourceNotFoundException("Product not found");
        }
        products.deleteById(id);
    }

    private Product findByIdOrThrow(UUID id) {
        return products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
