package com.toeic.platform.modules.teacher.entity;

import com.toeic.platform.common.entity.BaseEntity;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.teacher.enumeration.VerificationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Thực thể quản lý thông tin hồ sơ chuyên môn của Giáo viên.
 * Liên kết One-to-One trực tiếp với thực thể {@link User}.
 *
 * @author VanQuy
 * @version 1.0
 */
@Entity
@Table(name = "teachers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Teacher extends BaseEntity {

    /**
     * Định danh duy nhất của giáo viên trong hệ thống.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacher_id")
    private Integer teacherId;

    /**
     * Liên kết tài khoản. Kết nối trực tiếp 1-1 với bảng users.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    /**
     * Tiểu sử / Giới thiệu bản thân và phương pháp giảng dạy.
     */
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;


    /**
     * Kinh nghiệm làm việc hoặc giảng dạy.
     */
    @Column(name = "experience", length = 255)
    private String experience;

    /**
     * Đường dẫn (URL) lưu ảnh hoặc file PDF minh chứng chứng chỉ chuyên môn.
     */
    @Column(name = "certificate_url", nullable = false, length = 500)
    private String certificateUrl;

    /**
     * Trạng thái hồ sơ giáo viên. Mặc định duyệt ngay, phần admin moderation xử lý sau.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.APPROVED;

    /**
     * Ghi chú từ Admin (Lý do từ chối hồ sơ nếu trạng thái là REJECTED).
     */
    @Column(name = "verification_note", length = 255)
    private String verificationNote;

    /**
     * Thời điểm hồ sơ được kích hoạt.
     */
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

}
