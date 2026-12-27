# 学生作业管理系统

基于 Web 的学生作业管理系统，包含后端服务、管理端前端与用户端前端，支持作业发布、学生提交、教师批改与成绩查询等功能。

## 技术栈

- 后端：Spring Boot 2.2.2 + MyBatis-Plus + MySQL 8.0（端口 8080）
- 管理端：Vue3 + Element Plus（端口 8081）
- 用户端：Vue3 + Element Plus（端口 8082）

## 目录结构

```
StudentHomeworkManagementSystem/
├── 1.JavaSpringBoot    后端服务
├── 2.VueAdmin          管理端前端
├── 3.VueUser           用户端前端
├── 4.MysqlDatabase     数据库脚本（不纳入仓库，需自行准备）
├── 一键启动全部.bat     一键启动后端 + 管理端 + 用户端
├── 1-启动后端.bat
├── 2-启动管理端.bat
├── 3-启动用户端.bat
├── 0-环境自检.bat
└── 运行说明.txt         详细运行与排错说明
```

> 数据库脚本 `4.MysqlDatabase/cl76271246.sql` 未随仓库提交，请自行准备并导入。

## 环境要求

- JDK 8
- Maven 3.6+
- Node.js 14+
- MySQL 8.0

## 快速开始

### 1. 导入数据库

先用本地的 `cl76271246.sql` 脚本创建数据库 `cl76271246` 并导入演示数据：

```bash
mysql -uroot -p < 4.MysqlDatabase/cl76271246.sql
```

也可用 Navicat / MySQL Workbench 直接运行该脚本。

### 2. 配置数据库连接

打开 `1.JavaSpringBoot/src/main/resources/application.yml`，第 17 行为：

```yaml
password: your_password
```

把 `your_password` 改成本机 MySQL 的 root 密码。若用户名、库名、端口不同请一并修改。

### 3. 启动项目

Windows 下可直接双击 `一键启动全部.bat`，自动弹出后端、管理端、用户端三个窗口；也可分别启动：

```bash
# 后端（在 1.JavaSpringBoot 目录下）
mvn spring-boot:run

# 管理端（在 2.VueAdmin 目录下，首次需 npm install）
npm install
npm run serve

# 用户端（在 3.VueUser 目录下，首次需 npm install）
npm install
npm run serve
```

### 4. 访问地址

| 端 | 地址 |
| --- | --- |
| 管理端 | http://localhost:8081 |
| 用户端 | http://localhost:8082 |
| 后端接口 | http://localhost:8080/cl76271246 |

## 测试账号

密码区分大小写。

| 端 | 角色 | 账号 | 密码 |
| --- | --- | --- | --- |
| 管理端 | 管理员 | admin | admin |
| 管理端 | 教师 | 教师工号1 | 123456 |
| 用户端 | 学生 | 学号1 ~ 学号30 | 123456 |
| 用户端 | 教师 | 教师工号1 ~ 教师工号12 | 123456 |

## 功能要点

- 作业截止时间校验
- 提交附件自动重命名（学号_姓名_作业名.扩展名）
- 作业批改与成绩查询
- 管理端首页数据看板
- 收藏、公告、留言等基础功能

更多说明与常见问题见 `运行说明.txt`。
