package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.DashboardStats;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DashboardStatsMapper {

    @Select("SELECT * FROM dashboard_stats WHERE complex_id = #{complexId} ORDER BY stat_date DESC LIMIT 1")
    DashboardStats findLatestByComplexId(@Param("complexId") Long complexId);

    @Select("SELECT * FROM dashboard_stats ORDER BY stat_date DESC")
    List<DashboardStats> findAll();
}
