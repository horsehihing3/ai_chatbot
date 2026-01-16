package com.hdec.ai.chatbot.mapper;

import com.hdec.ai.chatbot.model.Complex;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ComplexMapper {

    @Select("SELECT * FROM complex WHERE status = 'ACTIVE' ORDER BY id")
    List<Complex> findAllActive();

    @Select("SELECT * FROM complex WHERE id = #{id}")
    Complex findById(@Param("id") Long id);
}
