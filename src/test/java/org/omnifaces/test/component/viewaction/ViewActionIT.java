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
package org.omnifaces.test.component.viewaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.OmniFacesIT.WebXml.withErrorPage;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.By;

public class ViewActionIT extends OmniFacesIT {

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(ViewActionIT.class).withWebXml(withErrorPage).createDeployment();
    }

    @Test
    void literalOutcome() {
        assertRedirectedFrom("literal");
    }

    @Test
    void actionMethodTakesPrecedenceOverGetter() {
        assertRedirectedFrom("method");
    }

    @Test
    void resourceBundleKey() {
        assertRedirectedFrom("bundle");
    }

    @Test
    void beanProperty() {
        assertRedirectedFrom("property");
    }

    @Test
    void resourceBundleKeyViaFaceletsVariable() {
        openWithQueryString("action=variable");
        assertEquals("bundle", getSource());
    }

    @Test
    void resourceBundleKeyViaIncludeParam() {
        openWithQueryString("action=includeParam");
        assertEquals("bundle", getSource());
    }

    @Test
    void resourceBundleKeyOnPostback() {
        openWithQueryString("action=none");
        guardHttp(browser.findElement(By.id("form:postback"))::click);
        assertEquals("bundle", getSource());
    }

    @Test
    void mapKey() {
        assertRedirectedFrom("map");
    }

    @Test
    void unknownMethodIsReportedAsMethodNotFound() {
        assertMethodNotFound("unknown");
    }

    @Test
    void unknownBundleKeyIsReportedAsMethodNotFound() {
        assertMethodNotFound("unknownBundleKey");
    }

    @Test
    void unknownMapKeyIsReportedAsMethodNotFound() {
        assertMethodNotFound("unknownMapKey");
    }

    private void assertRedirectedFrom(String action) {
        openWithQueryString("action=" + action);
        assertEquals(action, getSource());
    }

    private void assertMethodNotFound(String action) {
        openWithQueryString("action=" + action);
        assertTrue(browser.getPageSource().contains("Method not found"), browser.getPageSource());
    }

    private static String getSource() {
        return browser.findElement(By.id("from")).getText();
    }

}
