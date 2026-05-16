package com.entity.view;

import com.baomidou.mybatisplus.annotations.TableName;
import com.entity.AttendanceWarningEntity;

import java.io.Serializable;

/**
 * 考勤预警视图
 */
@TableName("attendance_warning")
public class AttendanceWarningView extends AttendanceWarningEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    private String yuangongUuidNumber;
    private String yuangongName;
    private Integer bumenTypes;
    private String bumenName;

    public String getYuangongUuidNumber() {
        return yuangongUuidNumber;
    }

    public void setYuangongUuidNumber(String yuangongUuidNumber) {
        this.yuangongUuidNumber = yuangongUuidNumber;
    }

    public String getYuangongName() {
        return yuangongName;
    }

    public void setYuangongName(String yuangongName) {
        this.yuangongName = yuangongName;
    }

    public Integer getBumenTypes() {
        return bumenTypes;
    }

    public void setBumenTypes(Integer bumenTypes) {
        this.bumenTypes = bumenTypes;
    }

    public String getBumenName() {
        return bumenName;
    }

    public void setBumenName(String bumenName) {
        this.bumenName = bumenName;
    }
}
