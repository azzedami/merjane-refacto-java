package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;

/**
 * NORMAL products: sold while in stock, otherwise the customer is told the replenishment delay.
 */
@Component
@RequiredArgsConstructor
public class NormalProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.NORMAL;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInStock()) {
            product.removeOneUnitFromStock();
        } else if (product.hasLeadTime()) {
            notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
        }
    }
}
