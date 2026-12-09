package org.openmrs.module.coreapps.htmlformentry;

import org.apache.commons.lang.StringEscapeUtils;

/**
 * Helpers for widgets that load a saved non-coded (free text) answer into the page as JSON.
 */
class CodedOrFreeTextWidgetUtil {

    private CodedOrFreeTextWidgetUtil() {
    }

    /**
     * Non-coded answers saved through the legacyui XSS filter are stored HTML-encoded. The widgets post the
     * answer back on save, where the filter encodes it again, so give them the text the user typed.
     */
    static String decodeNonCodedAnswer(String nonCodedAnswer) {
        return nonCodedAnswer == null ? null : StringEscapeUtils.unescapeXml(nonCodedAnswer);
    }

    /**
     * Escapes <, > and & in JSON that is written into a script block, so that text such as "</script>" in a value
     * cannot end the block. The escaped JSON is equivalent.
     */
    static String escapeJsonForScript(String json) {
        if (json == null) {
            return null;
        }
        return json.replace("<", "\\u003c").replace(">", "\\u003e").replace("&", "\\u0026");
    }
}
