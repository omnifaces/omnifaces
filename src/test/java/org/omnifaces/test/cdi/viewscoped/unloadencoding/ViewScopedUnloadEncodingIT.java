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
package org.omnifaces.test.cdi.viewscoped.unloadencoding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * A servlet filter may call {@link org.omnifaces.cdi.viewscope.ViewScopeManager#isUnloadRequest(jakarta.servlet.http.HttpServletRequest)} on every request.
 * This must not parse the request body, else a character encoding set afterwards has no effect, and a non-ASCII form value comes out garbled. The filter of
 * this test sets the character encoding right after calling it, and the web.xml of this test sets none.
 */
public class ViewScopedUnloadEncodingIT extends OmniFacesIT {

    private static final String NON_ASCII_INPUT = "jürgen";

    @FindBy(id = "form:input")
    private WebElement input;

    @FindBy(id = "form:submit")
    private WebElement submit;

    @FindBy(id = "output")
    private WebElement output;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(ViewScopedUnloadEncodingIT.class);
    }

    @Test
    void submitNonAsciiInputWhileFilterChecksUnloadRequest() {
        input.sendKeys(NON_ASCII_INPUT);
        guardHttp(submit::click);
        assertEquals(NON_ASCII_INPUT, output.getText());
    }

}
