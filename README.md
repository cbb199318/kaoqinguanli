# 考勤管理系统

基于 `Spring Boot + MyBatis-Plus + MySQL + Vue2 + Element UI + ECharts` 的考勤管理系统，包含员工签到、请假、出差、薪资、公告、档案等基础模块，并新增了轻量版“考勤分析预警大屏”。

## 当前版本重点

- 新增 `attendance_warning` 预警结果表
- 新增管理员专用 `考勤分析预警大屏`
- 支持近 7 天异常趋势、部门异常排名、预警严重程度占比、员工风险状态占比、重点员工画像
- 提供演示 SQL，可快速生成答辩所需模拟数据

## 技术栈

- 后端：Spring Boot、MyBatis-Plus、MySQL
- 前端：Vue2、Element UI、ECharts
- 构建：Maven、npm、Vue CLI

## 目录说明

- `src/main/java`：后端业务代码
- `src/main/resources/sql`：预警表、菜单、演示数据 SQL
- `src/main/resources/admin/admin`：前端工程
- `docs`：产品设计文档与操作文档

## 快速启动

1. 准备 MySQL 数据库 `kaoqinguanli`
2. 修改 [application.yml](/Volumes/data/workspace/kaoqinguanli/src/main/resources/application.yml) 中数据库连接
3. 启动后端：

```bash
mvn spring-boot:run
```

4. 如需重新构建前端：

```bash
cd src/main/resources/admin/admin
NODE_OPTIONS=--openssl-legacy-provider npm run build
```

5. 默认访问地址：

- 后端上下文：`http://127.0.0.1:8080/kaoqinguanli`
- 管理端：`http://127.0.0.1:8080/kaoqinguanli/admin/dist/index.html#/login`

## 演示数据

预警相关 SQL 位于：

- [attendance_warning.sql](/Volumes/data/workspace/kaoqinguanli/src/main/resources/sql/attendance_warning.sql)
- [attendance_analysis_menu.sql](/Volumes/data/workspace/kaoqinguanli/src/main/resources/sql/attendance_analysis_menu.sql)
- [attendance_analysis_demo_data.sql](/Volumes/data/workspace/kaoqinguanli/src/main/resources/sql/attendance_analysis_demo_data.sql)

## 默认账号

- 管理员：`admin / admin`
- 演示员工：`a1` ~ `a6`，密码一般为 `123456`

## 文档

- [产品设计文档](</Volumes/data/workspace/kaoqinguanli/docs/产品设计文档.md>)
- [操作文档](</Volumes/data/workspace/kaoqinguanli/docs/操作文档.md>)
