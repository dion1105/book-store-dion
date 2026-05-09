package com.bookstore.service;

import com.bookstore.model.*;
import com.bookstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order createOrder(String username, Map<Long, Integer> cartItems) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
                .user(user)
                .status("PENDING")
                .totalAmount(BigDecimal.ZERO)
                .build();

        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : cartItems.entrySet()) {
            Book book = bookRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Book not found"));

            int qty = entry.getValue();
            if (book.getQuantity() < qty) {
                throw new RuntimeException("Không đủ số lượng sách: " + book.getTitle());
            }

            book.setQuantity(book.getQuantity() - qty);
            bookRepository.save(book);

            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(qty));
            total = total.add(itemTotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .book(book)
                    .quantity(qty)
                    .price(book.getPrice())
                    .build();
            items.add(item);
        }

        orderItemRepository.saveAll(items);
        order.setTotalAmount(total);
        order.setStatus("PAID");
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public long countAll() {
        return orderRepository.count();
    }
}
