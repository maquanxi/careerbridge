package com.example.carrerbriage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.carrerbriage.dto.ApplicationRecord;
import com.example.carrerbriage.entity.ReferralApplication;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ReferralApplicationMapper extends BaseMapper<ReferralApplication> {

    @Select("SELECT COALESCE(MAX(queue_no), 0) + 1 FROM referral_application WHERE batch_id = #{batchId}")
    Integer nextQueueNo(@Param("batchId") Long batchId);

    @Select("""
            SELECT
              a.application_no AS applicationNo,
              s.real_name AS studentName,
              co.company_name AS companyName,
              p.position_name AS positionName,
              c.category_name AS categoryName,
              a.application_date AS applicationDate,
              a.period,
              a.review_time AS reviewTime,
              a.queue_no AS queueNo,
              a.status,
              a.audit_remark AS auditRemark
            FROM referral_application a
            JOIN student s ON s.id = a.student_id
            JOIN internship_category c ON c.id = a.category_id
            JOIN enterprise_company co ON co.id = a.company_id
            JOIN enterprise_position p ON p.id = a.position_id
            WHERE s.phone = #{phone}
            ORDER BY a.created_at DESC
            LIMIT 20
            """)
    List<ApplicationRecord> listByPhone(@Param("phone") String phone);

    @Select("""
            SELECT COUNT(*)
            FROM referral_application a
            JOIN student s ON s.id = a.student_id
            WHERE s.phone = #{phone}
            """)
    Long countByPhone(@Param("phone") String phone);

    @Select("""
            SELECT COUNT(*)
            FROM referral_application a
            JOIN student s ON s.id = a.student_id
            WHERE s.phone = #{phone}
              AND a.status = #{status}
            """)
    Long countByPhoneAndStatus(@Param("phone") String phone, @Param("status") String status);
}
