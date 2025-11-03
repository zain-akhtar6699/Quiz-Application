package com.zain.aiquiz_service.model;

import lombok.Data;

@Data
public class AiQuizDto {
	
	String topic;
	Integer numOfQuestions;
	String difficulty;
}
