-- 轻量版考勤分析与预警演示数据
-- 适用页面默认查询区间：2026-05-10 ~ 2026-05-16

-- 让基础字典与员工信息更易读
UPDATE `dictionary` SET `index_name` = '研发部' WHERE `dic_code` = 'bumen_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '运营部' WHERE `dic_code` = 'bumen_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '主管' WHERE `dic_code` = 'zhiwei_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '专员' WHERE `dic_code` = 'zhiwei_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '启用' WHERE `dic_code` = 'jinyong_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '禁用' WHERE `dic_code` = 'jinyong_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '迟到/异常' WHERE `dic_code` = 'qiandao_shangban_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '正常' WHERE `dic_code` = 'qiandao_shangban_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '缺勤' WHERE `dic_code` = 'qiandao_shangban_types' AND `code_index` = 3;
UPDATE `dictionary` SET `index_name` = '早退/异常' WHERE `dic_code` = 'qiandao_xiaban_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '正常' WHERE `dic_code` = 'qiandao_xiaban_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '未签退' WHERE `dic_code` = 'qiandao_xiaban_types' AND `code_index` = 3;
UPDATE `dictionary` SET `index_name` = '待审核' WHERE `dic_code` = 'yuangongqingjia_yesno_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '已通过' WHERE `dic_code` = 'yuangongqingjia_yesno_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '已拒绝' WHERE `dic_code` = 'yuangongqingjia_yesno_types' AND `code_index` = 3;
UPDATE `dictionary` SET `index_name` = '待审核' WHERE `dic_code` = 'yuangongchuchai_yesno_types' AND `code_index` = 1;
UPDATE `dictionary` SET `index_name` = '已通过' WHERE `dic_code` = 'yuangongchuchai_yesno_types' AND `code_index` = 2;
UPDATE `dictionary` SET `index_name` = '已拒绝' WHERE `dic_code` = 'yuangongchuchai_yesno_types' AND `code_index` = 3;

UPDATE `yuangong`
SET
  `yuangong_uuid_number` = 'YG001',
  `yuangong_name` = '张三',
  `bumen_types` = 1,
  `zhiwei_types` = 2,
  `jinyong_types` = 1
WHERE `id` = 1;

UPDATE `yuangong`
SET
  `yuangong_uuid_number` = 'YG002',
  `yuangong_name` = '李四',
  `bumen_types` = 2,
  `zhiwei_types` = 2,
  `jinyong_types` = 1
WHERE `id` = 2;

UPDATE `yuangong`
SET
  `yuangong_uuid_number` = 'YG003',
  `yuangong_name` = '王敏',
  `bumen_types` = 2,
  `zhiwei_types` = 1,
  `jinyong_types` = 1
WHERE `id` = 3;

-- 清理会影响演示区间的旧数据
DELETE FROM `attendance_warning`
WHERE `stat_date` BETWEEN '2026-05-10' AND '2026-05-16';

DELETE FROM `qiandao`
WHERE `insert_time` BETWEEN '2026-05-09' AND '2026-05-16';

DELETE FROM `yuangongqingjia`;
DELETE FROM `yuangongchuchai`;
DELETE FROM `yuangong` WHERE `id` IN (4, 5, 6);

INSERT INTO `yuangong` (
  `id`,
  `username`,
  `password`,
  `yuangong_uuid_number`,
  `yuangong_name`,
  `yuangong_phone`,
  `yuangong_id_number`,
  `yuangong_photo`,
  `sex_types`,
  `yuangong_email`,
  `bumen_types`,
  `zhiwei_types`,
  `jinyong_types`,
  `create_time`
) VALUES
  (4, 'a4', '123456', 'YG004', '赵强', '17703786904', '410224199010102004', 'upload/yuangong1.jpg', 1, '4@qq.com', 1, 2, 1, '2026-04-14 10:31:47'),
  (5, 'a5', '123456', 'YG005', '陈琳', '17703786905', '410224199010102005', 'upload/yuangong2.jpg', 2, '5@qq.com', 1, 1, 1, '2026-04-14 10:31:47'),
  (6, 'a6', '123456', 'YG006', '周凯', '17703786906', '410224199010102006', 'upload/yuangong3.jpg', 1, '6@qq.com', 2, 2, 1, '2026-04-14 10:31:47');

-- 请假/出差演示数据
INSERT INTO `yuangongqingjia` (
  `yuangong_id`,
  `yuangongqingjia_text`,
  `yuangongqingjia_types`,
  `insert_time`,
  `yuangongqingjia_time`,
  `yuangongqingjia_number`,
  `yuangongqingjia_yesno_types`,
  `yuangongqingjia_yesno_text`,
  `yuangongqingjia_shenhe_time`,
  `create_time`
) VALUES
  (3, '家中有事，申请两天事假', 1, '2026-05-14 10:00:00', '2026-05-15 09:00:00', 2, 2, '审批通过', '2026-05-14 11:00:00', '2026-05-14 10:00:00');

INSERT INTO `yuangongchuchai` (
  `yuangong_id`,
  `yuangongchuchai_name`,
  `yuangongchuchai_text`,
  `yuangongchuchai_address`,
  `yuangongchuchai_types`,
  `yuangongchuchai_kaishi_time`,
  `yuangongchuchai_jieshu_time`,
  `yuangongchuchai_jiaotonggongju_types`,
  `yuzhi_feiyong`,
  `insert_time`,
  `yuangongchuchai_yesno_types`,
  `yuangongchuchai_yesno_text`,
  `yuangongchuchai_shenhe_time`,
  `create_time`
) VALUES
  (3, '客户拜访', '前往合作客户现场沟通项目进展', '杭州', 1, '2026-05-13 09:00:00', '2026-05-13 18:00:00', 1, 500.00, '2026-05-12 16:00:00', 2, '审批通过', '2026-05-12 18:00:00', '2026-05-12 16:00:00');

-- 近7天签到演示数据
-- 规则说明：
-- 2 = 正常，1/3 会被当前分析逻辑视为异常
INSERT INTO `qiandao` (
  `yuangong_id`,
  `qiandao_shangban_time`,
  `qiandao_shangban_types`,
  `qiandao_xiaban_time`,
  `qiandao_xiaban_types`,
  `insert_time`,
  `create_time`
) VALUES
  -- 张三：制造“迟到预警 + 签退异常预警”
  (1, '2026-05-10 09:18:00', 1, '2026-05-10 18:06:00', 2, '2026-05-10', '2026-05-10 18:06:00'),
  (1, '2026-05-11 08:55:00', 2, '2026-05-11 17:21:00', 1, '2026-05-11', '2026-05-11 17:21:00'),
  (1, '2026-05-12 09:26:00', 1, '2026-05-12 18:02:00', 2, '2026-05-12', '2026-05-12 18:02:00'),
  (1, '2026-05-13 08:52:00', 2, '2026-05-13 17:18:00', 1, '2026-05-13', '2026-05-13 17:18:00'),
  (1, '2026-05-14 08:57:00', 2, '2026-05-14 17:16:00', 1, '2026-05-14', '2026-05-14 17:16:00'),
  (1, '2026-05-15 08:50:00', 2, '2026-05-15 18:03:00', 2, '2026-05-15', '2026-05-15 18:03:00'),
  (1, '2026-05-16 09:22:00', 1, '2026-05-16 18:05:00', 2, '2026-05-16', '2026-05-16 18:05:00'),

  -- 李四：制造“缺勤预警 + 连续异常预警”
  (2, '2026-05-10 08:48:00', 2, '2026-05-10 18:01:00', 2, '2026-05-10', '2026-05-10 18:01:00'),
  (2, '2026-05-11 08:51:00', 2, '2026-05-11 18:04:00', 2, '2026-05-11', '2026-05-11 18:04:00'),
  (2, '2026-05-12 08:53:00', 2, '2026-05-12 18:02:00', 2, '2026-05-12', '2026-05-12 18:02:00'),
  (2, '2026-05-13 08:49:00', 2, '2026-05-13 18:00:00', 2, '2026-05-13', '2026-05-13 18:00:00'),
  (2, '2026-05-14 08:54:00', 2, '2026-05-14 18:03:00', 2, '2026-05-14', '2026-05-14 18:03:00'),

  -- 王敏：制造“请假冲突预警”，并保留1天出差、2天请假
  (3, '2026-05-10 08:46:00', 2, '2026-05-10 18:02:00', 2, '2026-05-10', '2026-05-10 18:02:00'),
  (3, '2026-05-11 08:50:00', 2, '2026-05-11 18:00:00', 2, '2026-05-11', '2026-05-11 18:00:00'),
  (3, '2026-05-12 08:47:00', 2, '2026-05-12 18:01:00', 2, '2026-05-12', '2026-05-12 18:01:00'),
  (3, '2026-05-14 08:45:00', 2, '2026-05-14 18:03:00', 2, '2026-05-14', '2026-05-14 18:03:00'),
  (3, '2026-05-16 09:40:00', 1, '2026-05-16 18:01:00', 2, '2026-05-16', '2026-05-16 18:01:00'),

  -- 赵强：制造“轻度迟到型 / 轻度异常”
  (4, '2026-05-09 08:50:00', 2, '2026-05-09 18:02:00', 2, '2026-05-09', '2026-05-09 18:02:00'),
  (4, '2026-05-10 09:12:00', 1, '2026-05-10 18:01:00', 2, '2026-05-10', '2026-05-10 18:01:00'),
  (4, '2026-05-11 08:52:00', 2, '2026-05-11 18:02:00', 2, '2026-05-11', '2026-05-11 18:02:00'),
  (4, '2026-05-12 09:15:00', 1, '2026-05-12 18:00:00', 2, '2026-05-12', '2026-05-12 18:00:00'),
  (4, '2026-05-13 08:49:00', 2, '2026-05-13 18:03:00', 2, '2026-05-13', '2026-05-13 18:03:00'),
  (4, '2026-05-14 09:08:00', 1, '2026-05-14 18:04:00', 2, '2026-05-14', '2026-05-14 18:04:00'),
  (4, '2026-05-15 08:53:00', 2, '2026-05-15 18:02:00', 2, '2026-05-15', '2026-05-15 18:02:00'),
  (4, '2026-05-16 08:51:00', 2, '2026-05-16 18:00:00', 2, '2026-05-16', '2026-05-16 18:00:00'),

  -- 陈琳：制造“连续异常型 / 中风险”
  (5, '2026-05-10 08:50:00', 2, '2026-05-10 18:03:00', 2, '2026-05-10', '2026-05-10 18:03:00'),
  (5, '2026-05-11 08:52:00', 2, '2026-05-11 18:00:00', 2, '2026-05-11', '2026-05-11 18:00:00'),
  (5, '2026-05-12 08:49:00', 2, '2026-05-12 18:02:00', 2, '2026-05-12', '2026-05-12 18:02:00'),
  (5, '2026-05-13 08:47:00', 2, '2026-05-13 18:04:00', 2, '2026-05-13', '2026-05-13 18:04:00'),
  (5, '2026-05-14 08:55:00', 2, '2026-05-14 18:01:00', 2, '2026-05-14', '2026-05-14 18:01:00'),
  (5, '2026-05-15 09:18:00', 1, '2026-05-15 18:02:00', 2, '2026-05-15', '2026-05-15 18:02:00'),
  (5, '2026-05-16 08:50:00', 2, '2026-05-16 17:16:00', 1, '2026-05-16', '2026-05-16 17:16:00'),

  -- 周凯：制造“正常稳定型 / 正常”
  (6, '2026-05-10 08:48:00', 2, '2026-05-10 18:03:00', 2, '2026-05-10', '2026-05-10 18:03:00'),
  (6, '2026-05-11 08:51:00', 2, '2026-05-11 18:01:00', 2, '2026-05-11', '2026-05-11 18:01:00'),
  (6, '2026-05-12 08:53:00', 2, '2026-05-12 18:02:00', 2, '2026-05-12', '2026-05-12 18:02:00'),
  (6, '2026-05-13 08:49:00', 2, '2026-05-13 18:00:00', 2, '2026-05-13', '2026-05-13 18:00:00'),
  (6, '2026-05-14 08:54:00', 2, '2026-05-14 18:03:00', 2, '2026-05-14', '2026-05-14 18:03:00'),
  (6, '2026-05-15 08:52:00', 2, '2026-05-15 18:02:00', 2, '2026-05-15', '2026-05-15 18:02:00'),
  (6, '2026-05-16 08:50:00', 2, '2026-05-16 18:01:00', 2, '2026-05-16', '2026-05-16 18:01:00');
