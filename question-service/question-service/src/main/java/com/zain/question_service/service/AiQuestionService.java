package com.zain.question_service.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.mistralai.MistralAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zain.question_service.dao.AiQuestionDao;
import com.zain.question_service.model.AiQuestion;
import com.zain.question_service.model.AiQuestionWrapper;
import com.zain.question_service.model.AiResponse;

@Service
public class AiQuestionService {
	
	private ChatClient chatClient;
	
	public AiQuestionService(MistralAiChatModel chatModel) {
		this.chatClient = ChatClient.create(chatModel);
	}
	
	@Autowired
	AiQuestionDao aiQuestionDao;
	

	public List<AiQuestion> generateAiQuestion(String topic, Integer numOfQuestions, String difficulty) {
		String tempt = """
				I want to create a quiz on {topic} with {numOfQuestions} questions and {difficulty} difficulty.

				Please provide the output strictly in JSON format only, no other characters.your output must start from [ and end with this ] only.
				Remove everything before [ after ]
				JSON keys will be question, option1, option2, option3, option4, rightAnswer
			""";
	
		PromptTemplate promptTemplate = new PromptTemplate(tempt);
		Prompt prompt = promptTemplate.create(Map.of("topic", topic, "numOfQuestions", numOfQuestions, "difficulty", difficulty));
		String response = chatClient.prompt(prompt).call().content();
		int startIndex = response.indexOf("[");
		int endIndex = response.lastIndexOf("]");

		if (startIndex != -1 && endIndex != -1) {
			response = response.substring(startIndex, endIndex + 1);
		}
		System.out.println(response);
		
		List<AiQuestion> questions = null;
//		System.out.println("Response="+response);
		ObjectMapper mapper = new ObjectMapper();
		try {
		    questions = mapper.readValue(response, new TypeReference<List<AiQuestion>>() {});
		} catch (JsonMappingException e) {
		    e.printStackTrace();
		} catch (IOException e) {
		    e.printStackTrace();
		}
		
		System.out.println("Questions="+questions);
		for(AiQuestion question : questions) {
			aiQuestionDao.save(question);
		}
		
		
		return questions;
	}
	
	public ResponseEntity<List<AiQuestionWrapper>> getAiQuestionforQuiz(String topic, Integer numOfQuestions, String difficulty) {
		
		List<AiQuestion> questions = generateAiQuestion(topic, numOfQuestions, difficulty);
		
		List<AiQuestionWrapper> aiQuestionWrappers = new ArrayList<>();
		
		for(AiQuestion aiQuestion : questions) {
			AiQuestionWrapper wrapper = new AiQuestionWrapper();
			wrapper.setId(aiQuestion.getId());
			wrapper.setQuestion(aiQuestion.getQuestion());
			wrapper.setOption1(aiQuestion.getOption1());
			wrapper.setOption2(aiQuestion.getOption2());
			wrapper.setOption3(aiQuestion.getOption3());
			wrapper.setOption4(aiQuestion.getOption4());
			aiQuestionWrappers.add(wrapper);
		}
		
		return ResponseEntity.ok(aiQuestionWrappers);
	}


	public ResponseEntity<Integer> getScore(List<AiResponse> responses) {
		int right = 0;

        for(AiResponse response : responses){
            AiQuestion question = aiQuestionDao.findById(response.getId()).get();
            if(response.getResponse().equals(question.getRightAnswer()))
                right++;
        }
        return new ResponseEntity<>(right, HttpStatus.OK);
	}
}
