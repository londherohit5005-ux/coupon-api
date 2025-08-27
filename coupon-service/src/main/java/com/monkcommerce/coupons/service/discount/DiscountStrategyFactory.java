package com.monkcommerce.coupons.service.discount;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.monkcommerce.coupons.model.CouponType;

@Component
public class DiscountStrategyFactory {

    private final Map<CouponType, DiscountStrategy> strategies = new EnumMap<>(CouponType.class);

    public DiscountStrategyFactory(CartWiseStrategy cartWiseStrategy,
                                   ProductWiseStrategy productWiseStrategy,
                                   BxGyStrategy bxGyStrategy) {
        strategies.put(CouponType.CART_WISE, cartWiseStrategy);
        strategies.put(CouponType.PRODUCT_WISE, productWiseStrategy);
        strategies.put(CouponType.BXGY, bxGyStrategy);
    }

    public DiscountStrategy getStrategy(CouponType type) {
        return strategies.get(type);
    }
}
