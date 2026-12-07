package org.vaadin.webspeech.ui;

import java.io.Serializable;

/**
 * Texts of a {@link DictationButton}. A text that is not set here is looked
 * up from the application's translations, see
 * {@link com.vaadin.flow.i18n.I18NProvider}, with the key given in its setter,
 * and falls back to the English default.
 *
 * <pre>{@code
 * mic.setI18n(new DictationButtonI18n()
 *         .setText("Dictar")
 *         .setActiveText("Detener"));
 * }</pre>
 */
public class DictationButtonI18n implements Serializable {

    static final String TEXT = "webspeech.dictation.text";
    static final String ACTIVE_TEXT = "webspeech.dictation.active-text";
    static final String TOGGLE_TOOLTIP = "webspeech.dictation.toggle-tooltip";
    static final String TAP_OR_HOLD_TOOLTIP = "webspeech.dictation.tap-or-hold-tooltip";
    static final String HOLD_TOOLTIP = "webspeech.dictation.hold-tooltip";
    static final String ACTIVE_TOOLTIP = "webspeech.dictation.active-tooltip";
    static final String UNSUPPORTED = "webspeech.dictation.unsupported";

    private String text;
    private String activeText;
    private String toggleTooltip;
    private String tapOrHoldTooltip;
    private String holdTooltip;
    private String activeTooltip;
    private String unsupported;

    public String getText() {
        return text;
    }

    /**
     * Key {@code webspeech.dictation.text}, default "Dictate".
     *
     * @param text the button text when not listening, the accessible name
     *             if the button shows only the icon
     * @return this object
     */
    public DictationButtonI18n setText(String text) {
        this.text = text;
        return this;
    }

    public String getActiveText() {
        return activeText;
    }

    /**
     * Key {@code webspeech.dictation.active-text}, default "Stop dictation".
     *
     * @param activeText the button text while listening
     * @return this object
     */
    public DictationButtonI18n setActiveText(String activeText) {
        this.activeText = activeText;
        return this;
    }

    public String getToggleTooltip() {
        return toggleTooltip;
    }

    /**
     * Key {@code webspeech.dictation.toggle-tooltip}, default "Dictate text
     * using your microphone".
     *
     * @param toggleTooltip the tooltip when not listening, with
     *                      {@link org.vaadin.webspeech.TriggerMode#TOGGLE}
     * @return this object
     */
    public DictationButtonI18n setToggleTooltip(String toggleTooltip) {
        this.toggleTooltip = toggleTooltip;
        return this;
    }

    public String getTapOrHoldTooltip() {
        return tapOrHoldTooltip;
    }

    /**
     * Key {@code webspeech.dictation.tap-or-hold-tooltip}, default "Tap to
     * dictate, or hold down and speak".
     *
     * @param tapOrHoldTooltip the tooltip when not listening, with
     *                         {@link org.vaadin.webspeech.TriggerMode#TAP_OR_HOLD}
     * @return this object
     */
    public DictationButtonI18n setTapOrHoldTooltip(String tapOrHoldTooltip) {
        this.tapOrHoldTooltip = tapOrHoldTooltip;
        return this;
    }

    public String getHoldTooltip() {
        return holdTooltip;
    }

    /**
     * Key {@code webspeech.dictation.hold-tooltip}, default "Hold down and
     * speak".
     *
     * @param holdTooltip the tooltip when not listening, with
     *                    {@link org.vaadin.webspeech.TriggerMode#HOLD}
     * @return this object
     */
    public DictationButtonI18n setHoldTooltip(String holdTooltip) {
        this.holdTooltip = holdTooltip;
        return this;
    }

    public String getActiveTooltip() {
        return activeTooltip;
    }

    /**
     * Key {@code webspeech.dictation.active-tooltip}, default "Stop listening,
     * Escape to cancel".
     *
     * @param activeTooltip the tooltip while listening
     * @return this object
     */
    public DictationButtonI18n setActiveTooltip(String activeTooltip) {
        this.activeTooltip = activeTooltip;
        return this;
    }

    public String getUnsupported() {
        return unsupported;
    }

    /**
     * Key {@code webspeech.dictation.unsupported}, default "Speech recognition
     * is not supported by this browser".
     *
     * @param unsupported the tooltip of the disabled button when the browser
     *                    cannot recognize speech
     * @return this object
     */
    public DictationButtonI18n setUnsupported(String unsupported) {
        this.unsupported = unsupported;
        return this;
    }
}
