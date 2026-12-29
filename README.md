# 大学成绩管理系统

面向高校教学场景的前后端分离课程设计项目，覆盖学生、教师、课程、教学班、成绩审核发布、学生查询和统计分析。后端使用 Spring Boot 4，前端使用 Vue 3，提供 MySQL 8 脚本与 Docker Compose 部署文件。

GitHub 仓库：https://github.com/1120245688/grade-management-system

## 1. 技术栈

- 后端：JDK 21、Spring Boot 4.0、Spring Security、JWT、MyBatis、Maven。
- 前端：Vue 3、Vite、Vue Router、Pinia、Element Plus、ECharts、Axios。
- 数据库：MySQL 8；本地演示默认使用 H2 的 MySQL 兼容模式，启动即自动建表并导入同一套测试数据。
- 部署：MySQL、后端、Vue/Nginx 三容器 Docker Compose。

## 2. 主要功能

| 角色 | 功能 |
|---|---|
| 管理员 | 工作台、学生维护、教师查询、课程维护、教学班创建、成绩审核/退回/发布、成绩查询、统计分析、操作日志 |
| 教师 | 工作台、本人教学班、批量成绩录入、草稿保存、提交审核、本人成绩查询、统计分析 |
| 学生 | 个人工作台、已发布成绩查询、平均分与已获学分、个人中心 |

总评成绩按“平时 20% + 期中 20% + 期末 60%”计算。状态依次为 DRAFT（草稿）、SUBMITTED（待审核）、APPROVED（待发布）、PUBLISHED（已发布），审核退回为 REJECTED。

## 3. 项目目录

```text
grade-management-system/
├─ backend/                 Spring Boot 后端
│  ├─ src/main/java/        控制器、服务、Mapper、安全与配置
│  ├─ src/main/resources/   配置及本地 H2 初始化脚本
│  └─ src/test/             数据与工作流测试
├─ frontend/                Vue 3 前端
│  ├─ src/api/              Axios 与接口封装
│  ├─ src/layout/           响应式主布局
│  ├─ src/views/            各角色业务页面
│  └─ nginx.conf            生产环境反向代理
├─ sql/
│  ├─ schema.sql            MySQL 建表脚本
│  ├─ data.sql              MySQL 测试数据脚本
│  └─ init.sql              建表和测试数据合并脚本
├─ scripts/                 测试数据生成脚本
├─ docker-compose.yml       三容器部署
├─ AI使用说明.md
└─ AI对话记录.md
```

## 4. 演示账号

三个账号初始密码均为 `123456`。

| 角色 | 账号 | 姓名 |
|---|---|---|
| 管理员 | `admin` | 林晓岚 |
| 教师 | `T2024001` | 陈志远 |
| 学生 | `2024010101` | 苏雨桐 |

测试数据包含 4 个学院、8 个专业、24 个行政班、960 名学生、86 名教师、48 门课程、96 个教学班、6,840 条成绩、3 个学期和 1,047 个账号。教师 `T2024001` 的第一个教学班为可编辑草稿，管理员第二个教学班为待审核、第三个教学班为待发布，便于连续演示。

## 5. 在 IDEA 中运行（本机最简方式）

### 5.1 后端

1. 使用 IDEA 打开项目根目录，等待 Maven 自动导入 `pom.xml`。
2. Project SDK 选择 JDK 21 或更高版本，语言级别选择 21。
3. 打开 `backend/src/main/java/com/jxust/grade/GradeManagementApplication.java`，点击 `main` 方法左侧运行按钮。
4. 控制台出现启动完成后，访问 `http://localhost:8080/api/health`，返回 `status: UP` 即正常。

默认 H2 模式不需要安装、配置或连接 MySQL，也不会影响本机已有数据库。每次重启都会恢复初始演示数据。

### 5.2 前端

在 IDEA 下方 Terminal 执行：

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。Vite 会把 `/api` 请求转发到 8080 端口。

### 5.3 推荐演示顺序

1. 教师登录，进入“成绩录入”，修改一项成绩，保存草稿并提交审核。
2. 退出后管理员登录，进入“成绩审核”，查看明细并审核通过，再切到“待发布”执行发布。
3. 学生登录，在“我的成绩”查看已发布成绩。
4. 管理员进入“统计分析”和“操作日志”，查看图表及流程记录。

## 6. 使用 MySQL 运行

先在本机 MySQL 执行：

```bash
mysql -u root -p < sql/init.sql
```

修改 `backend/src/main/resources/application-mysql.yml` 中的账号密码，或在启动环境中设置 `MYSQL_USER`、`MYSQL_PASSWORD`，然后用 `mysql` profile 启动：

```bash
mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=mysql
```

也可以直接运行 JAR：

```bash
mvn -f backend/pom.xml clean package
java -jar backend/target/grade-management-backend-1.0.0.jar --spring.profiles.active=mysql
```

## 7. Docker 部署

安装并启动 Docker Desktop 后，在项目根目录执行：

```bash
docker compose up -d --build
```

- 系统入口：`http://localhost:8081`
- 后端健康检查：`http://localhost:8080/api/health`
- MySQL 映射端口：宿主机 3307，避免与本机 3306 冲突。

查看状态与日志：

```bash
docker compose ps
docker compose logs -f backend
```

停止服务：

```bash
docker compose down
```

如需连同 Docker 数据卷一起清空并重新导入，执行 `docker compose down -v`。该命令会删除本项目的 Docker 演示数据，不要在有重要数据的同名卷上执行。

## 8. 测试与打包

```bash
mvn -f backend/pom.xml test
cd frontend && npm run build
```

源码提交不包含 `target`、`node_modules`、`dist` 和本地 IDE 文件。SQL 可单独提交，也可用 `sql/init.sql` 一次完成初始化。

## 9. GitHub 仓库

项目源码已上传至公开仓库：

```text
https://github.com/1120245688/grade-management-system
```

默认分支为 `main`。克隆项目：

```bash
git clone https://github.com/1120245688/grade-management-system.git
cd grade-management-system
```

## 10. 常见问题

- **Maven 显示 Java 8**：将 IDEA 的 Project SDK、Maven Runner JRE 都改为 JDK 21，不能仅修改系统环境变量。
- **前端页面能打开但提示网络失败**：先确认后端 8080 已启动，再启动前端。
- **端口被占用**：修改后端 `server.port`、前端 `vite.config.js` 的端口与代理目标。
- **修改成绩提示状态不可修改**：只有 DRAFT 和 REJECTED 状态可以编辑；提交后需要管理员退回。
- **学生看不到草稿或待审核成绩**：这是权限设计，只有 PUBLISHED 成绩对学生公开。
