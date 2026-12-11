package dev.first.myspringaiproject.chop02_chatmodel;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 슬라이드: S02_ChatModel_심화
 * S5 ChatModel — 모델 계층: 스타터가 자동 구성한 제공자별 구현체(OpenAiChatModel)를 확인
 * (모델명 옵션은 S01_SpringAI_시작 S21 application.properties 참고)
 */
/*
 * [설명] 지금 내 프로젝트가 실제로 어떤 AI 모델 객체를 쓰고 있는지 확인해 주는 웹 API 클래스임.
 *  - @RestController : return 값을 그대로 응답으로 내보냄.
 *  - @RequestMapping("/api") : 모든 주소 앞에 /api 를 붙임.
 */
@RestController
@RequestMapping("/api")
public class ModelInfoController {

    /*
     * [설명] Spring AI 가 자동으로 만들어 둔 ChatModel 을 받아 보관하는 필드임.
     *        우리가 OpenAiChatModel 을 직접 new 하지 않아도, 스타터 의존성과 application.properties 설정만 있으면
     *        Spring 이 알아서 만들어 줌. (자동 구성)
     *        타입을 OpenAiChatModel 이 아니라 ChatModel(인터페이스)로 선언한 이유 : 특정 제공자에 묶이지 않게 하기 위함임.
     */
    private final ChatModel chatModel;

    /*
     * [설명] application.properties 의 spring.ai.openai.chat.model 값을 읽어서 modelName 에 넣음.
     *  - ${키:기본값} 형태라서 설정이 없으면 콜론 뒤의 "기본값 사용" 글자가 대신 들어감.
     *    (설정을 안 적었을 때 서버가 에러로 죽는 것을 막기 위함임.)
     *  - 값이 설정 파일에 있으면 그 값(예: gpt-4o-mini)이 들어옴.
     */
    @Value("${spring.ai.openai.chat.model:기본값 사용}")
    private String modelName;

    /* [설명] Spring 이 자동 생성한 ChatModel 을 생성자로 넣어 주고(의존성 주입), 그것을 필드에 저장함. */
    public ModelInfoController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 현재 사용 중인 ChatModel 구현 클래스와 모델명 조회
     * 테스트: GET http://localhost:8080/api/chatmodelinfo
     */
    /*
     * [설명] 현재 사용 중인 ChatModel 의 클래스 이름과 모델명을 JSON 으로 알려주는 메서드임.
     *  - chatModel instanceof OpenAiChatModel openAiChatModel :
     *      chatModel 이 실제로 OpenAiChatModel 이면 true 가 되고, 동시에 openAiChatModel 변수로 바로 형변환해 줌.
     *      OpenAI 전용 기능(getOptions)을 쓰려면 인터페이스가 아닌 구현체 타입이어야 해서 이렇게 확인함.
     *  - getOptions().getModel() : 설정 파일에 값이 없어도 실제로 사용 중인 모델명을 가져옴.
     *      그래서 @Value 로 받은 "기본값 사용" 글자를 진짜 모델명으로 덮어씀.
     *  - System.out.println : 서버 콘솔에도 같은 모델명을 출력해서 확인용으로 씀.
     *  - chatModel.getClass().getName() : 실제 구현 클래스의 전체 이름을 알려줌.
     *      (예: org.springframework.ai.openai.OpenAiChatModel)
     *  - Map.of(...) : Spring 이 {"chatModelClass":"...","modelName":"..."} JSON 으로 자동 변환해서 응답함.
     */
    @GetMapping("/chatmodelinfo")
    public Map<String, String> getModelInfo() {
        if (chatModel instanceof OpenAiChatModel openAiChatModel) {
            modelName = openAiChatModel.getOptions().getModel();
            System.out.println("현재 실제 사용 모델: " + modelName);
        }

        return Map.of(
                "chatModelClass", chatModel.getClass().getName(),
                "modelName", modelName
        );
    }
}