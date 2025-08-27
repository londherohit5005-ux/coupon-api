package com.monkcommerce.coupons.service.discount;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.model.Coupon;

@Component
public class CartWiseStrategy implements DiscountStrategy {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public double calculateDiscount(CartDto cart, Coupon coupon) {
        if (cart.getItems() == null || cart.getItems().isEmpty()) return 0.0;
        try {
            Map<String, Object> details = mapper.readValue(coupon.getDetails(), Map.class);
            double threshold = ((Number) details.getOrDefault("threshold", 0)).doubleValue();
            double discountPercent = ((Number) details.getOrDefault("discountPercent", 0)).doubleValue();

            double cartTotal = cart.getItems().stream()
                    .mapToDouble(i -> i.getPrice() * i.getQuantity())
                    .sum();

            if (cartTotal >= threshold) {
                return (discountPercent / 100.0) * cartTotal;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid coupon details for cart-wise");
        }
        return 0.0;
    }

    @Override
    public CartDto applyCoupon(CartDto cart, Coupon coupon) {
        double discount = calculateDiscount(cart, coupon);
        double cartTotal = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        cart.setTotalPrice(cartTotal);
        cart.setTotalDiscount(discount);
        cart.setFinalPrice(cartTotal - discount);
        return cart;
    }
}
