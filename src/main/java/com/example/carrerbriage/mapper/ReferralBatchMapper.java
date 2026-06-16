package com.example.carrerbriage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.carrerbriage.dto.BatchOption;
import com.example.carrerbriage.entity.ReferralBatch;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ReferralBatchMapper extends BaseMapper<ReferralBatch> {

    @Select("""
            <script>
            SELECT
              id,
              position_id AS positionId,
              batch_date AS batchDate,
              period,
              start_time AS startTime,
              end_time AS endTime,
              total_quota AS totalQuota,
              available_quota AS availableQuota,
              channel,
              status
            FROM referral_batch
            WHERE status = 'AVAILABLE'
              <if test="positionId != null">
                AND position_id = #{positionId}
              </if>
              <if test="batchDate != null">
                AND batch_date = #{batchDate}
              </if>
            ORDER BY batch_date, start_time
            </script>
            """)
    List<BatchOption> listAvailableOptions(@Param("positionId") Long positionId, @Param("batchDate") LocalDate batchDate);

    @Select("SELECT COUNT(*) FROM referral_batch WHERE status = 'AVAILABLE' AND available_quota > 0")
    Long countAvailableBatches();

    @Update("""
            UPDATE referral_batch
            SET
              status = CASE WHEN available_quota <= 1 THEN 'FULL' ELSE status END,
              available_quota = available_quota - 1
            WHERE id = #{id}
              AND status = 'AVAILABLE'
              AND available_quota > 0
            """)
    int reserveOne(@Param("id") Long id);
}
