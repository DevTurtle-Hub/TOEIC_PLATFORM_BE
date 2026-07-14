package com.toeic.platform.modules.course.constant;

import java.math.BigDecimal;

public final class CourseConstant {

    // Ép class này không được khởi tạo thực thể (private constructor)
    private CourseConstant() {
        throw new UnsupportedOperationException("This is a constant class and cannot be instantiated");
    }

    // Cấu hình phân trang mặc định (Dùng ở Controller/Service)
    public static final String DEFAULT_PAGE_NUMBER = "1";
    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String SORT_BY_CREATED_AT = "createdAt";

    // Hằng số Validation ràng buộc dữ liệu
    public static final int MAX_TITLE_LENGTH = 255;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final int MAX_THUMBNAIL_LENGTH = 500;

    // Giá trị tài chính
    public static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    public static final String FREE_PRICE_VALUE = "0.00";

    // Phân tách chuỗi nhãn Tags dưới DB
    public static final String TAG_SEPARATOR = ",";
}
