package dev.first.myspringaiproject.chap02_chatmodel_advanced.controller;

import dev.first.myspringaiproject.chap02_chatmodel_advanced.dto.Movie;
import dev.first.myspringaiproject.chap02_chatmodel_advanced.dto.ReviewAnalysis;
import dev.first.myspringaiproject.chap02_chatmodel_advanced.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * 슬라이드: S02_ChatModel_심화
 * S9~S12 구조화 응답 — entity() 매핑과 JSON 실무 함정 (호출 로직은 MovieService)
 */
/*
 * [설명] 영화 정보를 AI에게 물어보고, 답변을 글자가 아닌 Movie 객체로 받는 API 클래스임.
 *        컨트롤러는 요청만 받고, AI 호출은 MovieService 가 함.
 */
@RestController
@RequestMapping("/api/movies")
public class MovieController {
    /* [설명] AI 호출을 맡는 서비스 객체임. Spring 이 생성자로 넣어 줌. */
    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * S10 — entity() 단건 매핑
     * 테스트: GET http://localhost:8080/api/movies/one?title=기생충
     */
    /* [설명] 제목을 주면 AI 답변을 Movie 객체 1개로 바꿔서 JSON 으로 응답함. title 을 안 보내면 "기생충"을 씀. */
    @GetMapping("/one")
    public Movie one(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.findMovie(title);
    }

    /**
     * S11 — List 매핑
     * 테스트: GET http://localhost:8080/api/movies/by-director?director=봉준호&count=3
     */
    /* [설명] 감독 이름과 개수를 주면 영화 여러 편을 List<Movie> 로 받아 JSON 배열로 응답함. */
    @GetMapping("/by-director")
    public List<Movie> byDirector(@RequestParam(defaultValue = "봉준호") String director,
                                  @RequestParam(defaultValue = "3") int count) {
        return movieService.findMoviesByDirector(director, count);
    }

    /**
     * S11 확장(슬라이드 외) — List 매핑 실무형 (개수 검증 · 결과 검증 · 파싱 예외 처리)
     * 테스트: GET http://localhost:8080/api/movies/by-director/advanced?director=봉준호&count=3
     * 오류  : GET http://localhost:8080/api/movies/by-director/advanced?director=봉준호&count=0  → 400
     */
    /*
     * [설명] 위와 같은 기능인데, 실패하면 상황에 맞는 HTTP 오류 코드로 알려주는 버전임.
     *        잘못된 입력은 400, AI 응답 파싱 실패는 502 로 바꿔서 던짐. (안 바꾸면 전부 500 으로 나와 원인 구분이 안 됨)
     */
    @GetMapping("/by-director/advanced")
    public List<Movie> byDirectorAdvanced(@RequestParam(defaultValue = "봉준호") String director,
                                          @RequestParam(defaultValue = "3") int count) {
        try {
            return movieService.findMoviesByDirectorAdvanced(director, count);
        } catch (IllegalArgumentException e) {
            // 잘못된 입력값 → 400 Bad Request
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (IllegalStateException e) {
            // LLM 응답 실패(재시도 후에도 파싱 불가) → 502 Bad Gateway
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, e.getMessage(), e);
        }
    }

    /**
     * S12 함정 — 마크다운 코드펜스로 감싸져 올 수 있음. 여러 번 호출해 관찰하세요.
     * 테스트: GET http://localhost:8080/api/movies/raw-json-trap?title=기생충
     */
    /* [설명] AI 가 준 원본 글자를 그대로 보여주는 확인용 메서드임. JSON 이 ```json 으로 감싸져 오면 객체 변환이 실패할 수 있음. */
    @GetMapping("/raw-json-trap")
    public String rawJsonTrap(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.askRawJsonTrap(title);
    }

    /**
     * S12 대응① — "without markdown tags" 명시 버전
     * 테스트: GET http://localhost:8080/api/movies/raw-json-fixed?title=기생충
     */
    /* [설명] 위 문제를 줄이려고 프롬프트에 "마크다운 태그 없이 JSON 만 달라"고 적은 개선 버전임. trap 과 결과를 비교해 보면 됨. */
    @GetMapping("/raw-json-fixed")
    public String rawJsonFixed(@RequestParam(defaultValue = "기생충") String title) {
        return movieService.askRawJsonFixed(title);
    }

    /**
     * S9 — entity()가 자동 주입하는 포맷 지시문(JSON 스키마) 확인
     * 테스트: GET http://localhost:8080/api/movies/format
     */
    /* [설명] entity() 를 쓰면 Spring AI 가 "이런 JSON 형식으로 답해라"는 지시문을 질문 뒤에 자동으로 붙임. 그 내용을 확인하는 메서드임. */
    @GetMapping("/format")
    public String format() {
        return movieService.describeFormat();
    }

    /**
     * 슬라이드 외(docs/S04_추가_Jev_타입결정.pdf) — 같은 리뷰를 LLM entity()로 분석
     * 테스트: POST http://localhost:8080/api/movies/review/llm
     *        Content-Type: text/plain
     *        Body: 연출과 배우들의 연기가 훌륭했지만 결말이 조금 아쉬웠다.
     */
    /* [설명] 리뷰 글을 보내면 AI 가 분석해서 ReviewAnalysis 객체로 돌려줌. 리뷰는 길 수 있어 주소 대신 Body 에 담아 POST 로 보냄. */
    @PostMapping("/review/llm")
    public ReviewAnalysis reviewLlm(@RequestBody String review) {

        return movieService.analyzeReviewWithLlm(review);
    }

}