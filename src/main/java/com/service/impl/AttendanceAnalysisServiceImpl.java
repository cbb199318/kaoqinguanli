package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.dao.AttendanceWarningDao;
import com.entity.AttendanceWarningEntity;
import com.entity.QiandaoEntity;
import com.entity.YuangongEntity;
import com.entity.YuangongchuchaiEntity;
import com.entity.YuangongqingjiaEntity;
import com.entity.view.AttendanceWarningView;
import com.service.AttendanceAnalysisService;
import com.service.QiandaoService;
import com.service.YuangongService;
import com.service.YuangongchuchaiService;
import com.service.YuangongqingjiaService;
import com.utils.PageUtils;
import com.utils.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 考勤分析服务实现
 */
@Service("attendanceAnalysisService")
@Transactional
public class AttendanceAnalysisServiceImpl implements AttendanceAnalysisService {

    private static final String WARNING_LATE = "迟到预警";
    private static final String WARNING_SIGNOUT = "签退异常预警";
    private static final String WARNING_ABSENCE = "缺勤预警";
    private static final String WARNING_CONSECUTIVE = "连续异常预警";
    private static final String WARNING_CONFLICT = "请假/出差冲突预警";
    private static final String LEVEL_LOW = "低";
    private static final String LEVEL_MID = "中";
    private static final String LEVEL_HIGH = "高";
    private static final String PROFILE_NORMAL = "正常";
    private static final String PROFILE_LOW = "轻度异常";
    private static final String PROFILE_MID = "中风险";
    private static final String PROFILE_HIGH = "高风险";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @Autowired
    private AttendanceWarningDao attendanceWarningDao;
    @Autowired
    private YuangongService yuangongService;
    @Autowired
    private QiandaoService qiandaoService;
    @Autowired
    private YuangongqingjiaService yuangongqingjiaService;
    @Autowired
    private YuangongchuchaiService yuangongchuchaiService;

    @Override
    public Map<String, Object> getOverview(Map<String, Object> params) {
        LocalDate statDate = getSingleDate(params);
        AttendanceWindowContext context = buildWindowContext(statDate, statDate);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("statDate", formatDate(statDate));
        data.put("employeeCount", context.employeeList.size());
        data.put("attendanceCount", countAttendance(context, statDate));
        data.put("lateCount", countLate(context, statDate));
        data.put("signOutAbnormalCount", countSignOutAbnormal(context, statDate));
        data.put("absenceCount", countAbsence(context, statDate));
        data.put("leaveCount", countLeave(context, statDate));
        data.put("tripCount", countTrip(context, statDate));
        return data;
    }

    @Override
    public List<Map<String, Object>> getTrend(Map<String, Object> params) {
        LocalDate[] range = getRange(params);
        AttendanceWindowContext context = buildWindowContext(range[0], range[1]);
        List<Map<String, Object>> data = new ArrayList<>();
        for (LocalDate date = range[0]; !date.isAfter(range[1]); date = date.plusDays(1)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("statDate", formatDate(date));
            row.put("lateCount", countLate(context, date));
            row.put("absenceCount", countAbsence(context, date));
            row.put("leaveCount", countLeave(context, date));
            row.put("tripCount", countTrip(context, date));
            data.add(row);
        }
        return data;
    }

    @Override
    public List<Map<String, Object>> getDepartmentRank(Map<String, Object> params) {
        LocalDate[] range = getRange(params);
        Map<String, Object> queryParams = new HashMap<>(params);
        queryParams.put("startDate", formatDate(range[0]));
        queryParams.put("endDate", formatDate(range[1]));
        return attendanceWarningDao.selectDepartmentRank(queryParams);
    }

    @Override
    public Map<String, Object> getWarningDistribution(Map<String, Object> params) {
        LocalDate[] range = getRange(params);
        Map<String, Object> queryParams = new HashMap<>(params);
        queryParams.put("startDate", formatDate(range[0]));
        queryParams.put("endDate", formatDate(range[1]));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("typeList", attendanceWarningDao.selectWarningTypeDistribution(queryParams));
        data.put("levelList", attendanceWarningDao.selectWarningLevelDistribution(queryParams));
        List<AttendanceWarningView> profileCardBase = attendanceWarningDao.selectProfileCardBase(queryParams);
        data.put("profileList", buildProfileDistribution(profileCardBase, queryParams));
        data.put("profileCardList", buildProfileCardList(profileCardBase));
        return data;
    }

    @Override
    public PageUtils getWarningList(Map<String, Object> params) {
        LocalDate[] range = getRange(params);
        Map<String, Object> queryParams = new HashMap<>(params);
        queryParams.put("startDate", formatDate(range[0]));
        queryParams.put("endDate", formatDate(range[1]));
        Page<AttendanceWarningView> page = new Query<AttendanceWarningView>(queryParams).getPage();
        page.setRecords(attendanceWarningDao.selectWarningListView(page, queryParams));
        return new PageUtils(page);
    }

    @Override
    public Map<String, Object> refreshWarnings(Map<String, Object> params) {
        LocalDate[] range = getRange(params);
        int count = refreshWarningsRange(range[0], range[1]);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("startDate", formatDate(range[0]));
        data.put("endDate", formatDate(range[1]));
        data.put("warningCount", count);
        return data;
    }

    private int refreshWarningsRange(LocalDate startDate, LocalDate endDate) {
        int total = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            total += refreshWarningsForDate(date);
        }
        return total;
    }

    private int refreshWarningsForDate(LocalDate statDate) {
        String statDateStr = formatDate(statDate);
        attendanceWarningDao.delete(new EntityWrapper<AttendanceWarningEntity>().eq("stat_date", statDateStr));

        AttendanceWindowContext context = buildWindowContext(statDate.minusDays(6), statDate);
        List<AttendanceWarningEntity> warnings = new ArrayList<>();
        Set<String> dedupe = new HashSet<>();

        for (YuangongEntity employee : context.employeeList) {
            Integer employeeId = employee.getId();
            int lateCount = 0;
            int signOutAbnormalCount = 0;
            for (LocalDate date = statDate.minusDays(6); !date.isAfter(statDate); date = date.plusDays(1)) {
                QiandaoEntity qiandaoEntity = getQiandao(context, employeeId, date);
                if (isSignInAbnormal(qiandaoEntity)) {
                    lateCount++;
                }
                if (isSignOutAbnormal(qiandaoEntity)) {
                    signOutAbnormalCount++;
                }
            }

            if (lateCount >= 3) {
                addWarning(warnings, dedupe, statDate, employeeId, WARNING_LATE, LEVEL_LOW,
                        "最近7天上班签到异常累计" + lateCount + "次");
            }
            if (signOutAbnormalCount >= 3) {
                addWarning(warnings, dedupe, statDate, employeeId, WARNING_SIGNOUT, LEVEL_LOW,
                        "最近7天下班签退异常累计" + signOutAbnormalCount + "次");
            }
            if (isAbsent(context, employeeId, statDate)) {
                addWarning(warnings, dedupe, statDate, employeeId, WARNING_ABSENCE, LEVEL_HIGH,
                        formatDate(statDate) + " 无签到记录且无已通过请假/出差");
            }
            if (hasConflict(context, employeeId, statDate)) {
                addWarning(warnings, dedupe, statDate, employeeId, WARNING_CONFLICT, LEVEL_HIGH,
                        formatDate(statDate) + " 处于请假/出差期间仍有异常考勤记录");
            }
            if (isAbnormalDay(context, employeeId, statDate) && isAbnormalDay(context, employeeId, statDate.minusDays(1))) {
                addWarning(warnings, dedupe, statDate, employeeId, WARNING_CONSECUTIVE, LEVEL_MID,
                        "连续2天存在异常考勤行为");
            }
        }

        for (AttendanceWarningEntity warning : warnings) {
            attendanceWarningDao.insert(warning);
        }
        return warnings.size();
    }

    private AttendanceWindowContext buildWindowContext(LocalDate startDate, LocalDate endDate) {
        AttendanceWindowContext context = new AttendanceWindowContext();
        context.startDate = startDate;
        context.endDate = endDate;
        context.employeeList = yuangongService.selectList(new EntityWrapper<YuangongEntity>());

        List<QiandaoEntity> qiandaoList = qiandaoService.selectList(new EntityWrapper<QiandaoEntity>()
                .between("insert_time", formatDate(startDate), formatDate(endDate)));
        for (QiandaoEntity qiandaoEntity : qiandaoList) {
            LocalDate date = toLocalDate(qiandaoEntity.getInsertTime());
            if (date == null) {
                continue;
            }
            Map<LocalDate, QiandaoEntity> employeeMap = context.qiandaoMap.get(qiandaoEntity.getYuangongId());
            if (employeeMap == null) {
                employeeMap = new HashMap<>();
                context.qiandaoMap.put(qiandaoEntity.getYuangongId(), employeeMap);
            }
            employeeMap.put(date, qiandaoEntity);
        }

        List<YuangongqingjiaEntity> leaveList = yuangongqingjiaService.selectList(
                new EntityWrapper<YuangongqingjiaEntity>().eq("yuangongqingjia_yesno_types", 2));
        for (YuangongqingjiaEntity leave : leaveList) {
            if (leave.getYuangongId() == null || leave.getYuangongqingjiaTime() == null) {
                continue;
            }
            LocalDate leaveStart = toLocalDate(leave.getYuangongqingjiaTime());
            int days = leave.getYuangongqingjiaNumber() == null || leave.getYuangongqingjiaNumber() < 1
                    ? 1 : leave.getYuangongqingjiaNumber();
            for (int i = 0; i < days; i++) {
                LocalDate current = leaveStart.plusDays(i);
                if (current.isBefore(startDate) || current.isAfter(endDate)) {
                    continue;
                }
                getDateSet(context.leaveMap, leave.getYuangongId()).add(current);
            }
        }

        List<YuangongchuchaiEntity> tripList = yuangongchuchaiService.selectList(
                new EntityWrapper<YuangongchuchaiEntity>().eq("yuangongchuchai_yesno_types", 2));
        for (YuangongchuchaiEntity trip : tripList) {
            if (trip.getYuangongId() == null || trip.getYuangongchuchaiKaishiTime() == null) {
                continue;
            }
            LocalDate tripStart = toLocalDate(trip.getYuangongchuchaiKaishiTime());
            LocalDate tripEnd = trip.getYuangongchuchaiJieshuTime() == null
                    ? tripStart : toLocalDate(trip.getYuangongchuchaiJieshuTime());
            long days = ChronoUnit.DAYS.between(tripStart, tripEnd);
            for (int i = 0; i <= days; i++) {
                LocalDate current = tripStart.plusDays(i);
                if (current.isBefore(startDate) || current.isAfter(endDate)) {
                    continue;
                }
                getDateSet(context.tripMap, trip.getYuangongId()).add(current);
            }
        }
        return context;
    }

    private List<Map<String, Object>> buildProfileDistribution(List<AttendanceWarningView> warningViews, Map<String, Object> queryParams) {
        List<ProfileSummary> profileSummaries = buildProfileSummaries(warningViews);
        int totalEmployees = countEmployeesForProfile(queryParams);
        int normalCount = totalEmployees - profileSummaries.size();
        if (normalCount < 0) {
            normalCount = 0;
        }
        int lowRisk = 0;
        int midRisk = 0;
        int highRisk = 0;
        for (ProfileSummary summary : profileSummaries) {
            if (PROFILE_HIGH.equals(summary.profileLevel)) {
                highRisk++;
            } else if (PROFILE_MID.equals(summary.profileLevel)) {
                midRisk++;
            } else {
                lowRisk++;
            }
        }

        List<Map<String, Object>> profileList = new ArrayList<>();
        profileList.add(distributionRow(PROFILE_NORMAL, normalCount));
        profileList.add(distributionRow(PROFILE_LOW, lowRisk));
        profileList.add(distributionRow(PROFILE_MID, midRisk));
        profileList.add(distributionRow(PROFILE_HIGH, highRisk));

        return profileList;
    }

    private List<Map<String, Object>> buildProfileCardList(List<AttendanceWarningView> warningViews) {
        List<ProfileSummary> profileSummaries = buildProfileSummaries(warningViews);
        profileSummaries.sort(Comparator
                .comparingInt(ProfileSummary::sortSeverity)
                .thenComparing(ProfileSummary::getWarningCount, Comparator.reverseOrder())
                .thenComparing(ProfileSummary::getLatestStatDate, Comparator.nullsLast(Comparator.reverseOrder())));

        List<Map<String, Object>> cardList = new ArrayList<>();
        int limit = Math.min(profileSummaries.size(), 6);
        for (int i = 0; i < limit; i++) {
            ProfileSummary summary = profileSummaries.get(i);
            Map<String, Object> card = new LinkedHashMap<>();
            card.put("yuangongId", summary.yuangongId);
            card.put("yuangongUuidNumber", summary.yuangongUuidNumber);
            card.put("yuangongName", summary.yuangongName);
            card.put("bumenName", summary.bumenName);
            card.put("profileLevel", summary.profileLevel);
            card.put("profileTag", summary.profileTag);
            card.put("warningCount", summary.warningCount);
            card.put("latestWarningType", summary.latestWarningType);
            card.put("latestWarningDesc", summary.latestWarningDesc);
            card.put("summaryText", summary.summaryText());
            cardList.add(card);
        }
        return cardList;
    }

    private List<ProfileSummary> buildProfileSummaries(List<AttendanceWarningView> warningViews) {
        Map<Integer, ProfileSummary> summaryMap = new LinkedHashMap<>();
        for (AttendanceWarningView warningView : warningViews) {
            if (warningView.getYuangongId() == null) {
                continue;
            }
            ProfileSummary summary = summaryMap.get(warningView.getYuangongId());
            if (summary == null) {
                summary = new ProfileSummary();
                summary.yuangongId = warningView.getYuangongId();
                summary.yuangongUuidNumber = warningView.getYuangongUuidNumber();
                summary.yuangongName = warningView.getYuangongName();
                summary.bumenName = warningView.getBumenName();
                summaryMap.put(summary.yuangongId, summary);
            }
            summary.warningCount++;
            if (warningView.getWarningType() != null) {
                summary.warningTypes.add(warningView.getWarningType());
            }
            if (warningView.getWarningLevel() != null) {
                int severity = severityLevel(warningView.getWarningLevel());
                if (severity > summary.maxSeverity) {
                    summary.maxSeverity = severity;
                }
            }
            if (WARNING_LATE.equals(warningView.getWarningType())) {
                summary.hasLate = true;
            }
            if (WARNING_SIGNOUT.equals(warningView.getWarningType())) {
                summary.hasSignOut = true;
            }
            if (WARNING_ABSENCE.equals(warningView.getWarningType())) {
                summary.hasAbsence = true;
            }
            if (WARNING_CONSECUTIVE.equals(warningView.getWarningType())) {
                summary.hasConsecutive = true;
            }
            if (WARNING_CONFLICT.equals(warningView.getWarningType())) {
                summary.hasConflict = true;
            }
            Date currentStatDate = warningView.getStatDate();
            if (currentStatDate != null && (summary.latestStatDate == null || currentStatDate.after(summary.latestStatDate)
                    || (currentStatDate.equals(summary.latestStatDate) && severityLevel(warningView.getWarningLevel()) > severityLevel(summary.latestWarningLevel)))) {
                summary.latestStatDate = currentStatDate;
                summary.latestWarningType = warningView.getWarningType();
                summary.latestWarningDesc = warningView.getWarningDesc();
                summary.latestWarningLevel = warningView.getWarningLevel();
            }
        }

        List<ProfileSummary> summaries = new ArrayList<>(summaryMap.values());
        for (ProfileSummary summary : summaries) {
            summarizeProfile(summary);
        }
        return summaries;
    }

    private void summarizeProfile(ProfileSummary summary) {
        if (summary.warningCount <= 0) {
            summary.profileTag = "正常稳定型";
            summary.profileLevel = PROFILE_NORMAL;
            return;
        }
        if (summary.warningTypes.size() >= 2) {
            summary.profileTag = "多异常叠加型";
            summary.profileLevel = PROFILE_HIGH;
            return;
        }
        if (summary.hasConflict) {
            summary.profileTag = "请假/出差冲突型";
            summary.profileLevel = PROFILE_HIGH;
            return;
        }
        if (summary.hasAbsence) {
            summary.profileTag = "缺勤风险型";
            summary.profileLevel = PROFILE_HIGH;
            return;
        }
        if (summary.hasConsecutive) {
            summary.profileTag = "连续异常型";
            summary.profileLevel = PROFILE_MID;
            return;
        }
        if (summary.hasLate) {
            summary.profileTag = "轻度迟到型";
            summary.profileLevel = PROFILE_LOW;
            return;
        }
        summary.profileTag = "签退波动型";
        summary.profileLevel = PROFILE_LOW;
    }

    private int countEmployeesForProfile(Map<String, Object> queryParams) {
        EntityWrapper<YuangongEntity> wrapper = new EntityWrapper<>();
        if (queryParams.get("bumenTypes") != null && String.valueOf(queryParams.get("bumenTypes")).trim().length() > 0) {
            wrapper.eq("bumen_types", queryParams.get("bumenTypes"));
        }
        return yuangongService.selectCount(wrapper);
    }

    private Map<String, Object> distributionRow(String name, int value) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        row.put("value", value);
        return row;
    }

    private int countAttendance(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (getQiandao(context, employee.getId(), date) != null) {
                count++;
            }
        }
        return count;
    }

    private int countLate(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (isSignInAbnormal(getQiandao(context, employee.getId(), date))) {
                count++;
            }
        }
        return count;
    }

    private int countSignOutAbnormal(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (isSignOutAbnormal(getQiandao(context, employee.getId(), date))) {
                count++;
            }
        }
        return count;
    }

    private int countAbsence(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (isAbsent(context, employee.getId(), date)) {
                count++;
            }
        }
        return count;
    }

    private int countLeave(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (isOnApprovedLeave(context, employee.getId(), date)) {
                count++;
            }
        }
        return count;
    }

    private int countTrip(AttendanceWindowContext context, LocalDate date) {
        int count = 0;
        for (YuangongEntity employee : context.employeeList) {
            if (isOnApprovedTrip(context, employee.getId(), date)) {
                count++;
            }
        }
        return count;
    }

    private boolean isAbsent(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        if (isOnApprovedLeave(context, employeeId, date) || isOnApprovedTrip(context, employeeId, date)) {
            return false;
        }
        return getQiandao(context, employeeId, date) == null;
    }

    private boolean hasConflict(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        if (!isOnApprovedLeave(context, employeeId, date) && !isOnApprovedTrip(context, employeeId, date)) {
            return false;
        }
        QiandaoEntity qiandaoEntity = getQiandao(context, employeeId, date);
        return qiandaoEntity != null && (isSignInAbnormal(qiandaoEntity) || isSignOutAbnormal(qiandaoEntity));
    }

    private boolean isAbnormalDay(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        if (date == null || date.isBefore(context.startDate) || date.isAfter(context.endDate)) {
            return false;
        }
        if (hasConflict(context, employeeId, date)) {
            return true;
        }
        if (isAbsent(context, employeeId, date)) {
            return true;
        }
        QiandaoEntity qiandaoEntity = getQiandao(context, employeeId, date);
        return isSignInAbnormal(qiandaoEntity) || isSignOutAbnormal(qiandaoEntity);
    }

    private boolean isOnApprovedLeave(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        return context.leaveMap.containsKey(employeeId) && context.leaveMap.get(employeeId).contains(date);
    }

    private boolean isOnApprovedTrip(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        return context.tripMap.containsKey(employeeId) && context.tripMap.get(employeeId).contains(date);
    }

    private QiandaoEntity getQiandao(AttendanceWindowContext context, Integer employeeId, LocalDate date) {
        Map<LocalDate, QiandaoEntity> employeeMap = context.qiandaoMap.get(employeeId);
        if (employeeMap == null) {
            return null;
        }
        return employeeMap.get(date);
    }

    private boolean isSignInAbnormal(QiandaoEntity qiandaoEntity) {
        return qiandaoEntity != null
                && qiandaoEntity.getQiandaoShangbanTypes() != null
                && !Integer.valueOf(2).equals(qiandaoEntity.getQiandaoShangbanTypes());
    }

    private boolean isSignOutAbnormal(QiandaoEntity qiandaoEntity) {
        return qiandaoEntity != null
                && qiandaoEntity.getQiandaoXiabanTypes() != null
                && !Integer.valueOf(2).equals(qiandaoEntity.getQiandaoXiabanTypes());
    }

    private void addWarning(List<AttendanceWarningEntity> warnings, Set<String> dedupe, LocalDate statDate,
                            Integer employeeId, String warningType, String warningLevel, String warningDesc) {
        String key = formatDate(statDate) + "_" + employeeId + "_" + warningType;
        if (dedupe.contains(key)) {
            return;
        }
        dedupe.add(key);
        AttendanceWarningEntity warning = new AttendanceWarningEntity();
        warning.setStatDate(toDate(statDate));
        warning.setYuangongId(employeeId);
        warning.setWarningType(warningType);
        warning.setWarningLevel(warningLevel);
        warning.setWarningDesc(warningDesc);
        warning.setCreateTime(new Date());
        warnings.add(warning);
    }

    private Set<LocalDate> getDateSet(Map<Integer, Set<LocalDate>> dateMap, Integer employeeId) {
        Set<LocalDate> set = dateMap.get(employeeId);
        if (set == null) {
            set = new HashSet<>();
            dateMap.put(employeeId, set);
        }
        return set;
    }

    private LocalDate[] getRange(Map<String, Object> params) {
        if (params == null) {
            params = Collections.emptyMap();
        }
        String startDate = stringValue(params.get("startDate"));
        String endDate = stringValue(params.get("endDate"));
        LocalDate end = endDate == null ? LocalDate.now() : LocalDate.parse(endDate, DATE_FORMATTER);
        LocalDate start = startDate == null ? end.minusDays(6) : LocalDate.parse(startDate, DATE_FORMATTER);
        if (start.isAfter(end)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }
        return new LocalDate[]{start, end};
    }

    private LocalDate getSingleDate(Map<String, Object> params) {
        if (params == null) {
            return LocalDate.now();
        }
        String statDate = stringValue(params.get("statDate"));
        if (statDate == null) {
            statDate = stringValue(params.get("endDate"));
        }
        return statDate == null ? LocalDate.now() : LocalDate.parse(statDate, DATE_FORMATTER);
    }

    private String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZONE_ID).toLocalDate();
    }

    private Date toDate(LocalDate date) {
        return java.sql.Date.valueOf(date);
    }

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return text.length() == 0 ? null : text;
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private int severityLevel(String warningLevel) {
        if (LEVEL_HIGH.equals(warningLevel)) {
            return 3;
        }
        if (LEVEL_MID.equals(warningLevel)) {
            return 2;
        }
        return 1;
    }

    private static class ProfileSummary {
        private Integer yuangongId;
        private String yuangongUuidNumber;
        private String yuangongName;
        private String bumenName;
        private int warningCount;
        private int maxSeverity;
        private boolean hasLate;
        private boolean hasSignOut;
        private boolean hasAbsence;
        private boolean hasConsecutive;
        private boolean hasConflict;
        private String latestWarningType;
        private String latestWarningDesc;
        private String latestWarningLevel = LEVEL_LOW;
        private Date latestStatDate;
        private String profileTag;
        private String profileLevel;
        private Set<String> warningTypes = new HashSet<>();

        private int sortSeverity() {
            if (PROFILE_HIGH.equals(profileLevel)) {
                return 0;
            }
            if (PROFILE_MID.equals(profileLevel)) {
                return 1;
            }
            if (PROFILE_LOW.equals(profileLevel)) {
                return 2;
            }
            return 3;
        }

        private Integer getWarningCount() {
            return warningCount;
        }

        private Date getLatestStatDate() {
            return latestStatDate;
        }

        private String summaryText() {
            return "近7天触发" + warningCount + "次预警，当前画像为" + profileTag;
        }
    }

    private static class AttendanceWindowContext {
        private LocalDate startDate;
        private LocalDate endDate;
        private List<YuangongEntity> employeeList = new ArrayList<>();
        private Map<Integer, Map<LocalDate, QiandaoEntity>> qiandaoMap = new HashMap<>();
        private Map<Integer, Set<LocalDate>> leaveMap = new HashMap<>();
        private Map<Integer, Set<LocalDate>> tripMap = new HashMap<>();
    }
}
