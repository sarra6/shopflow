package com.shopflow.service;

import com.shopflow.dto.request.ReviewRequest;
import com.shopflow.dto.response.ReviewResponse;
import com.shopflow.entity.*;
import com.shopflow.exception.*;
import com.shopflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public ReviewResponse addReview(User user, ReviewRequest request) {
        boolean hasPurchased = orderRepository.findByCustomerId(user.getId(),
                        org.springframework.data.domain.Pageable.unpaged()).stream()
                .anyMatch(o -> o.getItems().stream()
                        .anyMatch(i -> i.getProduct().getId().equals(request.getProductId())));

        if (!hasPurchased) {
            throw new BadRequestException("Vous devez acheter ce produit avant de laisser un avis");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé"));

        Review review = Review.builder()
                .customer(user)
                .product(product)
                .note(request.getNote())
                .commentaire(request.getCommentaire())
                .dateCreation(LocalDateTime.now())
                .approuve(false)
                .build();

        return toResponse(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductReviews(Long productId) {
        return reviewRepository.findByProductIdAndApprouveTrue(productId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public ReviewResponse approveReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avis non trouvé"));
        review.setApprouve(true);
        return toResponse(reviewRepository.save(review));
    }

    private ReviewResponse toResponse(Review r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .customerNom(r.getCustomer().getPrenom() + " " + r.getCustomer().getNom())
                .note(r.getNote())
                .commentaire(r.getCommentaire())
                .dateCreation(r.getDateCreation())
                .build();
    }
}
