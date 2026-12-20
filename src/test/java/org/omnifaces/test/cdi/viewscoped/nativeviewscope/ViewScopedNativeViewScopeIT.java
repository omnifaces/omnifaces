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
package org.omnifaces.test.cdi.viewscoped.nativeviewscope;

import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URLEncoder;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * The unload of a view with an OmniFaces view scoped bean removes the view state of that view. The native view scope of the Faces implementation must be
 * destroyed along with it, at the latest when the next view is created. The unload of the browser itself is disabled, so that only the unload request sent by
 * the test can destroy the view scope.
 */
public class ViewScopedNativeViewScopeIT extends OmniFacesIT {

    @FindBy(id = "nativeBean")
    private WebElement nativeBean;

    @FindBy(id = "destroyedNativeBeans")
    private WebElement destroyedNativeBeans;

    @FindBy(id = "form")
    private WebElement form;

    @FindBy(css = "#form > [name='jakarta.faces.ViewState']")
    private WebElement viewState;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(ViewScopedNativeViewScopeIT.class);
    }

    @Test
    void unloadMustDestroyNativeViewScope() throws IOException {
        var nativeBeanId = nativeBean.getText();
        assertFalse(destroyedNativeBeans.getText().contains(nativeBeanId), "native bean destroyed before unload");

        executeScript("OmniFaces.Unload.disable()");
        var action = form.getAttribute("action");
        var unload = post(
            action + (action.contains("?") ? "&" : "?") + "omnifaces.event=unload", "omnifaces.event=unload&id=" + getViewScopeId()
                + "&jakarta.faces.ViewState=" + URLEncoder.encode(viewState.getAttribute("value"), UTF_8.name()),
            getCookies()
        );
        assertEquals(HTTP_NO_CONTENT, unload.getResponseCode(), "unload response status");

        refresh();
        assertTrue(destroyedNativeBeans.getText().contains(nativeBeanId), "native bean destroyed after unload and new view");
    }

}
