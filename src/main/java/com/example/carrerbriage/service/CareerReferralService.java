package com.example.carrerbriage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.carrerbriage.dto.ApplicationCreateRequest;
import com.example.carrerbriage.dto.ApplicationRecord;
import com.example.carrerbriage.dto.BatchOption;
import com.example.carrerbriage.dto.DashboardStats;
import com.example.carrerbriage.dto.PositionOption;
import com.example.carrerbriage.entity.EnterprisePosition;
import com.example.carrerbriage.entity.InternshipCategory;
import com.example.carrerbriage.entity.ReferralApplication;
import com.example.carrerbriage.entity.ReferralBatch;
import com.example.carrerbriage.entity.Student;
import com.example.carrerbriage.mapper.EnterprisePositionMapper;
import com.example.carrerbriage.mapper.InternshipCategoryMapper;
import com.example.carrerbriage.mapper.ReferralApplicationMapper;
import com.example.carrerbriage.mapper.ReferralBatchMapper;
import com.example.carrerbriage.mapper.StudentMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CareerReferralService {

    private final InternshipCategoryMapper categoryMapper;
    private final EnterprisePositionMapper positionMapper;
    private final ReferralBatchMapper batchMapper;
    private final ReferralApplicationMapper applicationMapper;
    private final StudentMapper studentMapper;

    public CareerReferralService(
            InternshipCategoryMapper categoryMapper,
            EnterprisePositionMapper positionMapper,
            ReferralBatchMapper batchMapper,
            ReferralApplicationMapper applicationMapper,
            StudentMapper studentMapper
    ) {
        this.categoryMapper = categoryMapper;
        this.positionMapper = positionMapper;
        this.batchMapper = batchMapper;
        this.applicationMapper = applicationMapper;
        this.studentMapper = studentMapper;
    }

    public List<InternshipCategory> listCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<InternshipCategory>()
                .eq(InternshipCategory::getStatus, 1)
                .orderByAsc(InternshipCategory::getSortOrder)
                .orderByAsc(InternshipCategory::getId));
    }

    public List<PositionOption> listPositions(Long categoryId) {
        return positionMapper.listAvailableOptions(categoryId);
    }

    public List<BatchOption> listBatches(Long positionId, LocalDate batchDate) {
        return batchMapper.listAvailableOptions(positionId, batchDate);
    }

    public List<ApplicationRecord> listApplications(String phone) {
        if (!StringUtils.hasText(phone)) {
            return List.of();
        }
        return applicationMapper.listByPhone(phone);
    }

    public DashboardStats stats(String phone) {
        long myApplications = StringUtils.hasText(phone) ? nullToZero(applicationMapper.countByPhone(phone)) : 0;
        long referred = StringUtils.hasText(phone) ? nullToZero(applicationMapper.countByPhoneAndStatus(phone, "REFERRED")) : 0;
        long pending = StringUtils.hasText(phone) ? nullToZero(applicationMapper.countByPhoneAndStatus(phone, "PENDING")) : 0;
        return new DashboardStats(
                nullToZero(positionMapper.countOpenPositions()),
                nullToZero(batchMapper.countAvailableBatches()),
                myApplications,
                referred,
                pending
        );
    }

    @Transactional
    public ApplicationRecord createApplication(ApplicationCreateRequest request) {
        Long batchId = request.effectiveBatchId();
        if (batchId == null) {
            throw new IllegalArgumentException("请选择可申请批次");
        }

        Student student = findOrCreateStudent(request);
        EnterprisePosition position = positionMapper.selectById(request.positionId());
        if (position == null || !Integer.valueOf(1).equals(position.getStatus())) {
            throw new IllegalArgumentException("岗位不存在或已下线");
        }
        ReferralBatch batch = batchMapper.selectById(batchId);
        if (batch == null || !"AVAILABLE".equals(batch.getStatus()) || batch.getAvailableQuota() == null || batch.getAvailableQuota() <= 0) {
            throw new IllegalArgumentException("当前批次不可申请");
        }
        if (!batch.getPositionId().equals(position.getId())) {
            throw new IllegalArgumentException("批次与岗位不匹配");
        }

        int reserved = batchMapper.reserveOne(batchId);
        if (reserved == 0) {
            throw new IllegalArgumentException("当前批次名额已满");
        }

        ReferralApplication application = new ReferralApplication();
        application.setApplicationNo("CB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        application.setStudentId(student.getId());
        application.setCategoryId(request.categoryId());
        application.setCompanyId(position.getCompanyId());
        application.setPositionId(position.getId());
        application.setBatchId(batch.getId());
        application.setApplicationDate(batch.getBatchDate());
        application.setPeriod(batch.getPeriod());
        application.setReviewTime(batch.getStartTime());
        application.setQueueNo(applicationMapper.nextQueueNo(batch.getId()));
        application.setAdvantageNote(request.note());
        application.setStatus("PENDING");
        application.setAuditRemark("已提交，等待校友或企业确认");
        applicationMapper.insert(application);

        return applicationMapper.listByPhone(student.getPhone()).stream()
                .filter(item -> application.getApplicationNo().equals(item.applicationNo()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("申请已提交，但查询申请详情失败"));
    }

    private Student findOrCreateStudent(ApplicationCreateRequest request) {
        Student student = studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getPhone, request.phone())
                .last("LIMIT 1"));
        if (student != null) {
            student.setRealName(request.studentName());
            if (StringUtils.hasText(request.studentNo())) {
                student.setStudentNo(request.studentNo());
            }
            studentMapper.updateById(student);
            return student;
        }

        Student next = new Student();
        next.setStudentNo(StringUtils.hasText(request.studentNo()) ? request.studentNo() : "PHONE-" + request.phone());
        next.setRealName(request.studentName());
        next.setGender("U");
        next.setPhone(request.phone());
        next.setStatus(1);
        studentMapper.insert(next);
        return next;
    }

    private long nullToZero(Long value) {
        return value == null ? 0L : value;
    }
}
