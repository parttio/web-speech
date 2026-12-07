package org.vaadin.webspeech.ui;

import java.io.Serializable;

/**
 * Texts of a {@link ReadAloudButton}. A text that is not set here is looked
 * up from the application's translations, see
 * {@link com.vaadin.flow.i18n.I18NProvider}, with the key given in its setter,
 * and falls back to the English default.
 *
 * <pre>{@code
 * reader.setI18n(new ReadAloudButtonI18n()
 *         .setText("Leer en voz alta")
 *         .setActiveText("Detener"));
 * }</pre>
 */
public class ReadAloudButtonI18n implements Serializable {

    static final String TEXT = "webspeech.read-aloud.text";
    static final String ACTIVE_TEXT = "webspeech.read-aloud.active-text";
    static final String TOOLTIP = "webspeech.read-aloud.tooltip";
    static final String ACTIVE_TOOLTIP = "webspeech.read-aloud.active-tooltip";
    static final String UNSUPPORTED = "webspeech.read-aloud.unsupported";

    private String text;
    private String activeText;
    private String tooltip;
    private String activeTooltip;
    private String unsupported;

    public String getText() {
        return text;
    }

    /**
     * Key {@code webspeech.read-aloud.text}, default "Read aloud".
     *
     * @param text the button text when not speaking
     * @return this object
     */
    public ReadAloudButtonI18n setText(String text) {
        this.text = text;
        return this;
    }

    public String getActiveText() {
        return activeText;
    }

    /**
     * Key {@code webspeech.read-aloud.active-text}, default "Stop reading".
     *
     * @param activeText the button text while speaking
     * @return this object
     */
    public ReadAloudButtonI18n setActiveText(String activeText) {
        this.activeText = activeText;
        return this;
    }

    public String getTooltip() {
        return tooltip;
    }

    /**
     * Key {@code webspeech.read-aloud.tooltip}, default "Read the text aloud".
     *
     * @param tooltip the tooltip when not speaking
     * @return this object
     */
    public ReadAloudButtonI18n setTooltip(String tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    public String getActiveTooltip() {
        return activeTooltip;
    }

    /**
     * Key {@code webspeech.read-aloud.active-tooltip}, default "Stop reading".
     *
     * @param activeTooltip the tooltip while speaking
     * @return this object
     */
    public ReadAloudButtonI18n setActiveTooltip(String activeTooltip) {
        this.activeTooltip = activeTooltip;
        return this;
    }

    public String getUnsupported() {
        return unsupported;
    }

    /**
     * Key {@code webspeech.read-aloud.unsupported}, default "Speech synthesis
     * is not supported by this browser".
     *
     * @param unsupported the tooltip of the disabled button when the browser
     *                    cannot speak
     * @return this object
     */
    public ReadAloudButtonI18n setUnsupported(String unsupported) {
        this.unsupported = unsupported;
        return this;
    }
}
