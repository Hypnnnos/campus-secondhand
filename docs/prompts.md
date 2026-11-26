# AI 辅助编程提示词记录

> 课程要求：可以 Vibe Coding，但要保存主要提示词，并能理解和分析代码，严禁“一问三不知”。
> 建议每条记录都写清楚：**我让 AI 做什么 → AI 给了什么 → 我改了哪里 / 我理解了什么**。

## 记录模板

| 序号 | 阶段 | 提示词（摘要） | AI 输出 | 我的修改与理解 |
|---|---|---|---|---|
| 1 | 需求分析 | 阅读课程 PPT 与实验报告模板，梳理技术栈、必做功能、加分项、报告章节 | 功能清单、报告结构、技术解释 | 按 1 人 + AI 的规模调整功能顺序 |
| 2 | 数据库 | 设计校园二手平台数据库，包含用户/商品/订单/钱包/托管/评价/等级/黑名单，数据库名用学号 | 16 张表与字段 | 补充 `auto_confirm_time`、`return_deadline`、`fee_rate` 等交易字段 |
| 3 | 后端骨架 | 生成 Spring Boot 3.5 + MyBatis-Plus 项目骨架，包含统一返回、全局异常、JWT、拦截器、AOP 日志 | pom、配置、公共类 | 把 JDK 从 25 换成 21，解决 Lombok 兼容 |
| 4 | 认证 | 实现图片验证码、普通用户/商家注册、管理员审核、BCrypt 密码、JWT 登录 | AuthService/Controller | 验证码改为服务端 Map + key，适配前后端分离 |
| 5 | 商品 | 实现商品发布/编辑/下架、多图、管理员审核、关键词+分类+价格+四种排序 | ProductService/XML | 用 `<choose>` 写排序，避免 `${}` 拼接 SQL |
| 6 | 交易核心 | 实现购物车多商家拆单、积分抵扣分摊、钱包扣款、资金托管、7 天自动确认、24 小时退货 | OrderService | 重点审查事务边界与库存条件更新 |
| 7 | 前端 | 用 Vue3 + Element Plus 做用户端/商家端/管理端三套页面，接 Axios | 22 个页面 | 调整配色与布局，避免和同学界面雷同 |
| 8 | 调试 | 注册时银行账号留空报“必须为16位数字”，怎么修 | 定位 `@Pattern` 对空串不通过 | 改为 `^$|^\d{16}$`，并回归测试 |
| 9 | 打包 | 课程要求 zip 只含源码、不含依赖和图片、小于 50MB | PowerShell 打包脚本 | 用 staging 目录只复制 src，排除 node_modules/target/uploads |

## 答辩时如何证明“我理解代码”

1. 打开 `OrderService.create`，能指出：校验 → 分组 → 积分分摊 → 扣库存 → 扣款 → 清购物车，并说明 `@Transactional` 的作用。
2. 打开 `ProductMapper.deductStock`，能解释为什么要 `WHERE stock >= #{qty}`。
3. 打开 `AuthInterceptor`，能解释 JWT 解析、ThreadLocal、`@RequireRole` 的执行顺序。
4. 打开 `OpLogAspect`，能解释 `@Around`、`ProceedingJoinPoint`、为什么日志失败不影响主流程。
5. 打开 `OrderTask`，能解释 `@Scheduled(fixedDelay)` 与“7 天自动确认”的对应关系。
6. 打开 `ProductMapper.xml`，能解释 `<where>/<if>/<choose>` 如何拼出搜索与排序。

## 注意

- 不要把 AI 生成的整段代码直接说成自己写的；诚实说明“AI 辅助 + 自己审查修改”更符合课程要求。
- 报告正文按模板要求自己组织语言，本文档只作为提示词留痕。
