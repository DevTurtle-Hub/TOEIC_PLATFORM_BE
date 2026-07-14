package com.toeic.platform.modules.auth.enumeration;

public enum AccountStatus {
    ACTIVE,    // Hoạt động bình thường
    PENDING,   // Chờ kích hoạt tài khoản qua Email kích hoạt
    SUSPENDED, // Bị khóa tạm thời (Ví dụ: nhập sai pass quá nhiều lần)
    BANNED     // Bị khóa vĩnh viễn khỏi hệ thống do vi phạm
}
