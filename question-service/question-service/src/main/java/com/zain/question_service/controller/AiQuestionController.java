package com.zain.question_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zain.question_service.model.AiQuestionWrapper;
import com.zain.question_service.model.AiResponse;
import com.zain.question_service.service.AiQuestionService;

@RestController
@RequestMapping("aiQuestion")
public class AiQuestionController {
	
	@Autowired
	AiQuestionService aiQuestionService;
	
	@PostMapping("generate")
	public ResponseEntity<List<AiQuestionWrapper>> getAiQuestion(@RequestParam String topic, @RequestParam Integer numOfQuestions, @RequestParam String difficulty){
		return aiQuestionService.getAiQuestionforQuiz(topic,numOfQuestions,difficulty);
	}
	
	@PostMapping("getScore")
	public ResponseEntity<Integer> getScore(@RequestBody List<AiResponse> responses){
		return aiQuestionService.getScore(responses);
	}
}
