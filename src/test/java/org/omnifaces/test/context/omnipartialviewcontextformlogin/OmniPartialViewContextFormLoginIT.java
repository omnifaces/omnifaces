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
package org.omnifaces.test.context.omnipartialviewcontextformlogin;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.OmniFacesIT.WebXml.withFormLogin;

import java.io.IOException;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.omnifaces.test.OmniFacesIT;

/**
 * Verifies that an ajax request on a secured page which got forwarded to the form login page is redirected to the originally requested page.
 */
@DisabledIfSystemProperty(
    named = "profile.id", matches = "(liberty|quarkus)-.*", disabledReason = "Liberty and Quarkus redirect to the login page instead of forwarding"
)
public class OmniPartialViewContextFormLoginIT extends OmniFacesIT {

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(OmniPartialViewContextFormLoginIT.class)
            .withWebXml(withFormLogin)
            .createDeployment();
    }

    @Test
    void ajaxRequestIsRedirectedToOriginallyRequestedPage() throws IOException {
        assertRedirectedToSecuredPage(baseURL + "secured/page.xhtml");
    }

    @Test
    void ajaxRequestStaysOnSameHostWhenRequestURIStartsWithTwoSlashes() throws IOException {
        assertRedirectedToSecuredPage(getURLWithTwoLeadingSlashes("secured/page.xhtml"));
    }

    private void assertRedirectedToSecuredPage(String url) throws IOException {
        var connection = openConnection(url, null);
        connection.setRequestProperty("Faces-Request", "partial/ajax");
        var body = readResponseBody(connection);
        assertTrue(body.contains("<redirect url=\"" + contextPath + "/secured/page.xhtml\">"), body);
    }

}
