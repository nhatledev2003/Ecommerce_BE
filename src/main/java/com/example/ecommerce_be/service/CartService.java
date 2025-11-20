package com.example.ecommerce_be.service;


import com.example.ecommerce_be.dto.CartDTO;
import com.example.ecommerce_be.model.Cart;
import com.example.ecommerce_be.model.CartDetail;
import com.example.ecommerce_be.model.Product;
import com.example.ecommerce_be.model.User;
import com.example.ecommerce_be.repository.CartDetailRepository;
import com.example.ecommerce_be.repository.CartRepository;
import com.example.ecommerce_be.repository.ProductRepository;
import com.example.ecommerce_be.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class CartService {
    @Autowired
    UserRepository userRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    CartRepository cartRepository;
    @Autowired
    CartDetailRepository cartDetailRepository;

    public Cart getCartByUserId(long userId) {
        return cartRepository.findByUserId(userId)
                .orElse(null);
    }

    public Cart addToCart(CartDTO cartDTO, long userId) {
        User user = userRepository.findById((long)userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return newCart;
                });

        Product product = productRepository.findById((long)cartDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found! "));
        if(!product.getSizes().contains(cartDTO.getSize()) && !product.getColors().contains(cartDTO.getColor())) {
            new RuntimeException("The size and color are both in this Product");
        }
        Optional<CartDetail> existingDetail = cart.getCartDetails().stream()
                .filter(detail -> detail.getProduct().getId() == cartDTO.getProductId())
                .filter(detail -> Objects.equals(detail.getSize(), cartDTO.getSize()))
                .filter(detail -> Objects.equals(detail.getColor(), cartDTO.getColor()))
                .findFirst();

        if (existingDetail.isPresent()) {
            CartDetail cartDetail = existingDetail.get();
            cartDetail.setQuantity(cartDetail.getQuantity() + cartDTO.getQuantity());
            cartDetail.setSize(cartDTO.getSize());
            cartDetail.setColor(cartDTO.getColor());
        } else {
            CartDetail newDetail = new CartDetail();
            newDetail.setProduct(product);
            newDetail.setQuantity(cartDTO.getQuantity());
            newDetail.setCart(cart);
            newDetail.setSize(cartDTO.getSize());
            newDetail.setColor(cartDTO.getColor());
            cart.getCartDetails().add(newDetail);
        }

        return cartRepository.save(cart);
    }

    public Cart updateCartItemQuantity(long userId, CartDTO cartDTO) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found! "));

        CartDetail cartDetail = cart.getCartDetails().stream()
                .filter(detail -> detail.getProduct().getId() == cartDTO.getProductId())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not found in cart"));

        if (cartDTO.getQuantity() > 0) {
            cartDetail.setQuantity(cartDTO.getQuantity());
        } else {
            cart.getCartDetails().remove(cartDetail);
        }

        return cartRepository.save(cart);
    }

    public void removeCartItem(long cartDetailId) {
        cartDetailRepository.deleteById(cartDetailId);
    }

    public Cart clearCart(long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found!"));

        cart.getCartDetails().clear();
        return cartRepository.save(cart);
    }
}