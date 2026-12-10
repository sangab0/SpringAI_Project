package dev.first.myspringaiproject.chap01_chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

/*
 * [설명] 브라우저에서 주소를 치면 AI가 대답해 주는 웹 API 클래스임.
 *  - @RestController : 메서드가 return 하는 값을 그대로 응답(화면)에 출력함.
 *                      없으면 Spring이 return 값을 HTML 파일명으로 착각해서 파일을 찾음.
 *  - @RequestMapping("/api") : 이 클래스의 모든 주소 앞에 /api 를 붙임.
 *                      그래서 /chat 은 실제로 http://localhost:8080/api/chat 이 됨.
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    /** 한국어 응답을 강제하는 System Prompt */
    /*
     * [설명] AI에게 미리 주는 행동 지침임. 직원에게 "손님한테는 항상 존댓말 써"라고 말해 두는 것과 같음.
     *        사용자가 영어로 물어봐도 이 지침 때문에 한국어로 답함.
     *        static final 인 이유 : 값이 바뀔 일이 없고, 여러 메서드에서 똑같이 가져다 쓰기 위함임.
     */
    private static final String KOREAN_SYSTEM_PROMPT = "한국어로 답변하세요";

    /*
     * [설명] AI와 대화하는 전화기 같은 객체임.
     *        모든 메서드가 이 객체로 AI에게 요청을 보내므로 필드로 보관함.
     *        final 은 한 번 정해지면 바꾸지 않겠다는 뜻이라 실수로 교체되는 것을 막아 줌.
     */
    private final ChatClient chatClient;

    /*
     * [설명] 서버 시작 시 Spring이 이 생성자를 자동 호출하면서 ChatClient.Builder 를 넣어 줌. (의존성 주입)
     *        직접 new 하지 않아도 되는 이유 : Spring AI가 application.properties 의 API Key, 모델명 등을 읽어서
     *        Builder 를 미리 준비해 두기 때문임.
     *        Builder 는 설계도이고, build() 를 호출해야 실제로 쓸 수 있는 ChatClient 가 완성됨.
     *        생성자가 하나뿐이면 @Autowired 를 생략해도 자동 주입됨.
     */
    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * S20 — 기본 질의응답 (message 생략 시 기본 질문 사용)
     * 테스트: GET http://localhost:8080/api/chat?message=Spring AI는 무엇입니까?
     */
    /*
     * [설명] 질문을 그대로 AI에게 보내고 답변 글자를 그대로 돌려받는 가장 기본적인 방식임.
     *  - @GetMapping("/chat") : /api/chat 주소로 접속하면 이 메서드가 실행됨.
     *  - @RequestParam : 주소 뒤 ?message=질문내용 에서 질문내용을 꺼내 message 변수에 넣음.
     *                    defaultValue 는 message 없이 접속했을 때 대신 쓰는 기본 질문임.
     *  - prompt()      : 새 질문 작성을 시작함.
     *  - user(message) : 사용자가 이렇게 물어봤다고 질문을 담음.
     *  - call()        : AI에게 실제로 전송하고 답변이 전부 완성될 때까지 기다림. (동기 방식)
     *  - content()     : AI가 돌려준 여러 정보 중 답변 글자만 꺼냄.
     *  - 반환 타입이 String 이라 답변 글자가 그대로 브라우저 화면에 나옴.
     *  - //return chatClient.call(message); 는 예전 버전 방식이고, 지금은 prompt() 로 시작하는 방식을 씀.
     */
    @GetMapping("/chat")
    public String generate(@RequestParam(value = "message",
            defaultValue = "Spring AI는 무엇입니까?") String message) {
        //return chatClient.call(message);
        return chatClient.prompt().user(message).call().content();
    }

    /**
     * 슬라이드 외 확장 — 파라미터 바인딩 후 Map(JSON)으로 응답
     * (변수 바인딩은 S03_Prompt_Engineering S8에서 본격적으로 다룸)
     * 테스트: GET http://localhost:8080/api/mapresponse?topic=RAG
     */
    /*
     * [설명] 질문 문장은 고정하고 그 안의 단어만 바꿔 끼우는 방식임. (편지 양식에 이름만 바꿔 쓰는 것과 같음)
     *  - {topic} 은 빈칸(자리표시자)임.
     *  - .param("topic", topic) 이 빈칸에 실제 값을 채움. topic=RAG 면 "RAG이란 무엇인지 말해 주세요."가 됨.
     *  - 이렇게 쓰는 이유 : 문자열을 + 로 이어 붙이는 것보다 문장 틀이 잘 보이고 값만 바꿔 재사용하기 쉬움.
     *  - u -> u.text(...) 는 람다식으로, 사용자 메시지를 이렇게 구성하라고 코드로 전달하는 문법임.
     *  - var 는 타입을 컴파일러가 자동으로 정해 주는 문법이고, 여기서는 String 임.
     *  - Map.of("answer", response) 로 반환하면 Spring이 {"answer":"답변내용"} JSON 으로 자동 변환함.
     *    프론트엔드(JavaScript)가 쓰기 편한 형태로 주려는 목적임.
     */
    @GetMapping("/mapresponse")
    Map<String,String> chat(@RequestParam String topic) {
        var response = chatClient.prompt()
                .user(u -> u.text("{topic}이란 무엇인지 말해 주세요.").param("topic",topic))
                .call()
                .content();
        return Map.of("answer",response);
    }

    /**
     * 슬라이드 외 확장 — PromptTemplate으로 프롬프트 생성 후 호출
     * (PromptTemplate은 S03_Prompt_Engineering S8에서 본격적으로 다룸)
     * 테스트: GET http://localhost:8080/api/chat-with-prompt?subject=Spring Boot
     */
    /*
     * [설명] mapresponse 와 하는 일은 같지만 질문 틀을 별도 객체로 먼저 만들어 둔다는 점이 다름.
     *  1) new PromptTemplate("{subject}은 무엇인가요? ") : 빈칸이 있는 질문 틀을 만듦.
     *  2) promptTemplate.create(Map.of("subject", subject)) : 빈칸에 값을 채워 완성된 질문(Prompt)을 만듦.
     *     subject=Spring Boot 면 "Spring Boot은 무엇인가요?"가 됨.
     *  3) chatClient.prompt(prompt) : 완성된 질문 객체를 통째로 AI에게 보냄. (.user() 로 글자를 넣던 방식과 다른 점)
     *  - 이렇게 쓰는 이유 : 질문 틀을 변수로 빼 두면 여러 곳에서 재사용하기 쉽고, 나중에 파일로 분리해 관리하기 쉬움.
     *                       질문이 길고 복잡할수록 이 방식이 유리함.
     *  - Map 으로 감싸 반환하는 이유 : mapresponse 처럼 JSON 으로 응답하기 위함임.
     */
    @GetMapping("/chat-with-prompt")
    Map<String,String> chatWithPrompt(@RequestParam String subject) {
        PromptTemplate promptTemplate = new PromptTemplate("{subject}은 무엇인가요? ");
        Prompt prompt = promptTemplate.create(Map.of("subject", subject));
        String answer = chatClient.prompt(prompt).call().content();
        return Map.of( "answer", answer);
    }

    /**
     * S23 — SSE 스트리밍 응답 (call() 대신 stream(), 한국어 고정)
     * 테스트: GET http://localhost:8080/api/stream?question=Spring AI의 장점을 알려줘
     * curl : curl -N -G "http://localhost:8080/api/stream" --data-urlencode "question=Spring AI의 장점을 알려줘"
     * 화면 : http://localhost:8080/chat-stream.html (src/main/resources/static/chat-stream.html — call() 과 비교 가능)
     */
    /*
     * [설명] 답변이 다 완성되길 기다리지 않고 AI가 글자를 만드는 대로 조금씩 실시간 전송하는 방식임.
     *        ChatGPT 화면에서 글자가 타닥타닥 나타나는 것과 같은 원리임.
     *  - stream() : call() 은 답변 전체가 끝나야 응답해서 긴 답변은 오래 기다려야 하지만,
     *                            stream() 은 첫 글자부터 바로 보여줘서 체감 속도가 훨씬 빠름.
     *  - Flux<String> : 글자 조각들이 시간 간격을 두고 하나씩 흘러오는 통로임. (Reactor 라이브러리 타입)
     *                   call() 은 String 하나를 주지만 stream() 은 조각이 여러 개라서 Flux 로 받음.
     *  - produces = TEXT_EVENT_STREAM_VALUE : 응답 형식을 text/event-stream(SSE)으로 지정함.
     *                   연결을 끊지 않고 서버가 데이터를 계속 밀어 보내는 방식이며, 이게 있어야 브라우저가 실시간으로 받음.
     *  - system(KOREAN_SYSTEM_PROMPT) : AI에게 한국어로 답하라는 지침을 줌. 질문(user)과 별개로 답변 규칙을 정하는 용도임.
     *  - content() : 각 조각에서 글자만 꺼냄.
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question) {
        Flux<String> content = chatClient.prompt()
                .system(KOREAN_SYSTEM_PROMPT) //스트리밍 응답을 한국어로 고정
                .user(question)
                .stream()
                .content();
        return content;
    }

}