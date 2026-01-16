package com.hdec.ai.chatbot.controller;

import com.hdec.ai.chatbot.model.Role;
import com.hdec.ai.chatbot.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoleController {

    private final RoleService roleService;

    /**
     * 모든 권한 조회
     */
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    /**
     * 권한 상세 조회
     */
    @GetMapping("/{roleCode}")
    public ResponseEntity<?> getRole(@PathVariable String roleCode) {
        Role role = roleService.getRoleByCode(roleCode);
        if (role == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "존재하지 않는 권한입니다.");
            return ResponseEntity.badRequest().body(error);
        }
        return ResponseEntity.ok(role);
    }

    /**
     * 권한 생성
     */
    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Map<String, String> request) {
        try {
            String roleCode = request.get("roleCode");
            String roleName = request.get("roleName");
            String description = request.get("description");

            Role role = roleService.createRole(roleCode, roleName, description);
            return ResponseEntity.ok(role);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 권한 수정
     */
    @PutMapping("/{roleCode}")
    public ResponseEntity<?> updateRole(@PathVariable String roleCode, @RequestBody Map<String, String> request) {
        try {
            String roleName = request.get("roleName");
            String description = request.get("description");

            Role role = roleService.updateRole(roleCode, roleName, description);
            return ResponseEntity.ok(role);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 권한 삭제
     */
    @DeleteMapping("/{roleCode}")
    public ResponseEntity<?> deleteRole(@PathVariable String roleCode) {
        try {
            roleService.deleteRole(roleCode);
            Map<String, String> response = new HashMap<>();
            response.put("message", "권한이 삭제되었습니다.");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
