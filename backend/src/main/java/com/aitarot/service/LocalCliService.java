package com.aitarot.service;

import com.aitarot.config.TarotAiProperties;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 用这台电脑上装好并登录过的 AI 命令行（Claude Code、Codex）出回复。
 * 用的是使用者自己的登录，只给使用者自己用，不要拿来给别人提供服务。
 */
@Service
public class LocalCliService {

    /** 传给命令行的环境变量只有这些：找得到命令、找得到登录信息、照使用者原来的方式联网 */
    private static final List<String> BASE_ENV = List.of(
            "PATH", "HOME", "USER", "LOGNAME", "SHELL", "TMPDIR", "LANG", "LC_ALL", "LC_CTYPE",
            "CLAUDE_CONFIG_DIR", "CODEX_HOME",
            "HTTP_PROXY", "HTTPS_PROXY", "ALL_PROXY", "NO_PROXY",
            "http_proxy", "https_proxy", "all_proxy", "no_proxy");

    /** Codex 没有“不给任何工具”的开关，只能把带工具的功能逐个关掉。code_mode_host 关掉后，剩下的 exec 也执行不了 */
    private static final List<String> CODEX_DISABLED = List.of(
            "code_mode_host", "shell_tool", "unified_exec", "apps", "plugins", "hooks", "memories", "goals",
            "multi_agent", "browser_use", "computer_use", "image_generation", "view_image", "sleep_tool",
            "shell_snapshot");

    /** 等回复时隔多久往页面写一个换行。不写东西就发现不了页面已经断开；开头的空白页面会去掉 */
    private static final Duration HEARTBEAT = Duration.ofSeconds(2);

    private static final int MAX_OUTPUT_BYTES = 1024 * 1024;
    private static final int MAX_REASON_CHARS = 500;

    private final TarotAiProperties properties;
    private final Semaphore slots;
    private final Set<Process> running = ConcurrentHashMap.newKeySet();

    public LocalCliService(TarotAiProperties properties) {
        this.properties = properties;
        this.slots = new Semaphore(properties.cli().maxConcurrent());
    }

    public Flux<String> ask(String systemRole, String prompt) {
        // 按行发出去：一大段一次写出会被从汉字中间切开，页面上就成了乱码
        Flux<String> answer = Mono.fromCallable(() -> switch (properties.provider()) {
                    case CLAUDE -> run(claudeCommand(systemRole), prompt);
                    case CODEX -> run(codexCommand(), systemRole + "\n" + prompt);
                    case DEEPSEEK -> throw new IllegalStateException("DeepSeek 不走本机命令行");
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapIterable(text -> List.of(text.split("(?<=\n)")));

        return answer.publish(shared -> Flux.merge(
                Flux.interval(HEARTBEAT).onBackpressureDrop().map(i -> "\n").takeUntilOther(shared.onErrorComplete()),
                shared));
    }

    /** 参数里只有服务端写死的内容和配置，用户填的都走标准输入 */
    private List<String> claudeCommand(String systemRole) {
        TarotAiProperties.Tool claude = properties.cli().claude();
        return List.of(claude.command(), "-p",
                "--model", claude.model(),
                "--system-prompt", systemRole,
                "--tools", "",
                "--strict-mcp-config",
                "--safe-mode",
                "--no-session-persistence",
                "--output-format", "text");
    }

    private List<String> codexCommand() {
        TarotAiProperties.Tool codex = properties.cli().codex();
        List<String> command = new ArrayList<>(List.of(codex.command(), "exec",
                "--model", codex.model(),
                "--ephemeral",
                "--ignore-user-config",
                "--ignore-rules",
                "--skip-git-repo-check",
                "--sandbox", "read-only",
                "--no-subagents"));
        CODEX_DISABLED.forEach(feature -> command.addAll(List.of("--disable", feature)));
        command.addAll(List.of(
                "-c", "web_search=\"disabled\"",
                "-c", "approval_policy=\"never\"",
                "-c", "skills.include_instructions=false",
                "-c", "model_reasoning_effort=\"low\"",
                "-"));
        return command;
    }

    private String run(List<String> command, String input) throws Exception {
        long deadline = System.nanoTime() + properties.cli().timeout().toNanos();
        if (!slots.tryAcquire(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) {
            throw new IllegalStateException("本机命令行都在忙，排队超时");
        }
        try {
            Path workDir = Files.createTempDirectory("ai-tarot-");
            try {
                return runIn(workDir, command, input, deadline);
            } finally {
                FileSystemUtils.deleteRecursively(workDir);
            }
        } finally {
            slots.release();
        }
    }

    private String runIn(Path workDir, List<String> command, String input, long deadline) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command).directory(workDir.toFile());
        builder.environment().keySet().removeIf(
                name -> !BASE_ENV.contains(name) && !properties.cli().passEnv().contains(name));

        Process process = builder.start();
        running.add(process);
        try {
            CompletableFuture<String> stdout = readAsync(process.getInputStream());
            CompletableFuture<String> stderr = readAsync(process.getErrorStream());
            Schedulers.boundedElastic().schedule(() -> write(process.getOutputStream(), input));

            // 页面断开时这个线程会被中断，waitFor 抛出异常，走到 finally 里杀掉子进程
            if (!process.waitFor(deadline - System.nanoTime(), TimeUnit.NANOSECONDS)) {
                throw new TimeoutException();
            }
            // 它退出了，它留下的后台进程也可能还占着输出，所以这里也要限时
            String answer = stdout.get(deadline - System.nanoTime(), TimeUnit.NANOSECONDS).strip();
            String log = stderr.get(deadline - System.nanoTime(), TimeUnit.NANOSECONDS);
            if (process.exitValue() != 0) {
                throw new IllegalStateException(command.get(0) + " 出错退出，退出码 " + process.exitValue()
                        + "：" + tail(log + "\n" + answer));
            }
            if (answer.isEmpty()) {
                throw new IllegalStateException(command.get(0) + " 没有返回内容：" + tail(log));
            }
            return answer;
        } catch (TimeoutException e) {
            throw new IllegalStateException(command.get(0) + " 超时，" + properties.cli().timeout().toSeconds() + " 秒内没有回复");
        } finally {
            kill(process);
            running.remove(process);
        }
    }

    private CompletableFuture<String> readAsync(InputStream stream) {
        return CompletableFuture.supplyAsync(() -> {
            try (stream) {
                return new String(stream.readNBytes(MAX_OUTPUT_BYTES), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, task -> Schedulers.boundedElastic().schedule(task));
    }

    private void write(OutputStream stream, String input) {
        try (stream) {
            stream.write(input.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            // 它没读完就退出了，原因看退出码和错误输出
        }
    }

    /** 命令外面常包着一层脚本，只杀它自己的话，里面真正在跑的那个还活着 */
    private void kill(Process process) {
        List<ProcessHandle> children = process.descendants().toList();
        process.destroyForcibly();
        children.forEach(ProcessHandle::destroyForcibly);
    }

    private String tail(String text) {
        String reason = text.strip();
        return reason.substring(Math.max(0, reason.length() - MAX_REASON_CHARS));
    }

    @PreDestroy
    void killAll() {
        running.forEach(this::kill);
    }
}
