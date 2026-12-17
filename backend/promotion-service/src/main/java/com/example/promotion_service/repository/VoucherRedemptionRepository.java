package com.example.promotion_service.repository;

import com.example.promotion_service.entity.VoucherRedemption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherRedemptionRepository extends JpaRepository<VoucherRedemption, Long> {
}
