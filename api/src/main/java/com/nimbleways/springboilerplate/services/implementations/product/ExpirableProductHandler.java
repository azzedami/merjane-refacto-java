package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;

/**
 * EXPIRABLE products: sold while in stock and not expired.
 * Otherwise the customer is notified of the expiration and the product becomes unavailable.
 */
@Component
@RequiredArgsConstructor
public class ExpirableProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.EXPIRABLE;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInStock() && !product.isExpiredOn(orderDate)) {
            product.removeOneUnitFromStock();
        } else {
            notificationService.sendExpirationNotification(product.getName(), product.getExpiryDate());
            product.markAsOutOfStock();
        }
    }
}
