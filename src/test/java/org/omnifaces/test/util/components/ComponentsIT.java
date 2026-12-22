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
package org.omnifaces.test.util.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ComponentsIT extends OmniFacesIT {

    @FindBy(id = "form:commandButtonAction")
    private WebElement commandButtonAction;

    @FindBy(id = "form:commandButtonActionListener")
    private WebElement commandButtonActionListener;

    @FindBy(id = "form:commandButtonAjaxListener")
    private WebElement commandButtonAjaxListener;

    @FindBy(id = "form:selectOneRadioAjaxListener:1")
    private WebElement selectOneRadioAjaxListener;

    @FindBy(id = "form:selectManyCheckboxAjaxListener:1")
    private WebElement selectManyCheckboxAjaxListener;

    @FindBy(id = "form:table:1:selectOneRadioAjaxListener:1")
    private WebElement selectOneRadioInTableAjaxListener;

    @FindBy(id = "form:primeFacesCommandButtonAction")
    private WebElement primeFacesCommandButtonAction;

    @FindBy(id = "form:primeFacesCommandButtonActionListener")
    private WebElement primeFacesCommandButtonActionListener;

    @FindBy(id = "form:addScriptResource")
    private WebElement addScriptResource;

    @FindBy(id = "form:buildView")
    private WebElement buildView;

    @FindBy(id = "form:submit")
    private WebElement submit;

    @FindBy(id = "expressions")
    private WebElement expressions;

    @FindBy(id = "buildViewResources")
    private WebElement buildViewResources;

    @FindBy(id = "currentViewResources")
    private WebElement currentViewResources;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(ComponentsIT.class)
            .withPrimeFaces()
            .createDeployment();
    }

    @Test
    void testCommandButtonAction() {
        guardAjax(commandButtonAction::click);
        assertEquals("[#{componentsITBean.submit}]", expressions.getText());
    }

    @Test
    void testCommandButtonActionListener() {
        guardAjax(commandButtonActionListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    void testCommandButtonAjaxListener() {
        guardAjax(commandButtonAjaxListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    void testSelectOneRadioAjaxListener() {
        guardAjax(selectOneRadioAjaxListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    void testSelectManyCheckboxAjaxListener() {
        guardAjax(selectManyCheckboxAjaxListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    void testSelectOneRadioInTableAjaxListener() {
        guardAjax(selectOneRadioInTableAjaxListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    void testPrimeFacesCommandButtonAction() {
        guardPrimeFacesAjax(primeFacesCommandButtonAction::click);
        assertEquals("[#{componentsITBean.submit}]", expressions.getText());
    }

    @Test
    void testPrimeFacesCommandButtonActionListener() {
        guardPrimeFacesAjax(primeFacesCommandButtonActionListener::click);
        assertEquals("[#{componentsITBean.submit()}]", expressions.getText());
    }

    @Test
    @DisabledIfSystemProperty(
        named = "arquillian.browser", matches = "firefox", disabledReason = "asserts network responses captured via Chrome DevTools Protocol, which is not available under Firefox"
    )
    void testAddScriptResource() {
        assertFalse((Boolean) executeScript("return !!window.OmniFaces"), "window.OmniFaces should NOT be available: " + consoleErrors);

        guardAjax(addScriptResource::click);
        assertTrue((Boolean) executeScript("return !!window.OmniFaces"), "window.OmniFaces should be available: " + consoleErrors);
        assertFalse(
            networkResponses.keySet().stream().anyMatch(url -> url.contains("omnifaces.js")),
            "omnifaces.js should NOT be loaded via script: " + networkResponses.keySet()
        );
        var responseBody = networkResponses.entrySet().stream().filter(response -> response.getKey().contains("ComponentsIT.xhtml")).findFirst().get()
            .getValue();
        assertTrue(responseBody.contains("var OmniFaces=(()=>"), "response body should contain omnifaces.js script: " + responseBody);

        guardAjax(addScriptResource::click);
        assertFalse(
            networkResponses.keySet().stream().anyMatch(url -> url.contains("omnifaces.js")),
            "omnifaces.js should NOT be loaded via script: " + networkResponses.keySet()
        );
        assertTrue((Boolean) executeScript("return !!window.OmniFaces"), "window.OmniFaces should still be available: " + consoleErrors);
        responseBody = networkResponses.entrySet().stream().filter(response -> response.getKey().contains("ComponentsIT.xhtml")).findFirst().get().getValue();
        assertFalse(responseBody.contains("var OmniFaces=(()=>"), "response body should NOT contain omnifaces.js script: " + responseBody);

        guardAjax(addScriptResource::click);
        assertFalse(
            networkResponses.keySet().stream().anyMatch(url -> url.contains("omnifaces.js")),
            "omnifaces.js should NOT be loaded via script: " + networkResponses.keySet()
        );
        assertTrue((Boolean) executeScript("return !!window.OmniFaces"), "window.OmniFaces should still be available: " + consoleErrors);
        responseBody = networkResponses.entrySet().stream().filter(response -> response.getKey().contains("ComponentsIT.xhtml")).findFirst().get().getValue();
        assertFalse(responseBody.contains("var OmniFaces=(()=>"), "response body should NOT contain omnifaces.js script: " + responseBody);
    }

    /**
     * A view built during a postback must get the resource dependencies of its components, also when the current view has the same ones.
     */
    @Test
    void testBuildViewResourceDependencies() {
        guardAjax(buildView::click);
        assertPrimeFacesResources(buildViewResources.getText());
    }

    /**
     * A component created for the current view after building another view must get its resource dependencies, also when the other view has the same ones.
     */
    @Test
    void testCurrentViewResourceDependenciesAfterBuildView() {
        guardAjax(buildView::click);
        assertResource(buildViewResources.getText(), "inputmask.js");
        assertResource(currentViewResources.getText(), "inputmask.js");
    }

    /**
     * A view rebuilt by <code>&lt;o:enableRestorableView&gt;</code> must have the same resource dependencies as the expired one.
     */
    @Test
    void testRestorableViewResourceDependencies() {
        open("ComponentsITRestorableView.xhtml");
        assertPrimeFacesResources(browser.getPageSource());
        browser.manage().deleteAllCookies();
        guardHttp(submit::click);
        assertPrimeFacesResources(browser.getPageSource());
    }

    private static void assertPrimeFacesResources(String resources) {
        assertResource(resources, "components.css");
        assertResource(resources, "core.js");
    }

    private static void assertResource(String resources, String name) {
        assertTrue(resources.contains(name), name + " is present in " + resources);
    }

}
