package com.blog.xlog.context;

import lombok.Data;

@Data
public class UserContext {
    private Long userId;
    private String username;
    private Integer role;

    private static final ThreadLocal<UserContext> threadLocal = new ThreadLocal<>();

    public static void set(UserContext userContext) {
        threadLocal.set(userContext);
    }

    public static UserContext get() {
        return threadLocal.get();
    }

    public static void remove() {
        threadLocal.remove();
    }

    public static Long getCurrentUserId() {
        UserContext context = threadLocal.get();
        return context != null ? context.userId : null;
    }

    public static boolean isAdmin() {
        UserContext context = threadLocal.get();
        return context != null && context.role != null && context.role == 1;
    }
}
