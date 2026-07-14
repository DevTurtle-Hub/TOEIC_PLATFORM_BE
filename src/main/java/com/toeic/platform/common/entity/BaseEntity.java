package com.toeic.platform.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // Lắng nghe sự kiện để tự động điền dữ liệu
public abstract class BaseEntity {

    @CreatedDate // Tự động điền thời gian tạo khi INSERT
    @Column(name = "created_at", updatable = false, nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime createdAt;

    @LastModifiedDate // Tự động cập nhật thời gian sửa khi UPDATE
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private LocalDateTime updatedAt;

    @CreatedBy // Tự động điền username lấy từ AuditConfig khi INSERT
    @Column(name = "created_by", updatable = false, nullable = false, length = 50)
    private String createdBy;

    @LastModifiedBy // Tự động cập nhật username lấy từ AuditConfig khi UPDATE
    @Column(name = "updated_by", nullable = false, length = 50)
    private String updatedBy;
}