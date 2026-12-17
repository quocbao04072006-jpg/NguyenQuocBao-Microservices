package com.example.promotion_service.service;

import com.example.promotion_service.dto.VoucherRequest;
import com.example.promotion_service.dto.VoucherValidationRequest;
import com.example.promotion_service.dto.VoucherValidationResponse;
import com.example.promotion_service.entity.Voucher;
import com.example.promotion_service.exception.BusinessException;
import com.example.promotion_service.exception.ResourceNotFoundException;
import com.example.promotion_service.repository.VoucherRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VoucherService {
    private final VoucherRepository repository;

    public VoucherService(VoucherRepository repository) { this.repository = repository; }

    public List<Voucher> getAll() { return repository.findAll(); }

    public Voucher getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher: " + id));
    }

    public Voucher create(VoucherRequest request) {
        if (repository.findByCodeIgnoreCase(request.code()).isPresent()) {
            throw new BusinessException("Mã voucher đã tồn tại");
        }
        if (!request.discountType().equalsIgnoreCase("percentage")
                && !request.discountType().equalsIgnoreCase("fixed")) {
            throw new BusinessException("Loại giảm giá chỉ hỗ trợ percentage hoặc fixed");
        }
        Voucher voucher = new Voucher();
        applyRequest(voucher, request);
        return repository.save(voucher);
    }

    public Voucher update(Long id, VoucherRequest request) {
        Voucher voucher = getById(id);
        applyRequest(voucher, request);
        return repository.save(voucher);
    }

    public void delete(Long id) { repository.delete(getById(id)); }

    public VoucherValidationResponse validate(VoucherValidationRequest request) {
        Voucher voucher = repository.findByCodeIgnoreCase(request.code())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã voucher"));
        LocalDateTime now = LocalDateTime.now();
        if (!Boolean.TRUE.equals(voucher.getActive())) {
            throw new BusinessException("Voucher đã bị vô hiệu hóa");
        }
        if (voucher.getStartsAt() != null && now.isBefore(voucher.getStartsAt())) {
            throw new BusinessException("Voucher chưa đến thời gian hiệu lực");
        }
        if (voucher.getExpiresAt() != null && now.isAfter(voucher.getExpiresAt())) {
            throw new BusinessException("Voucher đã hết hạn");
        }
        if (voucher.getUsageLimit() != null && voucher.getUsageCount() >= voucher.getUsageLimit()) {
            throw new BusinessException("Voucher đã hết lượt sử dụng");
        }
        if (request.orderAmount().compareTo(voucher.getMinimumOrderAmount()) < 0) {
            throw new BusinessException("Đơn hàng chưa đạt giá trị tối thiểu");
        }

        BigDecimal discount;
        if ("percentage".equalsIgnoreCase(voucher.getDiscountType())) {
            discount = request.orderAmount().multiply(voucher.getDiscountValue())
                    .divide(BigDecimal.valueOf(100));
        } else {
            discount = voucher.getDiscountValue();
        }
        if (voucher.getMaximumDiscountAmount() != null
                && discount.compareTo(voucher.getMaximumDiscountAmount()) > 0) {
            discount = voucher.getMaximumDiscountAmount();
        }
        if (discount.compareTo(request.orderAmount()) > 0) {
            discount = request.orderAmount();
        }
        return new VoucherValidationResponse(
                true, voucher.getCode(), discount, request.orderAmount().subtract(discount),
                "Voucher hợp lệ");
    }

    private void applyRequest(Voucher voucher, VoucherRequest request) {
        voucher.setCode(request.code().trim().toUpperCase());
        voucher.setDiscountType(request.discountType().toLowerCase());
        voucher.setDiscountValue(request.discountValue());
        voucher.setMinimumOrderAmount(request.minimumOrderAmount() == null ? BigDecimal.ZERO : request.minimumOrderAmount());
        voucher.setMaximumDiscountAmount(request.maximumDiscountAmount());
        voucher.setUsageLimit(request.usageLimit());
        voucher.setStartsAt(request.startsAt());
        voucher.setExpiresAt(request.expiresAt());
        voucher.setActive(request.active() == null ? true : request.active());
    }
}
