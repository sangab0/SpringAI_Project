package dev.first.myspringaiproject.chap02_chatmodel_advanced.controller;

import dev.first.myspringaiproject.chap02_chatmodel_advanced.service.MemoryChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * Section 2. ChatModel 심화 — 대화 기억 Web 계층
 * 슬라이드: S02_ChatModel_심화
 * S16 동기 대화 · S18 스트리밍 버전 · S19 TTFT · S20 실습 미션
 *
 * Controller는 HTTP만 담당하고, 대화 로직은 MemoryChatService에 위임합니다.
 *
 *  - 동기 대화     → POST /api/chat/{conversationId}
 *  - 스트리밍 대화  → GET  /api/chat/{conversationId}/stream
 */
/*
 * [설명] 이전 대화를 기억하면서 AI 와 대화하는 API 클래스임.
 *        AI 는 원래 앞 대화를 기억하지 못해서, 대화방 번호(conversationId)별로 서비스가 대화를 저장해 두었다가 함께 보내 줌.
 */
@RestController
@RequestMapping("/api/chat")
public class MemoryChatController {

    /* [설명] 대화 기억과 AI 호출을 맡는 서비스 객체임. Spring 이 생성자로 넣어 줌. */
    private final MemoryChatService memoryChatService;

    public MemoryChatController(MemoryChatService memoryChatService) {
        this.memoryChatService = memoryChatService;
    }

    /**
     * S16 — 동기 대화. 같은 conversationId로 보내면 이전 대화를 기억합니다.
     * S20 실습 미션① — 두 개의 conversationId로 대화가 분리되는지 확인
     * 테스트: POST http://localhost:8080/api/chat/kenneth
     *        Content-Type: text/plain
     *        Body: 제 이름은 Kenneth입니다
     *        → 이어서 같은 URL로 Body: 제 이름이 뭐라고 했죠?   → 기억!
     *        → 다른 ID(POST http://localhost:8080/api/chat/guest)로 같은 질문 → 기억 못 함
     */
    /*
     * [설명] 대화방 번호와 메시지를 받아 AI 답변을 글자로 돌려줌. 같은 번호면 기억하고 다른 번호면 기억 못 함.
     *        @PathVariable 은 주소 경로 안의 값(/kenneth 의 kenneth)을 꺼내고, @RequestBody 는 Body 의 메시지를 꺼냄.
     */
    @PostMapping("/{conversationId}")
    public String chat(@PathVariable String conversationId,
                       @RequestBody String message) {
        return memoryChatService.chat(conversationId, message);
    }

    /**
     * S18 — 스트리밍 대화(SSE). 기억을 유지하면서 첫 토큰부터 흘려보냅니다.
     * S19 — 체감 속도는 총 시간이 아니라 첫 토큰까지의 시간(TTFT)이 좌우합니다.
     * 브라우저에서 직접 열거나 curl -N 으로 확인하세요.
     * 테스트: GET http://localhost:8080/api/chat/kenneth/stream?message=제 이름이 뭐라고 했죠?
     * curl : curl -N -G "http://localhost:8080/api/chat/kenneth/stream" --data-urlencode "message=제 이름이 뭐라고 했죠?"
     */
    /*
     * [설명] 위와 같은 기억 기능에 답변을 실시간 조각(Flux)으로 보내는 스트리밍 버전임.
     *        첫 글자가 빨리 나와서 체감 속도가 빠르고, GET 이라 메시지는 ?message=... 로 받음.
     */
    @GetMapping(value = "/{conversationId}/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@PathVariable String conversationId,
                               @RequestParam String message) {
        return memoryChatService.chatStream(conversationId, message);
    }
}