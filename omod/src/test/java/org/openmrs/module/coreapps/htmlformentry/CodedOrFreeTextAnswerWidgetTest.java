package org.openmrs.module.coreapps.htmlformentry;

import org.codehaus.jackson.map.ObjectMapper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.openmrs.module.emrapi.diagnosis.CodedOrFreeTextAnswer;
import org.openmrs.module.htmlformentry.FormEntryContext;
import org.openmrs.module.htmlformentry.Translator;
import org.openmrs.ui.framework.SimpleObject;
import org.openmrs.ui.framework.UiUtils;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CodedOrFreeTextAnswerWidgetTest {

    @Test
    public void generateHtml_shouldDecodeHtmlEncodedNonCodedInitialValueOnce() throws Exception {
        CodedOrFreeTextAnswerWidget widget = new CodedOrFreeTextAnswerWidget();
        UiUtils uiUtils = mock(UiUtils.class);
        when(uiUtils.toJsonForScript(any())).thenCallRealMethod();
        when(uiUtils.encodeJsonForScript(any())).thenCallRealMethod();
        widget.setUiUtils(uiUtils);
        // the XSS filter stores "a < b & c > d" as "a &lt; b &amp; c &gt; d"; a user-typed "&lt;" is stored as "&amp;lt;"
        widget.setInitialValue(new CodedOrFreeTextAnswer("a &lt; b &amp; c &gt; d typed &amp;lt;"));

        FormEntryContext context = editContext();
        context.registerWidget(widget);
        widget.generateHtml(context);

        ArgumentCaptor<Object> json = ArgumentCaptor.forClass(Object.class);
        verify(uiUtils).toJson(json.capture());
        assertThat((String) ((SimpleObject) json.getValue()).get("word"), is("a < b & c > d typed &lt;"));
    }

    @Test
    public void generateHtml_shouldNotAllowDecodedNonCodedInitialValueToCloseTheScriptTag() throws Exception {
        CodedOrFreeTextAnswerWidget widget = new CodedOrFreeTextAnswerWidget();
        UiUtils uiUtils = mock(UiUtils.class);
        when(uiUtils.toJsonForScript(any())).thenCallRealMethod();
        when(uiUtils.encodeJsonForScript(any())).thenCallRealMethod();
        when(uiUtils.toJson(any())).thenAnswer(new Answer<String>() {
            @Override
            public String answer(InvocationOnMock invocation) throws Throwable {
                return new ObjectMapper().writeValueAsString(invocation.getArguments()[0]);
            }
        });
        widget.setUiUtils(uiUtils);
        widget.setInitialValue(new CodedOrFreeTextAnswer("&lt;/script&gt;&lt;script&gt;alert(1)&lt;/script&gt;"));

        FormEntryContext context = editContext();
        context.registerWidget(widget);
        widget.generateHtml(context);

        ArgumentCaptor<Map> config = ArgumentCaptor.forClass(Map.class);
        verify(uiUtils).includeFragment(eq("coreapps"), eq("htmlformentry/codedOrFreeTextAnswer"), config.capture());
        String initialValue = (String) config.getValue().get("initialValue");
        assertThat(initialValue, not(containsString("<")));
        assertThat(initialValue, is("{\"word\":\"\\u003c/script\\u003e\\u003cscript\\u003ealert(1)\\u003c/script\\u003e\"}"));
    }

    private FormEntryContext editContext() {
        return new FormEntryContext(FormEntryContext.Mode.EDIT) {
            @Override
            public Translator getTranslator() {
                return new Translator() {
                    @Override
                    public String translate(String localeStr, String key) {
                        return key;
                    }
                };
            }
        };
    }
}
