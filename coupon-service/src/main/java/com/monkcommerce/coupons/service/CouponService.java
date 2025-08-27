package com.monkcommerce.coupons.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.exception.ResourceNotFoundException;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.repository.CouponRepository;
import com.monkcommerce.coupons.service.discount.DiscountStrategy;
import com.monkcommerce.coupons.service.discount.DiscountStrategyFactory;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final DiscountStrategyFactory factory;

    public CouponService(CouponRepository couponRepository, DiscountStrategyFactory factory) {
        this.couponRepository = couponRepository;
        this.factory = factory;
    }

    // CRUD
    public Coupon createCoupon(Coupon c) {
        c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        return couponRepository.save(c);
    }

    public List<Coupon> getAll() {
        return couponRepository.findAll();
    }

    public Coupon getById(Long id) {
        return couponRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id " + id));
    }

    public Coupon update(Long id, Coupon payload) {
        Coupon existing = getById(id);
        existing.setType(payload.getType());
        existing.setDetails(payload.getDetails());
        existing.setExpirationDate(payload.getExpirationDate());
        existing.setActive(payload.isActive());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setCode(payload.getCode());
        return couponRepository.save(existing);
    }

    public void delete(Long id) {
        if (!couponRepository.existsById(id)) throw new ResourceNotFoundException("Coupon not found with id " + id);
        couponRepository.deleteById(id);
    }

    // Business methods
    public List<Map<String, Object>> getApplicableCoupons(CartDto cart) {
        List<Coupon> coupons = couponRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Coupon coupon : coupons) {
            if (!coupon.isActive()) continue;
            if (coupon.getExpirationDate() != null && coupon.getExpirationDate().isBefore(LocalDateTime.now())) continue;
            DiscountStrategy strat = factory.getStrategy(coupon.getType());
            if (strat == null) continue;

            double discount;
            try {
                discount = strat.calculateDiscount(cart, coupon);
            } catch (Exception e) {
                // invalid coupon details: skip
                continue;
            }

            if (discount > 0.0) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("coupon_id", coupon.getId());
                entry.put("type", coupon.getType());
                entry.put("discount", discount);
                result.add(entry);
            }
        }
        return result;
    }

    public CartDto applyCoupon(Long id, CartDto cart) {
        Coupon coupon = getById(id);
        if (!coupon.isActive()) throw new IllegalArgumentException("Coupon is not active");
        if (coupon.getExpirationDate() != null && coupon.getExpirationDate().isBefore(LocalDateTime.now())) throw new IllegalArgumentException("Coupon expired");

        DiscountStrategy strat = factory.getStrategy(coupon.getType());
        if (strat == null) throw new IllegalArgumentException("Unsupported coupon type");

        return strat.applyCoupon(cart, coupon);
    }
}
