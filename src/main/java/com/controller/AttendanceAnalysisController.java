package com.controller;

import com.service.AttendanceAnalysisService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 考勤分析接口
 */
@RestController
@RequestMapping("/attendanceAnalysis")
public class AttendanceAnalysisController {

    @Autowired
    private AttendanceAnalysisService attendanceAnalysisService;

    @GetMapping("/overview")
    public R overview(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        return R.ok().put("data", attendanceAnalysisService.getOverview(params));
    }

    @GetMapping("/trend")
    public R trend(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        return R.ok().put("data", attendanceAnalysisService.getTrend(params));
    }

    @GetMapping("/departmentRank")
    public R departmentRank(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        return R.ok().put("data", attendanceAnalysisService.getDepartmentRank(params));
    }

    @GetMapping("/warningDistribution")
    public R warningDistribution(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        return R.ok().put("data", attendanceAnalysisService.getWarningDistribution(params));
    }

    @GetMapping("/warningList")
    public R warningList(@RequestParam Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        return R.ok().put("data", attendanceAnalysisService.getWarningList(params));
    }

    @PostMapping("/refreshWarnings")
    public R refreshWarnings(@RequestBody(required = false) Map<String, Object> params, HttpServletRequest request) {
        R authResult = checkAdmin(request);
        if (authResult != null) {
            return authResult;
        }
        if (params == null) {
            params = new HashMap<>();
        }
        return R.ok().put("data", attendanceAnalysisService.refreshWarnings(params));
    }

    private R checkAdmin(HttpServletRequest request) {
        Object roleObj = request.getSession().getAttribute("role");
        Object tableNameObj = request.getSession().getAttribute("tableName");
        String role = roleObj == null ? "" : String.valueOf(roleObj);
        String tableName = tableNameObj == null ? "" : String.valueOf(tableNameObj);
        if (!"管理员".equals(role) && !"users".equals(tableName)) {
            return R.error(403, "仅管理员可访问");
        }
        return null;
    }
}
