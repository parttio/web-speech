package org.vaadin.webspeech.csp;

import com.vaadin.flow.component.page.PendingJavaScriptResult;
import com.vaadin.flow.js.JsDefinition;
import com.vaadin.flow.js.JsExpression;
import com.vaadin.flow.js.JsInvokers;
import com.vaadin.flow.js.JsStringFallback;

/**
 * The JavaScript that web-speech sends to the browser as strings, declared as
 * fallbacks. Under the strict Content Security Policy of Vaadin 25.4, the
 * application build puts these functions into the bundle, and Flow runs them
 * when web-speech sends the matching string instead of refusing it. Nothing
 * calls the methods.
 * <p>
 * Each expression must match a string of web-speech exactly, which
 * {@code CspFallbacksTest} checks. On Vaadin before 25.4 the annotations and
 * {@code JsInvokers} are not there, and nothing loads this interface.
 */
@JsDefinition
@JsStringFallback
public interface WebSpeechFallbacks extends JsInvokers {

    /** Imports speech.js, then runs the rest of the expression with it as {@code m}. */
    String IMPORT = "return import(new URL(this.getAttribute('data-web-speech-module'), document.baseURI).href)"
            + ".then(m => ";

    @JsExpression(IMPORT + "m.support())")
    PendingJavaScriptResult support();

    @JsExpression(IMPORT + "m.voices())")
    PendingJavaScriptResult voices();

    @JsExpression(IMPORT + "m.prime($0))")
    PendingJavaScriptResult prime(Object component);

    @JsExpression(IMPORT + "m.unprime($0))")
    PendingJavaScriptResult unprime(Object component);

    @JsExpression(IMPORT + "m.onDeviceAvailability($0))")
    PendingJavaScriptResult onDeviceAvailability(Object lang);

    @JsExpression(IMPORT + "m.installOnDevice($0))")
    PendingJavaScriptResult installOnDevice(Object lang);

    @JsExpression(IMPORT + "m.configure(this, $0, $1, $2))")
    PendingJavaScriptResult configure(Object id, Object config, Object target);

    @JsExpression(IMPORT + "m.startRecognition(this, $0, $1, $2))")
    PendingJavaScriptResult startRecognition(Object id, Object config, Object target);

    @JsExpression(IMPORT + "m.stopRecognition($0))")
    PendingJavaScriptResult stopRecognition(Object id);

    @JsExpression(IMPORT + "m.abortRecognition($0))")
    PendingJavaScriptResult abortRecognition(Object id);

    @JsExpression(IMPORT + "m.dispose($0))")
    PendingJavaScriptResult dispose(Object id);

    @JsExpression(IMPORT + "(m.configure(this, $0, $1, $2), m.bindTrigger(this, $3, $0, $4)))")
    PendingJavaScriptResult bindTrigger(Object id, Object config, Object target, Object trigger, Object mode);

    @JsExpression(IMPORT + "m.unbindTrigger($0))")
    PendingJavaScriptResult unbindTrigger(Object id);

    @JsExpression(IMPORT + "(m.configure(this, $0, $1, $2), m.bindKey(this, $0, $3, $4)))")
    PendingJavaScriptResult bindKey(Object id, Object config, Object target, Object keys, Object mode);

    @JsExpression(IMPORT + "m.unbindKey($0))")
    PendingJavaScriptResult unbindKey(Object id);

    @JsExpression(IMPORT + "m.finishBefore($0, $1, $2))")
    PendingJavaScriptResult finishBefore(Object id, Object component, Object key);

    @JsExpression(IMPORT + "m.unfinishBefore($0))")
    PendingJavaScriptResult unfinishBefore(Object key);

    @JsExpression(IMPORT + "m.speak(this, $0, $1, $2))")
    PendingJavaScriptResult speak(Object id, Object text, Object options);

    @JsExpression(IMPORT + "m.cancel())")
    PendingJavaScriptResult cancel();

    @JsExpression(IMPORT + "m.pause())")
    PendingJavaScriptResult pause();

    @JsExpression(IMPORT + "m.resume())")
    PendingJavaScriptResult resume();
}
