package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.exceptions.OrderNotFoundException;
import com.nimbleways.springboilerplate.services.implementations.product.ProductOrderHandlerRegistry;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductOrderHandlerRegistry productOrderHandlers;
    private final Clock clock;

    @Transactional
    public Order processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        LocalDate orderDate = LocalDate.now(clock);

        for (Product product : order.getItems()) {
            productOrderHandlers.forType(product.getType()).handle(product, orderDate);
            productRepository.save(product);
        }
        return order;
    }
}
