package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.QuestionTemplate;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface QuestionTemplateMapper {

    @Select("SELECT * FROM question_template WHERE is_active = TRUE ORDER BY sort_order")
    List<QuestionTemplate> findAllActive();

    @Select("SELECT * FROM question_template WHERE category = #{category} AND is_active = TRUE ORDER BY sort_order")
    List<QuestionTemplate> findByCategory(@Param("category") String category);
}
