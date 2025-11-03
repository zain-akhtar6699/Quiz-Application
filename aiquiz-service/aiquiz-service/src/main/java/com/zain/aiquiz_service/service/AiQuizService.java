package com.zain.aiquiz_service.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.mistralai.MistralAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zain.aiquiz_service.feign.AiQuizInterface;
import com.zain.aiquiz_service.model.AiQuestionList;
import com.zain.aiquiz_service.model.AiQuestionWrapper;
import com.zain.aiquiz_service.model.AiResponse;

@Service
public class AiQuizService {
	
	@Autowired
	AiQuizInterface aiQuiInterface;
	
	private ChatClient chatClient;
	
	public AiQuizService(MistralAiChatModel chatModel) {
	    this.chatClient = ChatClient.create(chatModel);
	}

	public String generateAiQuizQuestions(String topic, int numOfQuestions, String difficulty) {
		String tempt = """
				I want to create a quiz on {topic} with {numOfQuestions} questions and {difficulty} difficulty.

				Please provide the output strictly in JSON format only, no other characters.your output must start from [ and end with this ] only
				JSON keys will be question, option1, option2, option3, option4, rightAnswer
			""";
	
		PromptTemplate promptTemplate = new PromptTemplate(tempt);
		Prompt prompt = promptTemplate.create(Map.of("topic", topic, "numOfQuestions", numOfQuestions, "difficulty", difficulty));
		String response = chatClient.prompt(prompt).call().content();
		
		return response;
	}
	
	public ResponseEntity<List<AiQuestionWrapper>> takeAiQuizQuestions(String topic, int numOfQuestions, String difficulty) {
		String response = generateAiQuizQuestions(topic, numOfQuestions, difficulty);
		List<AiQuestionList> questions = null;
		System.out.println("Response="+response);
		ObjectMapper mapper = new ObjectMapper();
		try {
		    questions = mapper.readValue(response, new TypeReference<List<AiQuestionList>>() {});
		} catch (JsonMappingException e) {
		    e.printStackTrace();
		} catch (IOException e) {
		    e.printStackTrace();
		}
		
//		for(AiQuestionList question : questions) {
//			System.out.println(question);
//		}
		
		List<AiQuestionWrapper> questionsWithoutAnswer = questions.stream()
			    .map(q -> {
			        AiQuestionWrapper qNoAnswer = new AiQuestionWrapper();
			        qNoAnswer.setQuestion(q.getQuestion());
			        qNoAnswer.setOption1(q.getOption1());
			        qNoAnswer.setOption2(q.getOption2());
			        qNoAnswer.setOption3(q.getOption3());
			        qNoAnswer.setOption4(q.getOption4());
			        return qNoAnswer;
			    })
			    .collect(Collectors.toList());
		
		ResponseEntity<List<AiQuestionWrapper>> aiQuestions = aiQuiInterface.getAiQuestions(questionsWithoutAnswer);
		return aiQuestions;
	}

	public ResponseEntity<Integer> calculateResult(List<AiResponse> responses) {
		ResponseEntity<Integer> score = aiQuiInterface.getScore(responses);
		return score;
	}
	
	
}
