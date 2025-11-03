package com.zain.question_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.zain.question_service.dao.QuestionDao;
import com.zain.question_service.model.Question;
import com.zain.question_service.model.QuestionWrapper;
import com.zain.question_service.model.Response;


@Service
public class QuestionService {
	
	@Autowired
	QuestionDao questionDao;
	

	public ResponseEntity<List<Question>> getAllQuestions() {
		try {
			return new ResponseEntity<>(questionDao.findAll(), HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
	}

	public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
		try {
			return new ResponseEntity<>(questionDao.findByCategory(category), HttpStatus.OK);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
	}

	public ResponseEntity<String> addQuestion(Question question) {
		questionDao.save(question);
		return new ResponseEntity<>("Success", HttpStatus.CREATED);
	}

	public ResponseEntity<String> deleteQuestionById(int id) {
		questionDao.deleteById(id);	
		return new ResponseEntity<>("Deleted", HttpStatus.OK);
	}

	public ResponseEntity<List<Integer>> getQuestionsForQuiz(String categoryName, Integer numQuestions) {
		return new ResponseEntity<>(questionDao.findRandomQuestionsByCategory(categoryName, numQuestions), HttpStatus.OK);
	}

	public ResponseEntity<List<QuestionWrapper>> getQuestionFromId(List<Integer> questionIds) {
		List<QuestionWrapper> wrappers = new ArrayList<>();
		List<Question> questions = new ArrayList<>();
		
		for(Integer id : questionIds) {
			questions.add(questionDao.findById(id).get());
		}
		for(Question question : questions) {
			QuestionWrapper wrapper = new QuestionWrapper();
			wrapper.setId(question.getId());
			wrapper.setQuestionTitle(question.getQuestionTitle());
			wrapper.setOption1(question.getOption1());
			wrapper.setOption2(question.getOption2());
			wrapper.setOption3(question.getOption3());
			wrapper.setOption4(question.getOption4());
			wrappers.add(wrapper);
		}
		
		return new ResponseEntity<>(wrappers, HttpStatus.OK);
	}

	public ResponseEntity<Integer> getScore(List<Response> responses) {
		
		int right = 0;

        for(Response response : responses){
            Question question = questionDao.findById(response.getId()).get();
            if(response.getResponse().equals(question.getRightAnswer()))
                right++;
        }
        return new ResponseEntity<>(right, HttpStatus.OK);
	}

//	@CachePut(value = "aiQuestions", key = "#aiResponses.id")
//	public ResponseEntity<List<AiQuestionWrapper>> getAiQuestions(List<AiQuestionWrapper> aiQuestions) {
//		List<AiQuestionWrapper> questions = aiQuestions;
//		aiQuestionDao.saveAll(questions);
//		return new ResponseEntity<>(questions, HttpStatus.OK);
//	}
//	
//	public ResponseEntity<Integer> getAiQuizScore(List<AiResponse> aiResponses) {
//		List<AiResponse> reponses = aiResponses;
//		
//		int right = 0;
//		for(AiResponse response : aiResponses) {
//			AiQuestionWrapper questions = aiQuestionDao.findById(response.getId()).get();
//			if(response.getRightAnswer().equals(questions.getRightAnswer()))
//				right++;
//		}
//		
//		return new ResponseEntity<>(0, HttpStatus.OK);
//	}

	
}
