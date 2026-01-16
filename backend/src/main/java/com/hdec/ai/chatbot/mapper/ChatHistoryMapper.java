package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.ChatMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChatHistoryMapper {

    @Select("SELECT * FROM chat_history WHERE session_id = #{sessionId} ORDER BY created_at")
    List<ChatMessage> findBySessionId(@Param("sessionId") String sessionId);

    @Insert("INSERT INTO chat_history (session_id, complex_id, user_message, ai_response) " +
            "VALUES (#{sessionId}, #{complexId}, #{userMessage}, #{aiResponse})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ChatMessage chatMessage);
}
