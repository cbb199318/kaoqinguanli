DELETE FROM `menu`
WHERE `role_en_name` = 'users'
  AND `direction` = 'back'
  AND `yiji_menu_name` IN ('考勤分析预警', '考勤分析预警大屏');

INSERT INTO `menu` (
  `role_zh_name`,
  `role_en_name`,
  `direction`,
  `yiji_menu_name`,
  `yiji_menu_icon`,
  `erji_menu`,
  `beizhu`,
  `insert_time`,
  `update_time`,
  `create_time`
) VALUES (
  '管理员',
  'users',
  'back',
  '考勤分析预警大屏',
  'el-icon-data-analysis',
  '[["attendanceDashboard","查看"]]',
  '单页考勤分析预警大屏菜单',
  NOW(),
  NOW(),
  NOW()
);
