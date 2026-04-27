package com.shopflow.service;

import com.shopflow.dto.request.CartItemRequest;
import com.shopflow.dto.response.*;
import com.shopflow.entity.*;
import com.shopflow.exception.*;
import com.shopflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    @Transactional
    public CartResponse getOrCreateCart(User user) {
        Cart cart = cartRepository.findByCustomerId(user.getId())
                .orElseGet(() -> cartRepository.save(
                        Cart.builder().customer(user)
                                .dateModification(LocalDateTime.now()).build()));
        return toResponse(cart);
    }

    @Transactional
    public CartResponse addItem(User user, CartItemRequest request) {
        Cart cart = cartRepository.findByCustomerId(user.getId())
                .orElseGet(() -> cartRepository.save(
                        Cart.builder().customer(user)
                                .dateModification(LocalDateTime.now()).build()));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé"));

        if (product.getStock() < request.getQuantite()) {
            throw new BadRequestException("Stock insuffisant");
        }

        cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(request.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.setQuantite(item.getQuantite() + request.getQuantite()),
                        () -> cart.getItems().add(CartItem.builder()
                                .cart(cart).product(product)
                                .quantite(request.getQuantite()).build())
                );

        cart.setDateModification(LocalDateTime.now());
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(User user, Long itemId) {
        Cart cart = cartRepository.findByCustomerId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Panier non trouvé"));
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse applyCoupon(User user, String code) {
        Cart cart = cartRepository.findByCustomerId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Panier non trouvé"));
        Coupon coupon = couponRepository.findByCodeAndActifTrue(code)
                .orElseThrow(() -> new BadRequestException("Code promo invalide"));
        cart.setCoupon(coupon);
        return toResponse(cartRepository.save(cart));
    }

    private CartResponse toResponse(Cart cart) {
        double sousTotal = cart.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrix() * i.getQuantite()).sum();
        double remise = 0;
        if (cart.getCoupon() != null) {
            Coupon c = cart.getCoupon();
            remise = c.getType().name().equals("PERCENT")
                    ? sousTotal * c.getValeur() / 100 : c.getValeur();
        }
        double frais = sousTotal > 50 ? 0 : 5.99;
        double total = sousTotal - remise + frais;

        return CartResponse.builder()
                .id(cart.getId())
                .items(cart.getItems().stream().map(i -> CartItemResponse.builder()
                        .id(i.getId())
                        .productId(i.getProduct().getId())
                        .productNom(i.getProduct().getNom())
                        .prix(i.getProduct().getPrix())
                        .quantite(i.getQuantite())
                        .sousTotal(i.getProduct().getPrix() * i.getQuantite())
                        .build()).collect(Collectors.toList()))
                .sousTotal(sousTotal)
                .remise(remise)
                .fraisLivraison(frais)
                .totalTTC(total)
                .couponCode(cart.getCoupon() != null ? cart.getCoupon().getCode() : null)
                .build();
    }
}
