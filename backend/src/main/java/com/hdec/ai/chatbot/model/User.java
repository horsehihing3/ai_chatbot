package com.hdec.ai.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String userId;
    private String password;
    private String name;
    private String email;
    private String roleCode;
    private Long complexId;
    private LocalDateTime createdAt;

    // 관리자 권한 확인
    public boolean isAdmin() {
        return "SUPER_ADMIN".equals(roleCode) || "SITE_ADMIN".equals(roleCode);
    }

    // 슈퍼관리자 확인
    public boolean isSuperAdmin() {
        return "SUPER_ADMIN".equals(roleCode);
    }
}
