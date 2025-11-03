package com.zain.aiquiz_service.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.zain.aiquiz_service.model.AiQuestionWrapper;
import com.zain.aiquiz_service.model.AiResponse;


@FeignClient("QUESTION-SERVICE")
public interface AiQuizInterface {
	
	@PostMapping("question/getAiQuizScore")
	public ResponseEntity<Integer> getScore(@RequestBody List<AiResponse> responses);
	
	@PostMapping("question/getAiQuestions")
	public ResponseEntity<List<AiQuestionWrapper>> getAiQuestions(List<AiQuestionWrapper> questionsWithoutAnswer);
	
}
