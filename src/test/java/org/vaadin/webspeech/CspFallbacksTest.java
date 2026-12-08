package org.vaadin.webspeech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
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
 * Keeps the fallbacks in step with the strings that the add-on sends: a string
 * without a fallback is refused under the strict policy, so a changed call must
 * fail here.
 */
class CspFallbacksTest {

    /** The expression of each SpeechClient.call(...) in the sources. */
    private static final Pattern CALL = Pattern.compile("\\bcall\\(\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern PARAMETER = Pattern.compile("\\$(\\d+)");

    @Test
    void everyStringHasAFallback() throws IOException {
        Map<String, Integer> sent = new TreeMap<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            files.filter(f -> f.toString().endsWith(".java")).forEach(f -> {
                Matcher call = CALL.matcher(read(f));
                while (call.find()) {
                    String expression = unescape(call.group(1));
                    sent.put(SpeechClient.script(expression), parameterCount(expression));
                }
            });
        }

        Map<String, Integer> declared = Arrays.stream(WebSpeechFallbacks.class.getDeclaredMethods())
                .collect(Collectors.toMap(m -> m.getAnnotation(JsExpression.class).value(),
                        m -> m.getParameterCount(), (a, b) -> a, TreeMap::new));

        assertFalse(sent.isEmpty(), "No SpeechClient.call(...) found in the sources");
        // Same strings, each with as many parameters as the call passes
        assertEquals(sent, declared);
    }

    private static int parameterCount(String expression) {
        return PARAMETER.matcher(expression).results().mapToInt(m -> Integer.parseInt(m.group(1)) + 1).max()
                .orElse(0);
    }

    private static String unescape(String literal) {
        return literal.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
