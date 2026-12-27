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
package org.omnifaces.test.component.graphicimage;

import static jakarta.servlet.http.HttpServletResponse.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class GraphicImageIT extends OmniFacesIT {

    @FindBy(id = "image")
    private WebElement image;

    @FindBy(id = "streamedImage")
    private WebElement streamedImage;

    @FindBy(id = "streamedImageWithType")
    private WebElement streamedImageWithType;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(GraphicImageIT.class);
    }

    @Test
    void testLazyImage() {
        open("GraphicImageIT.xhtml");
        assertEquals("true", image.getAttribute("data-lazy"));
        assertEquals(contextPath + "/jakarta.faces.resource/logo.png.xhtml", stripHostAndJsessionid(image.getAttribute("data-src")));
        assertEquals("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg'/%3E", image.getAttribute("src"));

        scrollIntoView(image);
        waitUntilAttributeAbsent(image, "data-lazy");
        assertEquals(null, image.getAttribute("data-src"));
        assertEquals(contextPath + "/jakarta.faces.resource/logo.png.xhtml", stripHostAndJsessionid(image.getAttribute("src")));
    }

    @Test
    void testStreamedImageIsRendered() {
        open("GraphicImageIT.xhtml");
        assertTrue(isRendered(streamedImage), "without type");
        assertTrue(isRendered(streamedImageWithType), "with type");
    }

    /**
     * The bytes may come from an upload, so the browser may neither sniff them as HTML nor run scripts in them when the image URL is opened as a page.
     */
    @Test
    void testStreamedImageCannotRunScriptsWhenOpenedAsPage() throws IOException {
        for (var extension : new String[] { "", ".png", ".svg" }) {
            var connection = openConnection(getStreamedImagePath(extension), null);
            assertEquals(SC_OK, connection.getResponseCode(), extension);
            assertEquals("nosniff", connection.getHeaderField("X-Content-Type-Options"), extension);
            assertEquals("sandbox", connection.getHeaderField("Content-Security-Policy"), extension);
        }
    }

    /**
     * The extension in the URL determines the content type and is under control of the client.
     */
    @Test
    void testStreamedImageIsNotServedAsNonImageType() throws IOException {
        for (var extension : new String[] { ".html", ".js", ".xml" }) {
            assertNotEquals(SC_OK, openConnection(getStreamedImagePath(extension), null).getResponseCode(), extension);
        }
    }

    private boolean isRendered(WebElement streamedImage) {
        return executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0", streamedImage);
    }

    private static String getStreamedImagePath(String extension) {
        return "jakarta.faces.resource/GraphicImageITBean_getLogo" + extension + ".xhtml?ln=omnifaces.graphic&v=0";
    }

}
