package com.toeic.platform.common.utils;

import com.toeic.platform.common.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Tiện ích xử lý phân trang (Pagination Utilities).
 * <p>
 * Cung cấp các hàm static để:
 * - Chuyển đổi {@link Page} của Spring Data JPA thành {@link PageResponse} chuẩn của hệ thống.
 * - Tạo nhanh đối tượng {@link Pageable} với sắp xếp linh hoạt.
 * </p>
 *
 * Ví dụ sử dụng trong Service:
 * <pre>{@code
 *   Page<Course> page = courseRepository.findAll(PageUtil.of(pageNo, pageSize, "createdAt", false));
 *   return PageUtil.toResponse(page, courseMapper::toDto);
 * }</pre>
 */
public final class PageUtil {

    // Giới hạn tối đa số item mỗi trang để tránh query quá nặng
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private PageUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // =========================================================================
    // CONVERT Page → PageResponse
    // =========================================================================

    /**
     * Convert trực tiếp {@link Page<T>} sang {@link PageResponse<T>} (không cần mapper).
     * Dùng khi entity và DTO là cùng kiểu, hoặc đã được project sẵn qua JPQL.
     *
     * @param page Đối tượng Page từ repository.
     * @return {@link PageResponse} chuẩn hóa của hệ thống.
     */
    public static <T> PageResponse<T> toResponse(Page<T> page) {
        return PageResponse.<T>builder()
                .currentPage(page.getNumber() + 1) // Spring dùng 0-indexed, trả về 1-indexed cho client
                .totalPages(page.getTotalPages())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .data(page.getContent())
                .build();
    }

    /**
     * Convert {@link Page<E>} sang {@link PageResponse<D>} có mapper transform (Entity → DTO).
     * Đây là hàm được dùng phổ biến nhất trong các Service.
     *
     * @param page   Đối tượng Page entity từ repository.
     * @param mapper Hàm chuyển đổi từng item (ví dụ: {@code courseMapper::toResponse}).
     * @return {@link PageResponse} chứa danh sách DTO đã được ánh xạ.
     */
    public static <E, D> PageResponse<D> toResponse(Page<E> page, Function<E, D> mapper) {
        return PageResponse.<D>builder()
                .currentPage(page.getNumber() + 1)
                .totalPages(page.getTotalPages())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .data(page.getContent().stream().map(mapper).collect(Collectors.toList()))
                .build();
    }

    // =========================================================================
    // TẠO Pageable
    // =========================================================================

    /**
     * Tạo {@link Pageable} với page và size mặc định (page=1, size=10), không sắp xếp.
     */
    public static Pageable of(int page, int size) {
        return PageRequest.of(normalizePageNumber(page), normalizePageSize(size));
    }

    /**
     * Tạo {@link Pageable} với sắp xếp theo một field cụ thể.
     *
     * @param page      Số trang (1-indexed từ client).
     * @param size      Số item mỗi trang.
     * @param sortBy    Tên field cần sắp xếp (ví dụ: "createdAt", "title").
     * @param ascending true = ASC, false = DESC.
     */
    public static Pageable of(int page, int size, String sortBy, boolean ascending) {
        Sort sort = ascending ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return PageRequest.of(normalizePageNumber(page), normalizePageSize(size), sort);
    }

    /**
     * Tạo {@link Pageable} mặc định: trang 1, 10 item, sắp xếp theo createdAt DESC.
     * Dùng làm fallback khi client không truyền tham số phân trang.
     */
    public static Pageable defaultPageable() {
        return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by("createdAt").descending());
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================

    /**
     * Chuyển page từ 1-indexed (client) sang 0-indexed (Spring), đảm bảo không âm.
     */
    private static int normalizePageNumber(int page) {
        return Math.max(0, page - 1);
    }

    /**
     * Giới hạn pageSize trong khoảng [1, MAX_PAGE_SIZE] để bảo vệ DB.
     */
    private static int normalizePageSize(int size) {
        if (size < 1) return DEFAULT_PAGE_SIZE;
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
