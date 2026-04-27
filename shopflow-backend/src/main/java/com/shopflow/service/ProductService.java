package com.shopflow.service;

import com.shopflow.dto.request.ProductRequest;
import com.shopflow.dto.response.ProductResponse;
import com.shopflow.entity.*;
import com.shopflow.exception.ResourceNotFoundException;
import com.shopflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request, User seller) {
        List<Category> categories = categoryRepository.findAllById(
                request.getCategoryIds() != null ? request.getCategoryIds() : List.of()
        );

        Product product = Product.builder()
                .nom(request.getNom())
                .description(request.getDescription())
                .prix(request.getPrix())
                .prixPromo(request.getPrixPromo())
                .stock(request.getStock())
                .actif(true)
                .dateCreation(LocalDateTime.now())
                .categories(categories)
                .images(request.getImages() != null ? request.getImages() : List.of())
                .build();

        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findByActifTrue(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé"));
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getTopSelling() {
        Pageable topEight = PageRequest.of(0, 8, Sort.by("dateCreation").descending());
        return productRepository.findByActifTrue(topEight)
                .getContent()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé"));

        product.setNom(request.getNom());
        // CORRECTION : Utilise setDescription au lieu de .description()
        product.setDescription(request.getDescription());
        product.setPrix(request.getPrix());
        product.setPrixPromo(request.getPrixPromo());
        product.setStock(request.getStock());

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé"));
        product.setActif(false);
        productRepository.save(product);
    }

    // ✅ CETTE MÉTHODE DOIT ÊTRE À L'INTÉRIEUR DE LA CLASSE
    private ProductResponse toResponse(Product p) {
        Double avg = reviewRepository.calculateAverageRating(p.getId());
        return ProductResponse.builder()
                .id(p.getId())
                .nom(p.getNom())
                .description(p.getDescription())
                .prix(p.getPrix())
                .prixPromo(p.getPrixPromo())
                .stock(p.getStock())
                .actif(p.getActif())
                .dateCreation(p.getDateCreation())
                .categories(p.getCategories().stream()
                        .map(Category::getNom).collect(Collectors.toList()))
                .images(p.getImages())
                .noteMoyenne(avg != null ? avg : 0.0)
                .build();
    }
}