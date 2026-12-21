/*
 * Copyright OmniFaces
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package org.omnifaces.filter;

import static java.util.logging.Level.WARNING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("removal")
class CharacterEncodingFilterTest {

    private final Logger logger = Logger.getLogger(CharacterEncodingFilter.class.getName());
    private final RecordingHandler handler = new RecordingHandler();

    @BeforeEach
    void addHandler() {
        logger.addHandler(handler);
    }

    @AfterEach
    void removeHandler() {
        logger.removeHandler(handler);
    }

    @Test
    void initWarnsWithDefaultEncodingInWebXmlSnippet() throws ServletException {
        initFilter(null);
        assertWarnedWith("<request-character-encoding>UTF-8</request-character-encoding>");
    }

    @Test
    void initWarnsWithConfiguredEncodingInWebXmlSnippet() throws ServletException {
        initFilter("ISO-8859-1");
        assertWarnedWith("<request-character-encoding>ISO-8859-1</request-character-encoding>");
    }

    @Test
    void initWithInvalidEncodingFailsWithoutWarning() {
        assertThrows(ServletException.class, () -> initFilter("invalid charset"));
        assertTrue(handler.records.isEmpty());
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static void initFilter(String encoding) throws ServletException {
        var config = mock(FilterConfig.class);
        when(config.getInitParameter("encoding")).thenReturn(encoding);
        new CharacterEncodingFilter().init(config);
    }

    private void assertWarnedWith(String snippet) {
        assertEquals(1, handler.records.size());
        var logRecord = handler.records.get(0);
        assertEquals(WARNING, logRecord.getLevel());
        assertTrue(logRecord.getMessage().contains(snippet), logRecord.getMessage());
    }

    private static class RecordingHandler extends Handler {

        private final List<LogRecord> records = new ArrayList<>();

        @Override
        public void publish(LogRecord logRecord) {
            records.add(logRecord);
        }

        @Override
        public void flush() {
            //
        }

        @Override
        public void close() {
            //
        }

    }

}
