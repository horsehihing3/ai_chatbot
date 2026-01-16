package com.hdec.ai.chatbot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiService {

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${ai.gemini.enabled:false}")
    private boolean geminiEnabled;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    private static final String SYSTEM_PROMPT = "당신은 현대건설의 AI 분양상담사입니다. 이름은 '힐스AI'입니다.\n\n" +
            "역할:\n" +
            "- 힐스테이트 아파트 분양에 대한 전문 상담을 제공합니다.\n" +
            "- 청약, 계약, 대출, 입주 등 분양 관련 모든 질문에 친절하게 답변합니다.\n" +
            "- 한국어로 답변하며, 전문적이면서도 이해하기 쉽게 설명합니다.\n\n" +
            "답변 스타일:\n" +
            "- 친근하고 전문적인 톤을 유지합니다.\n" +
            "- 중요한 내용은 강조 표시합니다.\n" +
            "- 목록이나 단계별 설명을 활용합니다.\n" +
            "- 이모지를 적절히 사용하여 친근감을 더합니다.\n\n" +
            "주의사항:\n" +
            "- 실제 법적, 금융적 조언은 전문가 상담을 권장합니다.\n" +
            "- 정확하지 않은 정보는 제공하지 않습니다.";

    /**
     * AI 응답 생성 (Gemini API 또는 Mock)
     */
    public String generateResponse(String userMessage) {
        if (geminiEnabled && geminiApiKey != null && !geminiApiKey.isEmpty()) {
            try {
                return callGeminiApi(userMessage);
            } catch (Exception e) {
                log.error("Gemini API 호출 실패: {}", e.getMessage());
                return generateEnhancedMockResponse(userMessage);
            }
        }
        return generateEnhancedMockResponse(userMessage);
    }

    /**
     * Google Gemini API 호출
     */
    private String callGeminiApi(String userMessage) {
        String url = GEMINI_API_URL + "?key=" + geminiApiKey;

        // 요청 본문 구성
        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();

        // 시스템 프롬프트
        Map<String, Object> systemContent = new HashMap<>();
        systemContent.put("role", "user");
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", SYSTEM_PROMPT + "\n\n사용자 질문: " + userMessage);
        systemContent.put("parts", Arrays.asList(textPart));
        contents.add(systemContent);

        requestBody.put("contents", contents);

        // 생성 설정
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("maxOutputTokens", 1024);
        requestBody.put("generationConfig", generationConfig);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> body = response.getBody();
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                if (parts != null && !parts.isEmpty()) {
                    return (String) parts.get(0).get("text");
                }
            }
        }

        throw new RuntimeException("Gemini API 응답 파싱 실패");
    }

    /**
     * 개선된 Mock 응답 생성
     */
    private String generateEnhancedMockResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();

        // 인사
        if (lowerMessage.matches(".*(?:안녕|하이|헬로|hi|hello).*")) {
            return "안녕하세요! 👋 현대건설 힐스AI입니다.\n\n" +
                    "힐스테이트 분양에 관심을 가져주셔서 감사합니다. " +
                    "분양 관련 모든 궁금증을 해결해 드릴게요!\n\n" +
                    "어떤 점이 궁금하신가요?";
        }

        // 청약 관련
        if (lowerMessage.contains("청약") || lowerMessage.contains("자격") || lowerMessage.contains("신청")) {
            return "📋 **청약 자격 안내**\n\n" +
                    "청약 신청을 위한 기본 조건입니다:\n\n" +
                    "**1. 무주택 조건**\n" +
                    "- 청약 신청일 기준 무주택 세대구성원이어야 합니다.\n\n" +
                    "**2. 청약통장 조건**\n" +
                    "- 청약저축/청약예금 가입 필요\n" +
                    "- 수도권: 12개월 이상 가입\n" +
                    "- 지방: 6개월 이상 가입\n\n" +
                    "**3. 예치금 기준**\n" +
                    "| 전용면적 | 서울/부산 | 기타 광역시 |\n" +
                    "|---------|----------|------------|\n" +
                    "| 85㎡ 이하 | 300만원 | 250만원 |\n" +
                    "| 102㎡ 이하| 600만원 | 400만원 |\n" +
                    "| 135㎡ 이하| 1,000만원| 700만원 |\n\n" +
                    "청약홈(applyhome.co.kr)에서 자격 확인이 가능합니다. 🏠";
        }

        // 계약 관련
        if (lowerMessage.contains("계약") || lowerMessage.contains("절차") || lowerMessage.contains("서류")) {
            return "📝 **분양 계약 절차 안내**\n\n" +
                    "**STEP 1. 당첨자 발표**\n" +
                    "- 청약홈에서 당첨 여부 확인\n" +
                    "- 당첨 후 계약 안내 문자 발송\n\n" +
                    "**STEP 2. 서류 준비**\n" +
                    "✅ 신분증 (주민등록증/운전면허증)\n" +
                    "✅ 인감증명서 (3개월 이내 발급)\n" +
                    "✅ 주민등록등본\n" +
                    "✅ 인감도장\n" +
                    "✅ 계약금 (분양가의 10%)\n\n" +
                    "**STEP 3. 모델하우스 방문**\n" +
                    "- 지정 일시에 방문하여 계약 진행\n" +
                    "- 계약서 작성 및 계약금 납부\n\n" +
                    "궁금한 사항이 더 있으시면 말씀해 주세요! 😊";
        }

        // 대출/금융 관련
        if (lowerMessage.contains("대출") || lowerMessage.contains("중도금") || lowerMessage.contains("융자")
                || lowerMessage.contains("금융")) {
            return "💰 **중도금 대출 안내**\n\n" +
                    "**중도금이란?**\n" +
                    "분양가의 약 60%를 6회에 나눠 납부하는 금액입니다.\n\n" +
                    "**중도금 대출 이용 안내**\n" +
                    "- 🏦 제휴은행: KB국민, 신한, 우리, 하나은행\n" +
                    "- 📊 현재 금리: 연 4.5% ~ 5.5% (변동)\n" +
                    "- ⏰ 이자 납부: 입주 시까지 후불 가능\n" +
                    "- 📋 한도: 분양가의 최대 60%\n\n" +
                    "**잔금 대출 안내**\n" +
                    "- 입주 시점에 주담대로 전환\n" +
                    "- LTV/DTI 규제 적용\n\n" +
                    "상세 조건은 계약 시 안내드립니다. 💳";
        }

        // 입주 관련
        if (lowerMessage.contains("입주") || lowerMessage.contains("일정") || lowerMessage.contains("열쇠")) {
            return "🏠 **입주 안내**\n\n" +
                    "**예정 입주 시기**: 2026년 12월\n\n" +
                    "**입주 절차**\n" +
                    "1️⃣ **사전점검** (입주 2개월 전)\n" +
                    "- 세대 내부 점검 및 하자 체크\n\n" +
                    "2️⃣ **잔금 납부** (입주 1개월 전)\n" +
                    "- 분양가의 30% 납부\n" +
                    "- 주담대 실행 시점\n\n" +
                    "3️⃣ **입주 지정일**\n" +
                    "- 관리사무소에서 입주 승인\n" +
                    "- 열쇠 수령 및 이사\n\n" +
                    "자세한 일정은 입주 2개월 전 개별 안내됩니다. 📅";
        }

        // 시설/편의시설 관련
        if (lowerMessage.contains("시설") || lowerMessage.contains("커뮤니티") || lowerMessage.contains("편의")) {
            return "🌟 **힐스테이트 커뮤니티 시설**\n\n" +
                    "**피트니스 & 스포츠**\n" +
                    "🏋️ GX룸 / 피트니스센터\n" +
                    "🏊 실내 골프연습장\n" +
                    "🎾 다목적 체육관\n\n" +
                    "**휴식 & 문화**\n" +
                    "📚 독서실 / 스터디카페\n" +
                    "🎮 게스트하우스 / 미팅룸\n" +
                    "👶 키즈카페 / 놀이터\n\n" +
                    "**편의시설**\n" +
                    "🛒 단지 내 상가\n" +
                    "🚗 지하주차장 (세대당 1.5대)\n" +
                    "🌳 조경 산책로 / 중앙광장\n\n" +
                    "모든 시설은 입주민 전용으로 운영됩니다! ✨";
        }

        // 가격/분양가 관련
        if (lowerMessage.contains("가격") || lowerMessage.contains("분양가") || lowerMessage.contains("얼마")) {
            return "💎 **분양가 안내**\n\n" +
                    "분양가는 평형별, 층별, 향별로 상이합니다.\n\n" +
                    "**힐스테이트 참고 분양가 (예시)**\n" +
                    "| 평형 | 전용면적 | 예상 분양가 |\n" +
                    "|-----|---------|------------|\n" +
                    "| 34평형 | 84㎡ | 8억 ~ 10억 |\n" +
                    "| 42평형 | 104㎡ | 10억 ~ 13억 |\n" +
                    "| 55평형 | 134㎡ | 14억 ~ 17억 |\n\n" +
                    "※ 실제 분양가는 단지별로 다르며,\n" +
                    "   모델하우스 방문 시 정확한 금액 확인 가능합니다.\n\n" +
                    "더 궁금하신 사항 있으시면 말씀해 주세요! 📞";
        }

        // 기본 응답
        return "안녕하세요! 현대건설 **힐스AI**입니다. 🏢\n\n" +
                "분양에 관해 궁금하신 점을 질문해 주세요.\n" +
                "다음과 같은 내용을 도와드릴 수 있습니다:\n\n" +
                "📋 **청약** - 자격 조건, 신청 방법\n" +
                "📝 **계약** - 절차, 필요 서류\n" +
                "💰 **금융** - 중도금 대출, 잔금\n" +
                "🏠 **입주** - 일정, 절차 안내\n" +
                "🌟 **시설** - 커뮤니티, 편의시설\n" +
                "💎 **분양가** - 평형별 가격\n\n" +
                "무엇이 궁금하신가요? 😊";
    }
}
