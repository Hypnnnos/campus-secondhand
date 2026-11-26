# 淘学集市 · 校园二手商品交易平台

> 软件开发实践课程大作业
> 技术栈：Spring Boot 3.5 + Vue 3 + MyBatis-Plus + MySQL 8.0

## 一、项目简介

面向校园场景的二手交易平台，包含 **用户端、商家端、管理端** 三套界面，覆盖：

- 用户/商家注册（图片验证码、资质上传、管理员审核）
- 商品发布、审核、上下架、多图、搜索与多维排序
- 购物车、多商家拆单、钱包支付、积分抵扣
- **资金托管**：下单后货款进入平台中间账户，确认收货后结算给商家
- **7 天自动确认**：超时未确认，定时任务自动结算
- **24 小时退货**：收货后 24 小时内可申请，商家审核后退款
- 商品评价、商家服务评价、商家评价买家（三方互评）
- 商家等级与平台费率（0.1% ~ 1%），按成交额与好评率自动升级
- 加分功能：首页轮播图、平台/商家黑名单、商家限时封禁、关闭店铺

## 二、目录结构

```
campus-secondhand/
├── backend/                 Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/campus/secondhand/
│       ├── controller/      接口层（RESTful）
│       ├── service/         业务层（事务、托管结算、退货）
│       ├── mapper/          数据访问层（MyBatis-Plus）
│       ├── entity/          实体类
│       ├── dto/ vo/         入参/出参
│       ├── config/          跨域、静态资源、分页、演示图片初始化
│       ├── security/        JWT、拦截器、角色注解
│       ├── aspect/          AOP 操作日志
│       └── task/            定时任务
├── frontend/                Vue 3 前端
│   └── src/
│       ├── views/           用户端 / 商家端 / 管理端页面
│       ├── layouts/         商城布局、控制台布局
│       ├── api/             Axios 封装与接口定义
│       ├── stores/          Pinia 状态
│       └── router/          路由与权限守卫
├── sql/schema.sql           建库建表 + 演示数据
├── docs/                    实验报告素材、接口清单、演示脚本
└── package.ps1              一键打包提交（仅源码，< 50MB）
```

## 三、环境要求

| 软件 | 版本 |
|---|---|
| JDK | 21（推荐 Temurin 21） |
| Maven | 3.9+（IDEA 自带即可） |
| MySQL | 8.0 |
| Node.js | 18+（推荐 20/22） |
| IDE | IntelliJ IDEA + VS Code（可选） |

## 四、启动步骤

### 1. 初始化数据库

确保 MySQL 服务已启动，执行：

```bash
mysql -uroot -p123456 < sql/schema.sql
```

脚本会自动创建数据库 `2024012265`（课程要求：使用学号命名）、16 张表和演示数据。

> 如果你的 MySQL 密码不是 `123456`，修改 `backend/src/main/resources/application.yml` 中的 `spring.datasource.password`。

### 2. 启动后端

用 IDEA 打开 `backend` 目录，等待 Maven 依赖下载完成，运行 `SecondhandApplication`。
或命令行：

```bash
cd backend
mvn spring-boot:run
```

后端地址：<http://localhost:8080/api>

首次启动会在 `D:/campus-secondhand/uploads/demo` 自动生成演示图片（源码包中不含任何图片文件）。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问：<http://localhost:5173>

### 4. 演示账号

| 角色 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | admin | 123456 | 审核、充值、等级、黑名单 |
| 普通用户 | buyer1 | 123456 | 有余额、积分、历史订单 |
| 普通用户 | buyer2 | 123456 | 被平台拉黑（用于演示黑名单） |
| 商家 | merchant1 | 123456 | 数码小铺，Lv.2 |
| 商家 | merchant2 | 123456 | 旧书斋，Lv.1 |
| 商家 | merchant3 | 123456 | 活力运动仓，Lv.3 |
| 待审核用户 | newuser | 123456 | 用于演示管理员审核 |
| 待审核商家 | newshop | 123456 | 用于演示商家入驻审核 |

## 五、提交打包

课程要求：**只提交源代码，不含依赖库、编译产物、图片，zip 不超过 50MB**。

在项目根目录执行：

```powershell
powershell -ExecutionPolicy Bypass -File .\package.ps1
```

生成 `campus-secondhand-submit.zip`，只包含 `backend/src`、`pom.xml`、`frontend/src`、`package.json`、`sql`、`docs`、`README.md`。预计 1~2 MB。

## 六、常见问题

1. **端口被占用**：后端改 `application.yml` 的 `server.port`，前端改 `vite.config.js` 的 `server.port` 和代理地址。
2. **图片不显示**：确认后端已启动，且 `application.yml` 的 `app.upload-dir` 目录可写；首次启动会自动生成演示图。
3. **JDK 版本报错**：请使用 JDK 21，不要用 JDK 25（Lombok / MyBatis-Plus 兼容性问题）。
4. **跨域**：开发环境由 Vite 代理 `/api` 到 8080，后端也配置了 CORS；生产部署需自行配置 Nginx。
