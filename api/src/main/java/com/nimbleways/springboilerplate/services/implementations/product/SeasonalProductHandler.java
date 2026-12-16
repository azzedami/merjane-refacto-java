package com.nimbleways.springboilerplate.services.implementations.product;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.entities.ProductType;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

import lombok.RequiredArgsConstructor;

/**
 * SEASONAL products: sold while in season and in stock. Otherwise:
 * <ul>
 *     <li>if replenishment would arrive after the end of the season, the product becomes unavailable;</li>
 *     <li>if the season has not started yet, the customer is told it is out of stock;</li>
 *     <li>otherwise the customer is told the replenishment delay.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class SeasonalProductHandler implements ProductOrderHandler {

    private final NotificationService notificationService;

    @Override
    public ProductType supportedType() {
        return ProductType.SEASONAL;
    }

    @Override
    public void handle(Product product, LocalDate orderDate) {
        if (product.isInSeasonOn(orderDate) && product.isInStock()) {
            product.removeOneUnitFromStock();
        } else if (product.wouldBeRestockedAfterSeasonEnd(orderDate)) {
            notificationService.sendOutOfStockNotification(product.getName());
            product.markAsOutOfStock();
        } else if (product.isSeasonUpcomingOn(orderDate)) {
            notificationService.sendOutOfStockNotification(product.getName());
        } else {
            notificationService.sendDelayNotification(product.getLeadTime(), product.getName());
        }
    }
}
