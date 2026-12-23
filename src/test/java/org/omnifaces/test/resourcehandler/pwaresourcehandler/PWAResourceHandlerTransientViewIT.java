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
package org.omnifaces.test.resourcehandler.pwaresourcehandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.util.List;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class PWAResourceHandlerTransientViewIT extends OmniFacesIT {

    @FindBy(id = "transient")
    private WebElement transientView;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(PWAResourceHandlerTransientViewIT.class);
    }

    /**
     * Referencing the manifest must not create an HTTP session. A stateless application declares its views transient precisely so that no per-user server state
     * exists, and a session created behind its back reintroduces sticky routing and replication for every request thereafter. The cookies of the browser say
     * nothing about this view, because the service worker requests the cacheable views in the background, and these may create a session.
     */
    @Test
    void verifyNoSessionIsCreatedOnTransientView() throws IOException {
        assertEquals("true", transientView.getText(), "The view is transient");

        var connection = openConnection("PWAResourceHandlerTransientViewIT.xhtml", null);
        readResponseBody(connection);
        var cookies = connection.getHeaderFields().getOrDefault("Set-Cookie", List.of());
        assertFalse(cookies.stream().anyMatch(cookie -> cookie.startsWith("JSESSIONID=")), "No session is created");
    }

}
