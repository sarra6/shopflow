package com.shopflow.service;

import com.shopflow.dto.request.OrderRequest;
import com.shopflow.dto.response.*;
import com.shopflow.entity.*;
import com.shopflow.entity.enums.OrderStatus;
import com.shopflow.exception.*;
import com.shopflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse createOrder(User user, OrderRequest request) {
        Cart cart = cartRepository.findByCustomerId(user.getId())
                .orElseThrow(() -> new BadRequestException("Panier vide"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Panier vide");
        }

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Adresse non trouvée"));

        // Vérification stock et déduction
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            if (p.getStock() < item.getQuantite()) {
                throw new BadRequestException("Stock insuffisant pour : " + p.getNom());
            }
            p.setStock(p.getStock() - item.getQuantite());
            productRepository.save(p);
        }

        double sousTotal = cart.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrix() * i.getQuantite()).sum();
        double frais = sousTotal > 50 ? 0 : 5.99;

        Order order = Order.builder()
                .customer(user)
                .statut(OrderStatus.PENDING)
                .numeroCommande(generateOrderNumber())
                .adresseLivraison(address)
                .sousTotal(sousTotal)
                .fraisLivraison(frais)
                .totalTTC(sousTotal + frais)
                .dateCommande(LocalDateTime.now())
                .items(cart.getItems().stream().map(i -> OrderItem.builder()
                        .product(i.getProduct())
                        .variant(i.getVariant())
                        .quantite(i.getQuantite())
                        .prixUnitaire(i.getProduct().getPrix())
                        .build()).collect(Collectors.toList()))
                .build();

        order.getItems().forEach(item -> item.setOrder(order));
        Order saved = orderRepository.save(order);

        // Vider le panier
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(User user, Pageable pageable) {
        return orderRepository.findByCustomerId(user.getId(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return toResponse(orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée")));
    }

    @Transactional
    public OrderResponse updateStatus(Long id, String statut) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée"));
        order.setStatut(OrderStatus.valueOf(statut));
        return toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long id, User user) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée"));

        if (!order.getCustomer().getId().equals(user.getId())) {
            throw new UnauthorizedException("Non autorisé");
        }

        if (order.getStatut() != OrderStatus.PENDING && order.getStatut() != OrderStatus.PAID) {
            throw new BadRequestException("Impossible d'annuler cette commande");
        }

        order.setStatut(OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    private String generateOrderNumber() {
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        return "ORD-" + year + "-" + String.format("%05d", new Random().nextInt(99999));
    }

    private OrderResponse toResponse(Order o) {
        return OrderResponse.builder()
                .id(o.getId())
                .numeroCommande(o.getNumeroCommande())
                .statut(o.getStatut().name())
                .sousTotal(o.getSousTotal())
                .fraisLivraison(o.getFraisLivraison())
                .totalTTC(o.getTotalTTC())
                .dateCommande(o.getDateCommande())
                .items(o.getItems().stream().map(i -> OrderItemResponse.builder()
                        .productId(i.getProduct().getId())
                        .productNom(i.getProduct().getNom())
                        .quantite(i.getQuantite())
                        .prixUnitaire(i.getPrixUnitaire())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
