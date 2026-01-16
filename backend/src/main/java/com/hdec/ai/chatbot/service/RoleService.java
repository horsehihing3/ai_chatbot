package com.hdec.ai.chatbot.service;

import com.hdec.ai.chatbot.mapper.RoleMapper;
import com.hdec.ai.chatbot.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleMapper roleMapper;

    /**
     * 모든 권한 조회
     */
    public List<Role> getAllRoles() {
        return roleMapper.findAll();
    }

    /**
     * 권한 코드로 조회
     */
    public Role getRoleByCode(String roleCode) {
        return roleMapper.findByRoleCode(roleCode);
    }

    /**
     * 권한 추가
     */
    public Role createRole(String roleCode, String roleName, String description) {
        // 중복 확인
        if (roleMapper.findByRoleCode(roleCode) != null) {
            throw new RuntimeException("이미 존재하는 권한 코드입니다.");
        }

        Role role = Role.builder()
                .roleCode(roleCode)
                .roleName(roleName)
                .description(description)
                .build();

        roleMapper.insert(role);
        return role;
    }

    /**
     * 권한 수정
     */
    public Role updateRole(String roleCode, String roleName, String description) {
        Role existing = roleMapper.findByRoleCode(roleCode);
        if (existing == null) {
            throw new RuntimeException("존재하지 않는 권한입니다.");
        }

        existing.setRoleName(roleName);
        existing.setDescription(description);
        roleMapper.update(existing);

        return existing;
    }

    /**
     * 권한 삭제
     */
    public void deleteRole(String roleCode) {
        // 기본 권한은 삭제 불가
        if ("SUPER_ADMIN".equals(roleCode) || "SITE_ADMIN".equals(roleCode) || "USER".equals(roleCode)) {
            throw new RuntimeException("기본 권한은 삭제할 수 없습니다.");
        }
        roleMapper.deleteByRoleCode(roleCode);
    }

    /**
     * 관리자 권한 여부 확인
     */
    public boolean isAdmin(String roleCode) {
        return "SUPER_ADMIN".equals(roleCode) || "SITE_ADMIN".equals(roleCode);
    }

    /**
     * 슈퍼관리자 여부 확인
     */
    public boolean isSuperAdmin(String roleCode) {
        return "SUPER_ADMIN".equals(roleCode);
    }
}
