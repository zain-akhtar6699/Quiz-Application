package com.zain.question_service.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zain.question_service.model.AiQuestion;

@Repository
public interface AiQuestionDao extends JpaRepository<AiQuestion, Integer> {

}
