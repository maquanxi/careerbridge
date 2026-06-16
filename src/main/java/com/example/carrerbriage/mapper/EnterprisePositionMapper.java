package com.example.carrerbriage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.carrerbriage.dto.PositionOption;
import com.example.carrerbriage.entity.EnterprisePosition;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface EnterprisePositionMapper extends BaseMapper<EnterprisePosition> {

    @Select("""
            <script>
            SELECT
              p.id,
              p.category_id AS categoryId,
              c.company_name AS companyName,
              p.position_name AS positionName,
              p.work_city AS workCity,
              p.work_mode AS workMode,
              p.education_requirement AS educationRequirement,
              p.skill_requirement AS skillRequirement,
              p.position_description AS positionDescription,
              p.referral_bonus AS referralBonus
            FROM enterprise_position p
            JOIN enterprise_company c ON c.id = p.company_id
            WHERE p.status = 1
              <if test="categoryId != null">
                AND p.category_id = #{categoryId}
              </if>
            ORDER BY p.category_id, p.id
            </script>
            """)
    List<PositionOption> listAvailableOptions(@Param("categoryId") Long categoryId);

    @Select("SELECT COUNT(*) FROM enterprise_position WHERE status = 1")
    Long countOpenPositions();
}
