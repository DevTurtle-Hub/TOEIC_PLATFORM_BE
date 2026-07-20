package com.toeic.platform.modules.teacher.service;


import com.toeic.platform.modules.teacher.dto.request.TeacherRegisterRequest;
import com.toeic.platform.modules.teacher.dto.request.TeacherProfileUpdateRequest;
import com.toeic.platform.modules.teacher.dto.response.TeacherResponse;

public interface TeacherService {

    void registerTeacher(TeacherRegisterRequest request);

    TeacherResponse getCurrentTeacherProfile();

    TeacherResponse getTeacherProfile(Integer teacherId);

    TeacherResponse updateTeacherProfile(Integer teacherId, TeacherProfileUpdateRequest request);

}
