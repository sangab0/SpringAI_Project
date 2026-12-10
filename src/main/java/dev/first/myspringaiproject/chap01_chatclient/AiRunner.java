package dev.first.myspringaiproject.chap01_chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.swing.*;

@Component
public class AiRunner implements ApplicationRunner {
    /** 실행 여부를 결정하는 인자 이름 (--airunner) */
    private static final String RUN_OPTION = "airunner";

    private final ChatClient chatClient;

    public AiRunner(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // --airunner 인자가 없으면 실행하지 않음
        if (!args.containsOption(RUN_OPTION)) {
            return;
        }

        String answer = chatClient.prompt()
                .user("Spring AI를 한 문장으로 요약해 줘")
                .call()
                .content();
        System.out.println("answer = " + answer);

    }
}