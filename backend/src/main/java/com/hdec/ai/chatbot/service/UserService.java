package com.hdec.ai.chatbot.service;

import com.hdec.ai.chatbot.mapper.UserMapper;
import com.hdec.ai.chatbot.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final EmailService emailService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    /**
     * 회원가입
     */
    public User register(String userId, String password, String name, String email) {
        // 중복 확인
        if (userMapper.countByUserId(userId) > 0) {
            throw new RuntimeException("이미 사용 중인 아이디입니다.");
        }

        // admin 아이디 사용 불가
        if ("admin".equalsIgnoreCase(userId)) {
            throw new RuntimeException("사용할 수 없는 아이디입니다.");
        }

        User user = User.builder()
                .userId(userId)
                .password(passwordEncoder.encode(password)) // 비밀번호 암호화
                .name(name)
                .email(email)
                .roleCode("USER") // 기본 권한은 일반회원(USER)
                .complexId(null)
                .build();

        userMapper.insert(user);
        return user;
    }

    /**
     * 로그인
     */
    public User login(String userId, String password) {
        User user = userMapper.findByUserId(userId);

        if (user == null) {
            throw new RuntimeException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        // 비밀번호 검증 (BCrypt or Plain Text Migration)
        boolean isMatch = false;
        boolean isMigrationNeeded = false;

        if (user.getPassword().startsWith("$2a$")) {
            // 암호화된 비밀번호
            if (passwordEncoder.matches(password, user.getPassword())) {
                isMatch = true;
            }
        } else {
            // 평문 비밀번호 (기존 사용자 마이그레이션)
            if (user.getPassword().equals(password)) {
                isMatch = true;
                isMigrationNeeded = true;
            }
        }

        if (!isMatch) {
            throw new RuntimeException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        // 마이그레이션이 필요한 경우 (평문 -> 해시)
        if (isMigrationNeeded) {
            user.setPassword(passwordEncoder.encode(password));
            userMapper.updatePassword(user);
        }

        return user;
    }

    /**
     * 모든 회원 조회 (관리자용)
     */
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }

    /**
     * 아이디 중복 확인
     */
    public boolean isUserIdAvailable(String userId) {
        return userMapper.countByUserId(userId) == 0;
    }

    /**
     * 회원 권한 변경 (슈퍼관리자 전용)
     */
    public User updateUserRole(String userId, String roleCode, Long complexId) {
        User user = userMapper.findByUserId(userId);
        if (user == null) {
            throw new RuntimeException("존재하지 않는 회원입니다.");
        }

        // admin 계정의 권한은 변경 불가
        if ("admin".equals(userId)) {
            throw new RuntimeException("관리자 계정의 권한은 변경할 수 없습니다.");
        }

        user.setRoleCode(roleCode);
        user.setComplexId(complexId);
        userMapper.updateRole(user);

        return user;
    }

    /**
     * 회원 정보 수정 (이메일 등)
     */
    public User updateUserInfo(String userId, String name, String email) {
        User user = userMapper.findByUserId(userId);
        if (user == null) {
            throw new RuntimeException("존재하지 않는 회원입니다.");
        }

        user.setName(name);
        user.setEmail(email);
        userMapper.updateUserInfo(user);

        return user;
    }

    /**
     * 회원 조회
     */
    public User getUserByUserId(String userId) {
        return userMapper.findByUserId(userId);
    }

    /**
     * 비밀번호 초기화
     */
    public void resetPassword(String userId, String email) {
        User user = userMapper.findByUserId(userId);
        if (user == null) {
            throw new RuntimeException("존재하지 않는 회원입니다.");
        }

        if (user.getEmail() == null || !user.getEmail().equals(email)) {
            throw new RuntimeException("등록된 이메일 정보와 일치하지 않습니다.");
        }

        // 임시 비밀번호 생성 (8자리 랜덤 문자열)
        String tempPassword = generateTempPassword();
        user.setPassword(tempPassword); // 실제로는 암호화해야 함
        
        // 비밀번호 업데이트
        userMapper.updatePassword(user);
        
        // 이메일 발송
        emailService.sendPasswordResetEmail(email, tempPassword);
    }

    /**
     * 비밀번호 변경
     */
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userMapper.findByUserId(userId);
        if (user == null) {
            throw new RuntimeException("존재하지 않는 회원입니다.");
        }

        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("현재 비밀번호가 일치하지 않습니다.");
        }

        user.setPassword(newPassword); // 실제로는 암호화해야 함
        userMapper.updatePassword(user);
    }

    private String generateTempPassword() {
        // 간단한 랜덤 문자열 생성
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }
}
