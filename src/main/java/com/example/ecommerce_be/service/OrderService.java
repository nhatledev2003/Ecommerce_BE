package com.example.ecommerce_be.service;


import com.example.ecommerce_be.dto.OrderDTO;
import com.example.ecommerce_be.model.*;
import com.example.ecommerce_be.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private StockRepository  stockRepository;
    @Autowired
    private DiscountCodeRepository discountCodeRepository;
    public List<Order> getAllOrders() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createAt"));
    }

    public List<Order> getOrdersByUserIdAndStatus(long userId, EOrderStatus status) {
        return orderRepository.getOrdersByUserIdAndStatus(userId, status);
    }

    public Order getOrderById(long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));
    }

    public List<OrderDetail> getOrderDetailByOrderId(int orderId) {
        return orderDetailRepository.getOrderDetailByOrderId(orderId);
    }

    public List<Order> getOrdersByUserId(long userId) {
        return orderRepository.findByUserId(userId, Sort.by(Sort.Direction.DESC, "id"));
    }

    public Order changeOrderStatus(long orderId, EOrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    public long checkoutOrder(OrderDTO orderDTO, long userId) throws RuntimeException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found!"));

        if (cart.getCartDetails().isEmpty()) {
            throw new RuntimeException("There is no item in cart!");
        }

        double totalPrice = cart.getCartDetails().stream()
                .mapToDouble(cartDetail -> cartDetail.getQuantity() * cartDetail.getProduct().getPrice())
                .sum();

        double finalPrice = totalPrice;

        // 🔽 Apply discount if code is present in OrderDTO or Cart
        String discountCode = orderDTO.getDiscountCode() != null && !orderDTO.getDiscountCode().isEmpty()
                ? orderDTO.getDiscountCode()
                : cart.getDiscountCode(); // Fallback to cart's discount code

        if (discountCode != null && !discountCode.isEmpty()) {
            Optional<DiscountCode> discountOpt = discountCodeRepository.findByCode(discountCode);
            if (discountOpt.isPresent()) {
                DiscountCode discount = discountOpt.get();
                double discountAmount = totalPrice * (discount.getPercentage() / 100.0);
                finalPrice -= discountAmount;
            } else {
                throw new RuntimeException("Invalid discount code.");
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setReceiverName(orderDTO.getReceiverName());
        order.setReceiverAddress(orderDTO.getReceiverAddress());
        order.setReceiverPhone(orderDTO.getReceiverPhone());
        order.setTotalPrice(finalPrice);
        order.setStatus(EOrderStatus.PENDING);

        order = orderRepository.save(order);

        for (CartDetail cartDetail : cart.getCartDetails()) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(order);
            orderDetail.setProduct(cartDetail.getProduct());
            orderDetail.setQuantity(cartDetail.getQuantity());
            orderDetail.setPrice(cartDetail.getProduct().getPrice());
            orderDetail.setSize(cartDetail.getSize());
            orderDetail.setColor(cartDetail.getColor());
            orderDetailRepository.save(orderDetail);

            Product product = cartDetail.getProduct();
            Stock stock = stockRepository.findByProductIdAndColorAndSize(
                    product.getId(), cartDetail.getColor(), cartDetail.getSize());

            if (stock == null) {
                throw new RuntimeException("Product with color " + cartDetail.getColor() + " and size " + cartDetail.getSize() + " not found");
            }

            if (stock.getQuantity() < cartDetail.getQuantity()) {
                throw new RuntimeException("Not enough stock. Requested: " + cartDetail.getQuantity() + ", Available: " + stock.getQuantity());
            }

            stock.setQuantity(stock.getQuantity() - cartDetail.getQuantity());
            stockRepository.save(stock);
            productRepository.save(product);
        }

        cart.getCartDetails().clear();
        cart.setDiscountCode(null); // Clear discount code after checkout
        cartRepository.save(cart);

        return order.getId();
    }
    public Order checkoutOrder2(OrderDTO orderDTO, long userId) throws RuntimeException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found!"));

        if (cart.getCartDetails().isEmpty()) {
            throw new RuntimeException("There is no item in cart!");
        }

        double totalPrice = cart.getCartDetails().stream()
                .mapToDouble(cartDetail -> cartDetail.getQuantity() * cartDetail.getProduct().getPrice())
                .sum();

        double finalPrice = totalPrice;

        // 🔽 Apply discount if code is present in OrderDTO or Cart
        String discountCode = orderDTO.getDiscountCode() != null && !orderDTO.getDiscountCode().isEmpty()
                ? orderDTO.getDiscountCode()
                : cart.getDiscountCode(); // Fallback to cart's discount code

        if (discountCode != null && !discountCode.isEmpty()) {
            Optional<DiscountCode> discountOpt = discountCodeRepository.findByCode(discountCode);
            if (discountOpt.isPresent()) {
                DiscountCode discount = discountOpt.get();
                double discountAmount = totalPrice * (discount.getPercentage() / 100.0);
                finalPrice -= discountAmount;
            } else {
                throw new RuntimeException("Invalid discount code.");
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setReceiverName(orderDTO.getReceiverName());
        order.setReceiverAddress(orderDTO.getReceiverAddress());
        order.setReceiverPhone(orderDTO.getReceiverPhone());
        order.setTotalPrice(finalPrice);
        order.setStatus(EOrderStatus.PENDING);
        order = orderRepository.save(order);

        for (CartDetail cartDetail : cart.getCartDetails()) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(order);
            orderDetail.setProduct(cartDetail.getProduct());
            orderDetail.setQuantity(cartDetail.getQuantity());
            orderDetail.setPrice(cartDetail.getProduct().getPrice());
            orderDetail.setSize(cartDetail.getSize());
            orderDetail.setColor(cartDetail.getColor());
            orderDetailRepository.save(orderDetail);

            Product product = cartDetail.getProduct();
            Stock stock = stockRepository.findByProductIdAndColorAndSize(
                    product.getId(), cartDetail.getColor(), cartDetail.getSize());

            if (stock == null) {
                throw new RuntimeException("Product with color " + cartDetail.getColor() + " and size " + cartDetail.getSize() + " not found");
            }

            if (stock.getQuantity() < cartDetail.getQuantity()) {
                throw new RuntimeException("Not enough stock. Requested: " + cartDetail.getQuantity() + ", Available: " + stock.getQuantity());
            }

            stock.setQuantity(stock.getQuantity() - cartDetail.getQuantity());
            stockRepository.save(stock);
            productRepository.save(product);
        }

        cart.getCartDetails().clear();
        cart.setDiscountCode(null); // Clear discount code after checkout
        cartRepository.save(cart);

        return order;
    }
    public Order cancelOrder(long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found!"));

        order.setStatus(EOrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}