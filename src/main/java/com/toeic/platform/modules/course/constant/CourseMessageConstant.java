package com.toeic.platform.modules.course.constant;

public final class CourseMessageConstant {

    private CourseMessageConstant() {
        throw new UnsupportedOperationException("This is a constant class and cannot be instantiated");
    }

    // Thông báo thành công (CRUD)
    public static final String CREATE_SUCCESS = "Tạo khóa học và đề cương lộ trình thành công!";
    public static final String DETAIL_SUCCESS = "Lấy thông tin đề cương chi tiết khóa học thành công!";
    public static final String LIST_SUCCESS = "Lấy danh sách khóa học công khai thành công!";
    public static final String UPDATE_SUCCESS = "Cập nhật thông tin khóa học thành công!";
    public static final String DELETE_SUCCESS = "Xóa khóa học thành công (Đã chuyển sang trạng thái ẩn)!";

    // Trạng thái phê duyệt bổ trợ
    public static final String PENDING_APPROVAL_MSG = "Khóa học đã được lưu và đang chờ Ban quản trị phê duyệt.";
    public static final String SYNC_DATA_SUCCESS = "Dữ liệu cấu trúc lộ trình đã được đồng bộ chuẩn xác.";

    // Import Excel
    public static final String IMPORT_PREVIEW_SUCCESS = "Đọc dữ liệu file Excel thành công! Bản nháp đã được lưu.";
    public static final String IMPORT_CONFIRM_SUCCESS = "Tài liệu đã được import chính thức và đồng bộ vào khóa học thành công.";
}
