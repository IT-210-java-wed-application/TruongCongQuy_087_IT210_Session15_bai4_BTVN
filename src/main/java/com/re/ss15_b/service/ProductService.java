package com.re.ss15_b.service;

import com.re.ss15_b.InvalidDiscountException;
import com.re.ss15_b.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public String applyDiscount(
            String categoryName,
            Double discountPercentage
    ) {

        // ===== Bẫy 1 =====
        if (discountPercentage < 0
                || discountPercentage > 100) {

            throw new InvalidDiscountException(
                    "Phần trăm giảm giá phải từ 0 đến 100"
            );
        }

        // ===== Bẫy 2 =====
        long totalProducts =
                productRepository.countByCategoryAndStatus(
                        categoryName,
                        "ACTIVE"
                );

        if (totalProducts == 0) {
            throw new RuntimeException(
                    "Không tìm thấy sản phẩm nào để cập nhật"
            );
        }

        int updatedRows =
                productRepository.applyDiscountToCategory(
                        categoryName,
                        discountPercentage
                );

        return "Đã cập nhật "
                + updatedRows
                + " sản phẩm";
    }
}

/**
 * PHÂN TÍCH & ĐỀ XUẤT
 *
 * 1. PHÂN TÍCH I/O:
 *    - Input: categoryName (String), discountPercentage (Double).
 *    - Output: Số lượng bản ghi đã cập nhật thành công hoặc ném ra Exception nếu dữ liệu lỗi.
 *
 * 2. ĐỀ XUẤT GIẢI PHÁP:
 *    - Giải pháp 1 (Dirty Checking/saveAll):
 *        + Bước 1: Query List<Product> products = repo.findByCategoryAndStatus(...).
 *        + Bước 2: Duyệt vòng lặp, tính toán giá mới và setPrice().
 *        + Bước 3: Hibernate tự động flush hoặc gọi saveAll().
 *    - Giải pháp 2 (Bulk Update với @Modifying):
 *        + Viết câu lệnh UPDATE trực tiếp bằng JPQL:
 *          "UPDATE Product p SET p.price = p.price * (1 - :discount/100) WHERE ..."
 *
 * SO SÁNH VÀ LỰA CHỌN
 *
 * | Tiêu chí            | Giải pháp 1 (SaveAll)          | Giải pháp 2 (Bulk Update)     |
 * |---------------------|--------------------------------|-------------------------------|
 * | RAM (Memory)        | Rất cao (Load 50k object)      | Rất thấp (Không load object)  |
 * | Tốc độ (Performance)| Chậm (50k lệnh SELECT + UPDATE)| Rất nhanh (1 lệnh UPDATE duy nhất) |
 * | Số lượng SQL        | n + 1                          | 1                             |
 * | Tính đồng bộ Cache  | Tốt (Persistence Context khớp) | Cần clear cache thủ công      |
 *
 * ==> CHỐT LỰA CHỌN: GIẢI PHÁP 2 (Bulk Update).
 * Lý do: Với 50.000 bản ghi, việc load toàn bộ vào RAM sẽ gây quá tải bộ nhớ (OutOfMemory)
 * và làm hệ thống phản hồi cực chậm. Bulk Update xử lý ở mức Database nên hiệu năng tối ưu nhất.
 */