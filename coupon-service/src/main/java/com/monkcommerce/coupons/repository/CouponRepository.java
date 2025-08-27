package com.monkcommerce.coupons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.monkcommerce.coupons.model.Coupon;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
}
