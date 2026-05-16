package com.service;

import com.utils.PageUtils;

import java.util.List;
import java.util.Map;

/**
 * 考勤分析服务
 */
public interface AttendanceAnalysisService {

    Map<String, Object> getOverview(Map<String, Object> params);

    List<Map<String, Object>> getTrend(Map<String, Object> params);

    List<Map<String, Object>> getDepartmentRank(Map<String, Object> params);

    Map<String, Object> getWarningDistribution(Map<String, Object> params);

    PageUtils getWarningList(Map<String, Object> params);

    Map<String, Object> refreshWarnings(Map<String, Object> params);
}
