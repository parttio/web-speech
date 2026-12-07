package org.vaadin.webspeech;

import com.vaadin.flow.component.page.PendingJavaScriptResult;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.js.JsDefinition;
import com.vaadin.flow.js.JsDefinitionImport;
import com.vaadin.flow.js.JsExpression;
import com.vaadin.flow.js.JsInvokers;

import tools.jackson.databind.JsonNode;

/**
 * The calls into {@code speech.js}, run on the UI element, which is
 * {@code this}. The build puts them into the bundle, so nothing is compiled in
 * the browser and the add-on works under a strict Content Security Policy. The
 * module is loaded by the first call.
 */
@JsDefinition
@JsDefinitionImport(from = "./webspeech/speech.js", namespace = "m")
interface SpeechJs extends JsInvokers {

    @JsExpression("return m.support()")
    PendingJavaScriptResult support();

    @JsExpression("return m.voices()")
    PendingJavaScriptResult voices();

    @JsExpression("return m.speak(this, $0, $1, $2)")
    PendingJavaScriptResult speak(String id, String text, JsonNode options);

    @JsExpression("m.cancel()")
    void cancel();

    @JsExpression("m.pause()")
    void pause();

    @JsExpression("m.resume()")
    void resume();

    @JsExpression("m.prime($0)")
    void prime(Element element);

    @JsExpression("m.unprime($0)")
    void unprime(Element element);

    @JsExpression("return m.onDeviceAvailability($0)")
    PendingJavaScriptResult onDeviceAvailability(String lang);

    @JsExpression("return m.installOnDevice($0)")
    PendingJavaScriptResult installOnDevice(String lang);

    @JsExpression("m.configure(this, $0, $1, $2)")
    void configure(String id, JsonNode config, Element target);

    @JsExpression("return m.startRecognition(this, $0, $1, $2)")
    PendingJavaScriptResult startRecognition(String id, JsonNode config, Element target);

    @JsExpression("m.stopRecognition($0)")
    void stopRecognition(String id);

    @JsExpression("m.abortRecognition($0)")
    void abortRecognition(String id);

    @JsExpression("m.dispose($0)")
    void dispose(String id);

    @JsExpression("m.configure(this, $0, $1, $2); m.bindTrigger(this, $3, $0, $4)")
    void bindTrigger(String id, JsonNode config, Element target, Element trigger, String mode);

    @JsExpression("m.unbindTrigger($0)")
    void unbindTrigger(String id);

    @JsExpression("m.configure(this, $0, $1, $2); m.bindKey(this, $0, $3, $4)")
    void bindKey(String id, JsonNode config, Element target, JsonNode keys, String mode);

    @JsExpression("m.unbindKey($0)")
    void unbindKey(String id);

    @JsExpression("m.finishBefore($0, $1, $2)")
    void finishBefore(String id, Element element, String key);

    @JsExpression("m.unfinishBefore($0)")
    void unfinishBefore(String key);
}
