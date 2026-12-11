package dev.first.myspringaiproject.chop02_chatmodel;

import dev.first.myspringaiproject.chop02_chatmodel.dto.Answer;
import dev.first.myspringaiproject.chop02_chatmodel.dto.Question;
import org.springframework.web.bind.annotation.*;

/**
 * 슬라이드: S02_ChatModel_심화
 * S5·S6 ChatModel 직접 호출을 REST API로 노출 (실제 호출은 QuestionService)
 */
/*
 * [설명] 사용자 요청을 받아서 QuestionService 에 넘겨주는 입구(창구) 역할의 클래스임.
 *  - 컨트롤러는 요청을 받고 응답을 돌려주는 일만 하고, AI 호출 같은 실제 작업은 QuestionService 가 함.
 *    이렇게 역할을 나눠 두면 코드가 단순해지고, AI 호출 방식이 바뀌어도 컨트롤러는 안 고쳐도 됨.
 *  - @RestController, @RequestMapping("/api") 는 앞 예제와 동일함. (return 값을 그대로 응답, 주소 앞에 /api)
 */
@RestController
@RequestMapping("/api")
public class QuestionController {
    /* [설명] 실제 작업을 맡길 서비스 객체임. 생성자에서 Spring 이 넣어 줌(의존성 주입). */
    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /**
     * 질문(JSON)을 받아 Answer(JSON)로 응답 — QuestionService.getAnswer(Question)
     * 테스트: POST http://localhost:8080/api/ask
     *        Content-Type: application/json
     *        Body: {"question": "Spring AI는 무엇인가요?"}
     */
    /*
     * [설명] 질문을 JSON 으로 받아서 답변도 JSON 으로 돌려주는 POST 방식 메서드임.
     *  - @PostMapping("/ask") : POST 방식으로 /api/ask 에 요청하면 실행됨.
     *    GET 은 주소 뒤에 값을 붙여 보내지만, POST 는 요청 본문(Body)에 값을 담아 보내서 긴 내용을 보내기에 적합함.
     *  - @RequestBody : Body 에 담긴 JSON {"question": "..."} 을 Question 객체로 자동 변환해 줌.
     *  - 반환 타입이 Answer 객체라서 Spring 이 이걸 다시 JSON 으로 자동 변환해서 응답함.
     *    (Map 대신 Question/Answer 같은 DTO 클래스를 쓰면 주고받는 데이터 구조가 명확해짐.)
     */
    @PostMapping("/ask")
    public Answer askQuestion(@RequestBody Question question) {
        return questionService.getAnswer(question);
    }

    /**
     * 질문(쿼리 파라미터)을 받아 텍스트로 응답 — QuestionService.getAnswer(String)
     * 콘솔에 ChatModel 구현체 클래스명과 설정된 모델명이 출력된다.
     * 테스트: GET http://localhost:8080/api/ask?question=Spring AI는 무엇인가요?
     */
    /*
     * [설명] 같은 /api/ask 주소지만 GET 방식으로 오면 이 메서드가 실행됨. (주소는 같아도 HTTP 방식이 다르면 구분됨)
     *  - @RequestParam : 주소 뒤 ?question=질문내용 에서 질문내용을 꺼내 question 변수에 넣음.
     *  - 반환 타입이 String 이라 답변 글자가 그대로 화면에 나옴. 브라우저 주소창에서 바로 테스트하기 편함.
     *  - 위 POST 메서드와 달리 JSON 이 아니라 문자열 버전의 getAnswer(String) 을 호출함. (같은 이름, 다른 파라미터 타입 = 오버로딩)
     */
    @GetMapping("/ask")
    public String askQuestionText(@RequestParam String question) {
        return questionService.getAnswer(question);
    }
}