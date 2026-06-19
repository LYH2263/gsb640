package com.teaching.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teaching.entity.Subject;
import com.teaching.mapper.SubjectMapper;
import com.teaching.service.SubjectService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 科目服务实现
 */
@Service
public class SubjectServiceImpl extends ServiceImpl<SubjectMapper, Subject> implements SubjectService {

    @Override
    public List<Subject> listAllSubjects() {
        return list(new LambdaQueryWrapper<Subject>()
                .eq(Subject::getStatus, 1)
                .orderByAsc(Subject::getSort));
    }
}
