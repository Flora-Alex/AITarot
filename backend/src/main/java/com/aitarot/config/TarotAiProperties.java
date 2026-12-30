package com.aitarot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * 谁来出解读，对应 application.yml 里的 tarot.ai
 */
@ConfigurationProperties("tarot.ai")
public record TarotAiProperties(Provider provider, Cli cli) {

    public enum Provider { DEEPSEEK, CLAUDE, CODEX }

    /**
     * @param timeout       一次最多等多久，排队的时间也算在内
     * @param maxConcurrent 同时最多跑几个命令行
     * @param passEnv       除了必要的那些，还要传给命令行的环境变量名
     */
    public record Cli(Duration timeout, int maxConcurrent, List<String> passEnv, Tool claude, Tool codex) {}

    public record Tool(String command, String model) {}
}
