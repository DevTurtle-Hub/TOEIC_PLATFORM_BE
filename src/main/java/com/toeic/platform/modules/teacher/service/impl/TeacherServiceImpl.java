package com.toeic.platform.modules.teacher.service.impl;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.enumeration.AccountStatus;
import com.toeic.platform.modules.auth.enumeration.UserRole;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.teacher.dto.request.TeacherProfileUpdateRequest;
import com.toeic.platform.modules.teacher.dto.request.TeacherRegisterRequest;
import com.toeic.platform.modules.teacher.dto.response.TeacherResponse;
import com.toeic.platform.modules.teacher.entity.Teacher;
import com.toeic.platform.modules.teacher.enumeration.VerificationStatus;
import com.toeic.platform.modules.teacher.mapper.TeacherMapper;
import com.toeic.platform.modules.teacher.repository.TeacherRepository;
import com.toeic.platform.modules.teacher.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository; // Tiêm repo quản lý bảng phụ giáo viên
    private final PasswordEncoder passwordEncoder;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional
    public void registerTeacher(TeacherRegisterRequest request) {


        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .fullName(request.getFullName())
                .role(UserRole.TEACHER)
                .status(AccountStatus.ACTIVE)
                .provider(com.toeic.platform.modules.auth.enumeration.AuthProvider.LOCAL)
                .build();

        User savedUser = userRepository.save(user);

        Teacher teacher = teacherMapper.toEntity(request);
        teacher.setUser(savedUser);
        teacher.setVerificationStatus(VerificationStatus.APPROVED);
        teacher.setVerifiedAt(LocalDateTime.now());

        teacherRepository.save(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getCurrentTeacherProfile() {
        User currentUser = SecurityUtil.getCurrentUserEntity();
        if (currentUser.getRole() != UserRole.TEACHER) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Only teachers can view teacher profile.");
        }

        Teacher teacher = teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Teacher profile not found."));
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherProfile(Integer teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Teacher profile not found."));
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacherProfile(Integer teacherId, TeacherProfileUpdateRequest request) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Teacher profile not found."));

        updateLinkedUser(teacher, request);

        teacherMapper.updateEntity(teacher, request);
        return teacherMapper.toResponse(teacherRepository.save(teacher));
    }

    private void updateLinkedUser(Teacher teacher, TeacherProfileUpdateRequest request) {
        User user = teacher.getUser();
        if (user == null) {
            return;
        }

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            ensureEmailAvailable(user.getUserId(), request.getEmail());
            user.setEmail(request.getEmail().trim());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            ensurePhoneAvailable(user.getUserId(), request.getPhoneNumber());
            user.setPhoneNumber(request.getPhoneNumber().trim());
        }

        userRepository.save(user);
    }

    private void ensureEmailAvailable(Integer currentUserId, String email) {
        userRepository.findByEmail(email.trim())
                .filter(existingUser -> !existingUser.getUserId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new AppException(ErrorCode.USER_EXISTED, "Email already exists.");
                });
    }

    private void ensurePhoneAvailable(Integer currentUserId, String phoneNumber) {
        userRepository.findByPhoneNumber(phoneNumber.trim())
                .filter(existingUser -> !existingUser.getUserId().equals(currentUserId))
                .ifPresent(existingUser -> {
                    throw new AppException(ErrorCode.USER_EXISTED, "Phone number already exists.");
                });
    }
}
