package com.hdec.ai.chatbot.controller;

import com.hdec.ai.chatbot.dto.LoginRequest;
import com.hdec.ai.chatbot.dto.SignupRequest;
import com.hdec.ai.chatbot.dto.UserResponse;
import com.hdec.ai.chatbot.model.User;
import com.hdec.ai.chatbot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;
    private final com.hdec.ai.chatbot.security.JwtUtil jwtUtil;

    /**
     * 로그인
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.login(request.getUserId(), request.getPassword());
            String token = jwtUtil.generateToken(user.getUserId(), user.getRoleCode());

            UserResponse response = UserResponse.builder()
                    .id(user.getId())
                    .userId(user.getUserId())
                    .name(user.getName())
                    .roleCode(user.getRoleCode())
                    .complexId(user.getComplexId())
                    .token(token)
                    .build();

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 회원가입
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            User user = userService.register(
                    request.getUserId(),
                    request.getPassword(),
                    request.getName(),
                    request.getEmail());

            UserResponse response = UserResponse.builder()
                    .id(user.getId())
                    .userId(user.getUserId())
                    .name(user.getName())
                    .roleCode(user.getRoleCode())
                    .complexId(user.getComplexId())
                    .build();

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 아이디 중복 확인
     */
    @GetMapping("/check/{userId}")
    public ResponseEntity<Map<String, Boolean>> checkUserId(@PathVariable String userId) {
        boolean available = userService.isUserIdAvailable(userId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", available);
        return ResponseEntity.ok(response);
    }

    /**
     * 모든 회원 조회 (관리자용)
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<User> users = userService.getAllUsers();

        List<UserResponse> responses = users.stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .userId(u.getUserId())
                        .name(u.getName())
                        .roleCode(u.getRoleCode())
                        .complexId(u.getComplexId())
                        .createdAt(u.getCreatedAt() != null ? u.getCreatedAt().toString() : null)
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * 회원 권한 변경 (슈퍼관리자 전용)
     */
    @PutMapping("/users/{userId}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable String userId,
            @RequestBody Map<String, Object> request) {
        try {
            String roleCode = (String) request.get("roleCode");
            Long complexId = request.get("complexId") != null
                    ? Long.valueOf(request.get("complexId").toString())
                    : null;

            User user = userService.updateUserRole(userId, roleCode, complexId);

            UserResponse response = UserResponse.builder()
                    .id(user.getId())
                    .userId(user.getUserId())
                    .name(user.getName())
                    .roleCode(user.getRoleCode())
                    .complexId(user.getComplexId())
                    .build();

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 회원 상세 조회
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String userId) {
        User user = userService.getUserByUserId(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .roleCode(user.getRoleCode())
                .complexId(user.getComplexId())
                .createdAt(user.getCreatedAt().toString())
                .build();
        
        return ResponseEntity.ok(response);
    }

    /**
     * 회원 정보 수정
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(
            @PathVariable String userId,
            @RequestBody Map<String, String> request) {
        try {
            User user = userService.updateUserInfo(
                    userId,
                    request.get("name"),
                    request.get("email"));

            return ResponseEntity.ok(Map.of("message", "회원 정보가 수정되었습니다."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * 비밀번호 초기화
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        try {
            userService.resetPassword(request.get("userId"), request.get("email"));
            return ResponseEntity.ok(Map.of("message", "임시 비밀번호가 이메일로 발송되었습니다."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * 비밀번호 변경
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request) {
        try {
            userService.changePassword(
                    request.get("userId"),
                    request.get("oldPassword"),
                    request.get("newPassword"));
            return ResponseEntity.ok(Map.of("message", "비밀번호가 변경되었습니다."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
