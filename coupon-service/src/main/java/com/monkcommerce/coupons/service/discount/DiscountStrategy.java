package com.monkcommerce.coupons.service.discount;

import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.model.Coupon;

public interface DiscountStrategy {
    double calculateDiscount(CartDto cart, Coupon coupon);
    CartDto applyCoupon(CartDto cart, Coupon coupon);
}
