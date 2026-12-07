package org.vaadin.webspeech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.vaadin.webspeech.csp.WebSpeechFallbacks;

import com.vaadin.flow.js.JsExpression;

/**
 * Keeps the fallbacks in step with the strings that web-speech sends: a
 * string without a fallback is refused under the strict policy, so a changed
 * call in web-speech must fail here.
 */
class WebSpeechFallbacksTest {

    /** The expression of each SpeechClient.call(...) in the web-speech sources. */
    private static final Pattern CALL = Pattern.compile("\\bcall\\(\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern PARAMETER = Pattern.compile("\\$(\\d+)");

    @Test
    void everyStringOfWebSpeechHasAFallback() throws IOException {
        Map<String, Integer> sent = sentScripts();
        Map<String, Integer> declared = Arrays.stream(WebSpeechFallbacks.class.getDeclaredMethods())
                .collect(Collectors.toMap(m -> m.getAnnotation(JsExpression.class).value(),
                        Method::getParameterCount, (a, b) -> a, TreeMap::new));

        assertFalse(sent.isEmpty(), "No SpeechClient.call(...) found in the web-speech sources");
        // Same strings, each with as many parameters as the call passes
        assertEquals(sent, declared);
    }

    private static Map<String, Integer> sentScripts() throws IOException {
        Map<String, Integer> scripts = new TreeMap<>();
        try (Stream<Path> files = Files.walk(Path.of("../web-speech/src/main/java"))) {
            files.filter(f -> f.toString().endsWith(".java")).forEach(f -> {
                Matcher call = CALL.matcher(read(f));
                while (call.find()) {
                    String expression = call.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
                    scripts.put(SpeechClient.script(expression), parameterCount(expression));
                }
            });
        }
        return scripts;
    }

    private static int parameterCount(String expression) {
        return PARAMETER.matcher(expression).results().mapToInt(m -> Integer.parseInt(m.group(1)) + 1).max()
                .orElse(0);
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
