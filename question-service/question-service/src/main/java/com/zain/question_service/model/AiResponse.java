package com.zain.question_service.model;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class AiResponse {
	
	private int id;
	
	private String response;
}
