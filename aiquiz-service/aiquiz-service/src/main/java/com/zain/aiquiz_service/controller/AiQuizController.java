package com.zain.aiquiz_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zain.aiquiz_service.model.AiQuestionWrapper;
import com.zain.aiquiz_service.model.AiResponse;
import com.zain.aiquiz_service.service.AiQuizService;

@RestController
@RequestMapping("ai")
public class AiQuizController {
	
	@Autowired
	AiQuizService aiQuizService;
	
	@PostMapping("generate")
	public ResponseEntity<List<AiQuestionWrapper>> takeAiQuizQuestions(@RequestParam String topic, @RequestParam Integer numOfQuestions, @RequestParam String difficulty){
		return aiQuizService.takeAiQuizQuestions(topic, numOfQuestions, difficulty);
	}
	
	@PostMapping("submit")
	public ResponseEntity<Integer> submitAiQuiz(@RequestBody List<AiResponse> response){
		return aiQuizService.calculateResult(response);
	}
}
