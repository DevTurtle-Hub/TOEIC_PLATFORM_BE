package com.toeic.platform.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Response cho bước 1 của quy trình import.
 * Backend parse file, trả về dữ liệu preview để frontend hiển thị bảng chỉnh sửa.
 * Không lưu database ở bước này — dữ liệu chỉ trả về client.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportPreviewResponse<T> {

    /**
     * UUID do server sinh ra để frontend identify phiên import này.
     * Không dùng để tra cứu DB (draft pattern đã loại bỏ).
     */
    private String draftToken;

    /** Loại tài liệu được nhận diện từ header Excel. Ví dụ: "VOCABULARY" */
    private String detectedType;

    /** Tổng số dòng hợp lệ đọc được từ file */
    private int totalRows;

    /**
     * Danh sách dữ liệu đã parse để frontend hiển thị bảng preview.
     * Teacher có thể chỉnh sửa, xóa dòng, thêm dòng trước khi confirm.
     */
    private List<T> previewData;
}
