package com.ecommerce.app.service;

import com.ecommerce.app.dto.CartDTO;
import com.ecommerce.app.dto.CartItemDTO;
import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.entity.CartItem;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get cart for current user
     * Auto-creates cart if user doesn't have one
     *
     * @param email the user's email from authentication
     * @return CartDTO with all cart details
     */
    public CartDTO getCart(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        Cart cart = getOrCreateCart(user);
        return convertToCartDTO(cart);
    }

    /**
     * Get existing cart or create new one for user
     * Helper method for internal use
     *
     * @param user the user entity
     * @return Cart entity (existing or newly created)
     */
    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
            .orElseGet(() -> {
                Cart newCart = new Cart();
                newCart.setUser(user);
                newCart.setCreatedAt(LocalDateTime.now());
                newCart.setUpdatedAt(LocalDateTime.now());
                return cartRepository.save(newCart);
            });
    }

    /**
     * Convert Cart entity to CartDTO
     * Calculates total items and total price
     */
    private CartDTO convertToCartDTO(Cart cart) {
        List<CartItemDTO> items = cart.getCartItems().stream()
            .map(this::convertToCartItemDTO)
            .collect(Collectors.toList());

        return new CartDTO(cart.getId(), items);
    }

    /**
     * Convert CartItem entity to CartItemDTO
     * Includes product information and subtotal
     */
    private CartItemDTO convertToCartItemDTO(CartItem item) {
        return new CartItemDTO(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getImageUrl(),
            item.getPriceAtAddition(),
            item.getQuantity()
        );
    }
}
