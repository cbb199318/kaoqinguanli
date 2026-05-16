package com.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.entity.AttendanceWarningEntity;
import com.entity.view.AttendanceWarningView;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 考勤预警 Dao
 */
public interface AttendanceWarningDao extends BaseMapper<AttendanceWarningEntity> {

    List<AttendanceWarningView> selectWarningListView(Pagination page, @Param("params") Map<String, Object> params);

    List<Map<String, Object>> selectDepartmentRank(@Param("params") Map<String, Object> params);

    List<Map<String, Object>> selectWarningTypeDistribution(@Param("params") Map<String, Object> params);

    List<Map<String, Object>> selectWarningLevelDistribution(@Param("params") Map<String, Object> params);

    List<Map<String, Object>> selectProfileBase(@Param("params") Map<String, Object> params);

    List<AttendanceWarningView> selectProfileCardBase(@Param("params") Map<String, Object> params);
}
