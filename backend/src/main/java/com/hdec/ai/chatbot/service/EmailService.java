package com.hdec.ai.chatbot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    /**
     * 이메일 발송
     */
    public void sendPasswordResetEmail(String to, String newPassword) {
        log.info("Sending password reset email to: {}", to);
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("[현대건설 AI 분양상담사] 비밀번호 초기화 안내"); // TODO: 제목 설정
            message.setText("고객님의 임시 비밀번호는 [" + newPassword + "] 입니다.\n\n" +
                    "로그인 후 비밀번호를 변경해주세요.");
            
            javaMailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
            // 실제 운영 시에는 예외를 던지거나 사용자에게 알림 필요
            throw new RuntimeException("이메일 발송에 실패했습니다: " + e.getMessage());
        }
    }
}
