# Phân tích lỗ hổng phân quyền - SmartRetail Hub

## Vấn đề: Tại sao tài khoản 'user' (không phải ADMIN) vẫn truy cập được `/admin/orders`?

### Cấu hình lỗi ban đầu

```java
.authorizeHttpRequests(authorize -> authorize
    .requestMatchers("/").permitAll()
    .anyRequest().authenticated()
)
```

### Nguyên nhân gốc rễ

1. **Thiếu quy tắc phân quyền cho `/admin/\\*\\*`:**  
   Cấu hình chỉ có 2 quy tắc:
   - `/` → cho phép tất cả (permitAll)
   - Mọi request còn lại → chỉ yêu cầu xác thực (authenticated)

   Không có quy tắc nào kiểm tra **vai trò** (role) của người dùng đối với đường dẫn `/admin/**`.

2. **`anyRequest().authenticated()` ≠ `hasRole("ADMIN")`:**  
   - `authenticated()` chỉ kiểm tra **"người dùng đã đăng nhập chưa"**
   - `hasRole("ADMIN")` kiểm tra **"người dùng có vai trò ADMIN không"**
   - User thường (role USER) sau khi login vẫn thỏa mãn `authenticated()` nên được phép truy cập.

3. **Thứ tự quy tắc không giúp ích gì:**  
   Dù `anyRequest()` đứng sau, nó chỉ áp dụng `authenticated()` — không hề kiểm tra role, nên user thường vẫn lọt qua.

### Kết luận

Đây là lỗ hổng bảo mật nghiêm trọng: bất kỳ user nào đã đăng nhập (kể cả nhân viên kho) đều có thể truy cập trang quản trị đơn hàng. Cần bổ sung quy tắc:

```java
.requestMatchers("/admin/**").hasRole("ADMIN")
```

để chỉ người dùng có role ADMIN mới được truy cập.
