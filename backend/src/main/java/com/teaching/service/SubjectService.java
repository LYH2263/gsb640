package com.teaching.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.teaching.entity.Subject;

import java.util.List;

/**
 * 科目服务接口
 */
public interface SubjectService extends IService<Subject> {
    
    List<Subject> listAllSubjects();
}
