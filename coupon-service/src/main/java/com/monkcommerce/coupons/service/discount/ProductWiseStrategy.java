package com.monkcommerce.coupons.service.discount;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.dto.CartItemDto;
import com.monkcommerce.coupons.model.Coupon;

@Component
public class ProductWiseStrategy implements DiscountStrategy {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public double calculateDiscount(CartDto cart, Coupon coupon) {
        try {
            Map<String, Object> details = mapper.readValue(coupon.getDetails(), Map.class);
            Long productId = ((Number) details.getOrDefault("productId", 0)).longValue();
            double discountPercent = ((Number) details.getOrDefault("discountPercent", 0)).doubleValue();

            return cart.getItems().stream()
                    .filter(i -> i.getProductId().equals(productId))
                    .mapToDouble(i -> (discountPercent / 100.0) * i.getPrice() * i.getQuantity())
                    .sum();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid coupon details for product-wise");
        }
    }

    @Override
    public CartDto applyCoupon(CartDto cart, Coupon coupon) {
        double totalDiscount = 0.0;
        try {
            Map<String, Object> details = mapper.readValue(coupon.getDetails(), Map.class);
            Long productId = ((Number) details.getOrDefault("productId", 0)).longValue();
            double discountPercent = ((Number) details.getOrDefault("discountPercent", 0)).doubleValue();

            for (CartItemDto item : cart.getItems()) {
                if (item.getProductId().equals(productId)) {
                    double itemTotal = item.getPrice() * item.getQuantity();
                    double itemDiscount = (discountPercent / 100.0) * itemTotal;
                    item.setTotalDiscount(item.getTotalDiscount() + itemDiscount);
                    totalDiscount += itemDiscount;
                }
            }

            double cartTotal = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
            cart.setTotalPrice(cartTotal);
            cart.setTotalDiscount(totalDiscount);
            cart.setFinalPrice(cartTotal - totalDiscount);

            return cart;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid coupon details for product-wise");
        }
    }
}
