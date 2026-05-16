package com.entity;

import com.annotation.ColumnInfo;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;

/**
 * 考勤预警
 */
@TableName("attendance_warning")
public class AttendanceWarningEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    public AttendanceWarningEntity() {
    }

    public AttendanceWarningEntity(T t) {
        try {
            BeanUtils.copyProperties(this, t);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    @TableId(type = IdType.AUTO)
    @ColumnInfo(comment = "主键", type = "int(11)")
    @TableField(value = "id")
    private Integer id;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat
    @ColumnInfo(comment = "预警所属日期", type = "date")
    @TableField(value = "stat_date")
    private Date statDate;

    @ColumnInfo(comment = "员工", type = "int(11)")
    @TableField(value = "yuangong_id")
    private Integer yuangongId;

    @ColumnInfo(comment = "预警类型", type = "varchar(100)")
    @TableField(value = "warning_type")
    private String warningType;

    @ColumnInfo(comment = "预警等级", type = "varchar(20)")
    @TableField(value = "warning_level")
    private String warningLevel;

    @ColumnInfo(comment = "预警描述", type = "varchar(500)")
    @TableField(value = "warning_desc")
    private String warningDesc;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    @ColumnInfo(comment = "创建时间", type = "timestamp")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getStatDate() {
        return statDate;
    }

    public void setStatDate(Date statDate) {
        this.statDate = statDate;
    }

    public Integer getYuangongId() {
        return yuangongId;
    }

    public void setYuangongId(Integer yuangongId) {
        this.yuangongId = yuangongId;
    }

    public String getWarningType() {
        return warningType;
    }

    public void setWarningType(String warningType) {
        this.warningType = warningType;
    }

    public String getWarningLevel() {
        return warningLevel;
    }

    public void setWarningLevel(String warningLevel) {
        this.warningLevel = warningLevel;
    }

    public String getWarningDesc() {
        return warningDesc;
    }

    public void setWarningDesc(String warningDesc) {
        this.warningDesc = warningDesc;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
