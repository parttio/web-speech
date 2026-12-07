package org.vaadin.webspeech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Keeps the fallbacks of the csp classifier JAR in step with the strings that
 * the add-on sends: a string without a fallback is refused under the strict
 * policy, so a changed call must fail here. The fallbacks need Flow 25.4, which
 * is not on this classpath, so their source is read instead of the class.
 */
class CspFallbacksTest {

    private static final Path FALLBACKS = Path.of("src/csp/java/org/vaadin/webspeech/csp/WebSpeechFallbacks.java");

    /** The expression of each SpeechClient.call(...) in the sources. */
    private static final Pattern CALL = Pattern.compile("\\bcall\\(\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern PARAMETER = Pattern.compile("\\$(\\d+)");
    private static final Pattern IMPORT = Pattern.compile("String IMPORT = (.*?);", Pattern.DOTALL);
    private static final Pattern LITERAL = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern FALLBACK = Pattern.compile(
            "@JsExpression\\(IMPORT \\+ \"((?:[^\"\\\\]|\\\\.)*)\"\\)\\s*PendingJavaScriptResult \\w+\\(([^)]*)\\)");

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

        String source = read(FALLBACKS);
        Matcher importDeclaration = IMPORT.matcher(source);
        assertTrue(importDeclaration.find(), "No IMPORT constant in " + FALLBACKS);
        String prefix = LITERAL.matcher(importDeclaration.group(1)).results().map(m -> unescape(m.group(1)))
                .collect(Collectors.joining());
        Map<String, Integer> declared = new TreeMap<>();
        Matcher fallback = FALLBACK.matcher(source);
        while (fallback.find()) {
            String parameters = fallback.group(2).trim();
            declared.put(prefix + unescape(fallback.group(1)),
                    parameters.isEmpty() ? 0 : parameters.split(",").length);
        }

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
