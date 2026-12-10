package dev.first.myspringaiproject.chap01_chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * S20 — 기본 질의응답 (message 생략 시 기본 질문 사용)
     * 테스트: GET http://localhost:8080/api/chat?message=Spring AI는 무엇입니까?
     */
    @GetMapping("/chat")
    public String generate(@RequestParam(value = "message",
            defaultValue = "Spring AI는 무엇입니까?") String message) {
        //return chatClient.call(message);
        return chatClient.prompt().user(message).call().content();
    }
}
