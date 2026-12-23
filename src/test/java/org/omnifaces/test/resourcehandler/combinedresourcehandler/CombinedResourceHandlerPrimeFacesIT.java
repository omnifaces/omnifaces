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
package org.omnifaces.test.resourcehandler.combinedresourcehandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.OmniFacesIT.FacesConfig.withCombinedResourceHandlerAndPrimeFacesExtensions;
import static org.omnifaces.util.Utils.unserializeURLSafe;

import java.util.List;
import java.util.regex.Pattern;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * The <code>HeadRenderer</code> of PrimeFaces hardcodes the stylesheets of the theme and the icons. The <code>PrimeFacesResourceProcessor</code> of PrimeFaces
 * Extensions adds them as component resources before the view is rendered, so that they can be combined.
 */
public class CombinedResourceHandlerPrimeFacesIT extends OmniFacesIT {

    private static final Pattern COMBINED_STYLESHEET_ID = Pattern.compile("/jakarta\\.faces\\.resource/([^/.]+)\\.css\\.xhtml.*ln=omnifaces\\.combined");

    @FindBy(css = "link[rel=stylesheet]")
    private List<WebElement> stylesheets;

    @FindBy(id = "form:nonAjax")
    private WebElement nonAjax;

    @FindBy(id = "form:ajax")
    private WebElement ajax;

    @FindBy(id = "form:ajaxRequest")
    private WebElement ajaxRequest;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(CombinedResourceHandlerPrimeFacesIT.class)
            .withFacesConfig(withCombinedResourceHandlerAndPrimeFacesExtensions)
            .withPrimeFacesAndExtensions()
            .createDeployment();
    }

    @Test
    void themeAndIconsAreCombinedBeforeComponents() {
        verifyStylesheets();
        guardHttp(nonAjax::click);
        verifyStylesheets();
    }

    @Test
    void settingsAreApplied() {
        verifySettings();
        guardHttp(nonAjax::click);
        verifySettings();
    }

    @Test
    void ajaxWorks() {
        assertEquals("false", ajaxRequest.getText());
        guardPrimeFacesAjax(ajax::click);
        assertEquals("true", ajaxRequest.getText());
    }

    private void verifyStylesheets() {
        assertEquals(1, stylesheets.size(), "Everything is combined");

        var href = stylesheets.get(0).getAttribute("href");
        var matcher = COMBINED_STYLESHEET_ID.matcher(href);
        assertTrue(matcher.find(), href);

        var resources = unserializeURLSafe(matcher.group(1)).split("\\|");
        assertTrue(resources[0].endsWith(":theme.css"), resources[0]);
        assertEquals(List.of("primefaces:primeicons/primeicons.css", "primefaces:components.css"), List.of(resources).subList(1, resources.length));
    }

    private void verifySettings() {
        assertEquals(contextPath, executeScript("return PrimeFaces.settings.contextPath"));
        assertEquals("/CombinedResourceHandlerPrimeFacesIT.xhtml", executeScript("return PrimeFaces.settings.viewId"));
    }

}
