# 用户认证设计文档

> 状态：Phase 4 已实现（Spring Security + JWT + BCrypt）

---

## 1. 为什么选择 JWT

- **无状态**：服务端不保存会话，天然适合前后端分离 + 后续多实例水平扩展（不需要共享 Session）。
- **自包含**：Token 内携带 `userId`、`username`、签发时间、过期时间，鉴权无需每次查库。
- **与项目定位匹配**：本项目是前后端分离的 REST API，客户端（浏览器 localStorage）持有 Token 即可。

> 代价：JWT 一旦签发，无法主动「踢下线」（除非引入黑名单/短过期时间），这是它的固有取舍，见第 6 节。

## 2. JWT 请求流程

```
登录：POST /api/auth/login  → 校验用户名/密码 → 返回 JWT
后续请求：前端 Axios 拦截器附加 Authorization: Bearer <token>
后端：JwtAuthenticationFilter 解析 token → 写入 SecurityContext
业务：SecurityUtils.getCurrentUserId() 读取当前用户
401：token 缺失/非法/过期 → 统一返回 JSON（而非 HTML）
```

## 3. Spring Security 认证流程

- `SecurityConfig` 关闭 CSRF、开启无状态（`STATELESS`）、配置 `authorizeHttpRequests`：
  - 放行：`/api/auth/register`、`/api/auth/login`、院校/专业/推荐、接口文档。
  - 其余（收藏、志愿方案、`/api/auth/me`）需要认证。
- `JwtAuthenticationFilter`（`OncePerRequestFilter`）在 `UsernamePasswordAuthenticationFilter` 之前执行：
  解析 `Authorization: Bearer <token>` → 合法则把 `LoginUser(userId, username)` 作为 principal 写入 `SecurityContext`。
- 未认证访问受保护接口 → 自定义 `RestAuthenticationEntryPoint` 返回 `{code:401}` 的 JSON。

## 4. BCrypt 原理与为什么不能明文

- **明文密码的风险**：数据库一旦泄露，所有用户密码直接暴露；且用户常在不同站复用密码，会引发撞库。
- **BCrypt**：基于 Blowfish 的**加盐哈希**，每次加密随机生成 salt，且支持 cost（计算强度）参数。同一密码每次 hash 结果不同，但通过 `matches` 校验时能比对成功。
- 因此数据库只存哈希，任何接口、日志都不返回 `password` 字段。

## 5. 为什么后端从 SecurityContext 获取 userId

- **越权防护的根本**：当前用户身份只能来自「服务端已校验的 JWT」，不能信任前端传来的 `userId` 参数。
- 前端如果传 `userId=1` 去操作 `userId=2` 的数据，就是**水平越权**；从 `SecurityContext` 取当前用户，从根源上杜绝了这种攻击面。
- 封装 `SecurityUtils.getCurrentUserId()` 让业务代码统一、简洁地拿到当前用户。

## 6. JWT localStorage 的安全局限

- localStorage 里的 token 可被**同源 JavaScript 读取**，若存在 XSS 漏洞，token 会被窃取。
- 更安全的方案是 **HttpOnly Cookie**（JS 无法读取，浏览器自动携带，配合 CSRF 防护）。
- 本项目是 Demo，为简单起见使用 localStorage；**生产环境建议 HttpOnly Cookie**。该局限已在代码注释与文档中说明。

## 7. refresh token 为什么暂时没做

- refresh token 用于「短期 access token + 长期 refresh token」的续期，降低 token 泄露影响，但引入额外的刷新接口、存储与失效管理复杂度。
- 当前 Demo 阶段 JWT 有效期设为 24 小时，足够演示，refresh token 留作后续优化。
