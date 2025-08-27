package com.monkcommerce.coupons.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.monkcommerce.coupons.dto.CartDto;
import com.monkcommerce.coupons.model.Coupon;
import com.monkcommerce.coupons.service.CouponService;

@RestController
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService service;

    public CouponController(CouponService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Coupon> create(@RequestBody Coupon coupon) {
        return ResponseEntity.ok(service.createCoupon(coupon));
    }

    @GetMapping
    public ResponseEntity<List<Coupon>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Coupon> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Coupon> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        return ResponseEntity.ok(service.update(id, coupon));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    @PostMapping("/applicable-coupons")
    public ResponseEntity<Map<String, Object>> applicable(@RequestBody CartDto cart) {
        List<Map<String, Object>> list = service.getApplicableCoupons(cart);
        return ResponseEntity.ok(Map.of("applicable_coupons", list));
    }

    @PostMapping("/apply-coupon/{id}")
    public ResponseEntity<Map<String, Object>> apply(@PathVariable Long id, @RequestBody CartDto cart) {
        CartDto updated = service.applyCoupon(id, cart);
        return ResponseEntity.ok(Map.of("updated_cart", updated));
    }
}
