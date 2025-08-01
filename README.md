# 認證服務（Jwt Auth Service）
使用 **Spring Boot 3.2.5**、**Spring Cloud 2023.0.2** 以及 **Spring Security + OAuth 2 + JWT** 構建。

---

## ✨ 簡化流程圖
```
請求 -> CsrfFilter -> LogoutFilter -> UsernamePasswordAuthenticationFilter (嘗試認證)
    |                                    |
    |                                    V
    |                          AuthenticationManager
    |                                    |
    |                                    V
    |                          DaoAuthenticationProvider (執行 UserDetailsService & PasswordEncoder)
    |                                    |
    |                                    V
    |                                 [認證成功] -> SecurityContextHolder (儲存認證資訊) -> AuthenticationSuccessHandler (重定向)
    |                                    |
    |                                    V
    |                                 [認證失敗] -> AuthenticationFailureHandler (重定向/錯誤頁面)
    |                                    |
    V                                    V
SecurityContextHolderFilter (確保 SecurityContext 可用) -> AuthorizationFilter (授權檢查)
    |                                    |
    |                                    V
    |                                 [授權成功] -> Controller / 業務邏輯
    |                                    |
    |                                    V
    |                                 [授權失敗] -> ExceptionTranslationFilter (處理 AccessDeniedException)
    |                                    |
    V                                    V
ExceptionTranslationFilter (處理 AuthenticationException/AccessDeniedException)
    |
    V
響應 (成功、重定向、錯誤頁面)
```

---

## 🛠 先決條件

| 工具 | 版本       |
|------|----------|
| **JDK** | 17 以上    |
| **Maven** | 3.6.3 以上 |
| **MySQL** | 8.0 以上   |

---
## 📑 初始 REST 端點

| 方法     | 路徑 | 描述              |
|--------|------|-----------------|
| `POST` | `/auth/token` | 取得jwt token     |
| `POST`  | `/test/testPreAuthorizeUser` | 測試ROLE_USER取得服務 |
| `POST`  | `/auth/logout` | 登出(注消jwt)       |
| `POST`  | `/auth/refresh` | refresh更換新token |
| `POST`  | `/auth/checkAccessToken` | 確認token狀態       |
| `POST`  | `/auth/testBlackUser` | 傳入uid設為黑名單      |
| `POST`  | `/auth/registerChatUser` | 使用者註冊           |

