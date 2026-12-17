package org.vaadin.webspeech;

import com.vaadin.flow.component.page.PendingJavaScriptResult;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.js.JsDefinition;
import com.vaadin.flow.js.JsDefinitionImport;
import com.vaadin.flow.js.JsModuleInvokers;
import com.vaadin.flow.js.OptionalElement;

import tools.jackson.databind.JsonNode;

/**
 * The exports of {@code speech.js}, each method calling the export of the same
 * name. The build puts them into the bundle, so nothing is compiled in the
 * browser and the add-on works under a strict Content Security Policy.
 * {@code host} is the UI element, on which the module dispatches its events.
 */
@JsDefinition
@JsDefinitionImport(from = "./webspeech/speech.js")
interface SpeechJs extends JsModuleInvokers {

    PendingJavaScriptResult support();

    PendingJavaScriptResult voices();

    @OptionalElement
    PendingJavaScriptResult speak(Element host, String id, String text, JsonNode options);

    void cancel();

    void pause();

    void resume();

    @OptionalElement
    void prime(Element element);

    @OptionalElement
    void unprime(Element element);

    PendingJavaScriptResult onDeviceAvailability(String lang);

    PendingJavaScriptResult installOnDevice(String lang);

    @OptionalElement
    void configure(Element host, String id, JsonNode config, Element target);

    @OptionalElement
    PendingJavaScriptResult startRecognition(Element host, String id, JsonNode config, Element target);

    void stopRecognition(String id);

    void abortRecognition(String id);

    void dispose(String id);

    @OptionalElement
    void bindTrigger(Element host, Element trigger, String id, String mode);

    void unbindTrigger(String id);

    @OptionalElement
    void bindKey(Element host, String id, JsonNode keys, String mode);

    void unbindKey(String id);

    @OptionalElement
    void finishBefore(String id, Element element, String key);

    void unfinishBefore(String key);
}
