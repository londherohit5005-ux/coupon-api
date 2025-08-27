package com.monkcommerce.coupons.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.model.CouponType;
import com.monkcommerce.coupons.repository.CouponRepository;

/**
 * Inserts sample coupons on startup so you can test APIs.
 * Remove or tweak for production.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CouponRepository couponRepository;

    public DataInitializer(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (couponRepository.count() > 0) return; // avoid duplicates

        Coupon c1 = new Coupon();
        c1.setCode("CART10");
        c1.setType(CouponType.CART_WISE);
        // store details as JSON string
        c1.setDetails("{ \"threshold\": 100, \"discountPercent\": 10 }");
        c1.setActive(true);
        c1.setCreatedAt(LocalDateTime.now());
        c1.setUpdatedAt(LocalDateTime.now());

        Coupon c2 = new Coupon();
        c2.setCode("PROD20");
        c2.setType(CouponType.PRODUCT_WISE);
        c2.setDetails("{ \"productId\": 1, \"discountPercent\": 20 }");
        c2.setActive(true);
        c2.setCreatedAt(LocalDateTime.now());
        c2.setUpdatedAt(LocalDateTime.now());

        Coupon c3 = new Coupon();
        c3.setCode("BUY2GET1");
        c3.setType(CouponType.BXGY);
        c3.setDetails("{ \"buyProducts\":[{\"productId\":1,\"quantity\":2},{\"productId\":2,\"quantity\":2}], \"getProducts\":[{\"productId\":3,\"quantity\":1}], \"repetitionLimit\":2 }");
        c3.setActive(true);
        c3.setCreatedAt(LocalDateTime.now());
        c3.setUpdatedAt(LocalDateTime.now());

        couponRepository.save(c1);
        couponRepository.save(c2);
        couponRepository.save(c3);

        System.out.println("Sample coupons inserted: CART10, PROD20, BUY2GET1");
    }
}
