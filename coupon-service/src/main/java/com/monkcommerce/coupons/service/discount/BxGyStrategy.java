package com.monkcommerce.coupons.service.discount;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.dto.CartItemDto;
import com.monkcommerce.coupons.model.Coupon;

@Component
public class BxGyStrategy implements DiscountStrategy {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public double calculateDiscount(CartDto cart, Coupon coupon) {
        BxGyDetails d = parseDetails(coupon);
        if (d == null || cart.getItems() == null) return 0.0;

        // Sum total buy-eligible quantities in cart across all buyProducts
        int totalBuyCount = 0;
        Map<Long, Integer> buyReq = d.getBuyProducts().stream()
                .collect(Collectors.toMap(BxGyDetails.ProductCondition::getProductId, BxGyDetails.ProductCondition::getQuantity, Integer::sum));

        for (CartItemDto item : cart.getItems()) {
            if (buyReq.containsKey(item.getProductId())) {
                totalBuyCount += item.getQuantity();
            }
        }

        // Determine repetition times based on min requirement among buyProducts (simple heuristic)
        int minReq = d.getBuyProducts().stream().mapToInt(BxGyDetails.ProductCondition::getQuantity).min().orElse(1);
        int times = totalBuyCount / Math.max(1, minReq);
        if (d.getRepetitionLimit() != null) times = Math.min(times, d.getRepetitionLimit());
        if (times <= 0) return 0.0;

        // For getProducts, free units = min(quantity in cart, times * getQuantity)
        Map<Long, CartItemDto> itemMap = cart.getItems().stream().collect(Collectors.toMap(CartItemDto::getProductId, i -> i, (a,b)->a));
        double discount = 0.0;
        for (BxGyDetails.ProductCondition getCond : d.getGetProducts()) {
            CartItemDto getItem = itemMap.get(getCond.getProductId());
            if (getItem != null) {
                int freeAllowed = times * getCond.getQuantity();
                int freeApplied = Math.min(getItem.getQuantity(), freeAllowed);
                discount += freeApplied * getItem.getPrice();
            }
        }
        return discount;
    }

    @Override
    public CartDto applyCoupon(CartDto cart, Coupon coupon) {
        BxGyDetails d = parseDetails(coupon);
        if (d == null || cart.getItems() == null) return cart;

        Map<Long, Integer> buyReq = d.getBuyProducts().stream()
                .collect(Collectors.toMap(BxGyDetails.ProductCondition::getProductId, BxGyDetails.ProductCondition::getQuantity, Integer::sum));

        int totalBuyCount = 0;
        for (CartItemDto item : cart.getItems()) {
            if (buyReq.containsKey(item.getProductId())) totalBuyCount += item.getQuantity();
        }

        int minReq = d.getBuyProducts().stream().mapToInt(BxGyDetails.ProductCondition::getQuantity).min().orElse(1);
        int times = totalBuyCount / Math.max(1, minReq);
        if (d.getRepetitionLimit() != null) times = Math.min(times, d.getRepetitionLimit());
        if (times <= 0) {
            double cartTotal = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
            cart.setTotalPrice(cartTotal);
            cart.setTotalDiscount(0.0);
            cart.setFinalPrice(cartTotal);
            return cart;
        }

        Map<Long, CartItemDto> itemMap = cart.getItems().stream().collect(Collectors.toMap(CartItemDto::getProductId, i -> i, (a,b)->a));
        double totalDiscount = 0.0;

        for (BxGyDetails.ProductCondition getCond : d.getGetProducts()) {
            CartItemDto getItem = itemMap.get(getCond.getProductId());
            if (getItem != null) {
                int freeAllowed = times * getCond.getQuantity();
                int freeApplied = Math.min(getItem.getQuantity(), freeAllowed);
                double discount = freeApplied * getItem.getPrice();
                getItem.setTotalDiscount(getItem.getTotalDiscount() + discount);
                totalDiscount += discount;
            }
        }

        double cartTotal = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        cart.setTotalPrice(cartTotal);
        cart.setTotalDiscount(totalDiscount);
        cart.setFinalPrice(cartTotal - totalDiscount);
        return cart;
    }

    private BxGyDetails parseDetails(Coupon coupon) {
        try {
            return mapper.readValue(coupon.getDetails(), BxGyDetails.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid bxgy coupon details");
        }
    }

    // Inner DTO classes for parsing details JSON
    public static class BxGyDetails {
        private List<ProductCondition> buyProducts = new ArrayList<>();
        private List<ProductCondition> getProducts = new ArrayList<>();
        private Integer repetitionLimit;

        public List<ProductCondition> getBuyProducts() {
            return buyProducts;
        }
        public void setBuyProducts(List<ProductCondition> buyProducts) {
            this.buyProducts = buyProducts;
        }

        public List<ProductCondition> getGetProducts() {
            return getProducts;
        }
        public void setGetProducts(List<ProductCondition> getProducts) {
            this.getProducts = getProducts;
        }

        public Integer getRepetitionLimit() {
            return repetitionLimit;
        }
        public void setRepetitionLimit(Integer repetitionLimit) {
            this.repetitionLimit = repetitionLimit;
        }

        public static class ProductCondition {
            private Long productId;
            private Integer quantity;

            public Long getProductId() {
                return productId;
            }
            public void setProductId(Long productId) {
                this.productId = productId;
            }

            public Integer getQuantity() {
                return quantity;
            }
            public void setQuantity(Integer quantity) {
                this.quantity = quantity;
            }
        }
    }
}
