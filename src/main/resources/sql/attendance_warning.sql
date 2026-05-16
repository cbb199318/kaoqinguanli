CREATE TABLE IF NOT EXISTS `attendance_warning` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `stat_date` date NOT NULL COMMENT '预警所属日期',
  `yuangong_id` int(11) NOT NULL COMMENT '员工',
  `warning_type` varchar(100) NOT NULL COMMENT '预警类型',
  `warning_level` varchar(20) NOT NULL COMMENT '预警等级',
  `warning_desc` varchar(500) DEFAULT NULL COMMENT '预警描述',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_attendance_warning` (`stat_date`, `yuangong_id`, `warning_type`),
  KEY `idx_attendance_warning_yuangong` (`yuangong_id`),
  KEY `idx_attendance_warning_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤预警表';
