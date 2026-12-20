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
package org.omnifaces.test.component.qrcode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.openqa.selenium.OutputType.BYTES;

import java.io.ByteArrayInputStream;

import javax.imageio.ImageIO;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.ResultMetadataType;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

public class QrCodeIT extends OmniFacesIT {

    @FindBy(id = "literal")
    private WebElement literal;

    @FindBy(id = "uri")
    private WebElement uri;

    @FindBy(id = "form:ajax")
    private WebElement ajax;

    @FindBy(id = "form:setFirst")
    private WebElement setFirst;

    @FindBy(id = "form:setSecond")
    private WebElement setSecond;

    @FindBy(id = "form:clear")
    private WebElement clear;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(QrCodeIT.class);
    }

    @Test
    void literalAttributes() throws Exception {
        var result = scan(literal);
        assertEquals("https://example.com/?a=b&c=d", result.getText());
        assertEquals("H", result.getResultMetadata().get(ResultMetadataType.ERROR_CORRECTION_LEVEL));
        assertEquals("img", literal.getAttribute("role"));
        assertEquals("Link to \"example\"", literal.getAttribute("aria-label"));
        assertEquals("code", literal.getAttribute("class"));
        assertEquals("width: 300px; height: 300px;", literal.getAttribute("style"));
        assertEquals(300, literal.getSize().getWidth());
    }

    @Test
    void passthroughAttributesAreOnlyOnTheSvgElement() {
        assertEquals("test", literal.getAttribute("data-test"));
        assertTrue(literal.findElements(By.cssSelector("[data-test]")).isEmpty());
    }

    @Test
    void expressionAttributes() throws Exception {
        var result = scan(uri);
        assertEquals("https://example.com/uri", result.getText());
        assertEquals("Q", result.getResultMetadata().get(ResultMetadataType.ERROR_CORRECTION_LEVEL));
        assertEquals("true", uri.getAttribute("aria-hidden"));
        assertNull(uri.getAttribute("role"));
    }

    @Test
    void ajaxUpdateOfOnlyTheComponentSetsReplacesAndClearsTheQrCode() throws Exception {
        assertCleared();

        guardAjax(setFirst::click);
        var first = scan(ajax);
        assertEquals("first", first.getText());
        assertEquals("M", first.getResultMetadata().get(ResultMetadataType.ERROR_CORRECTION_LEVEL));

        guardAjax(setSecond::click);
        assertEquals("second", scan(ajax).getText());

        guardAjax(clear::click);
        assertCleared();
    }

    private void assertCleared() {
        assertEquals("svg", ajax.getTagName());
        assertTrue(ajax.findElements(By.cssSelector("*")).isEmpty());
        assertEquals(0, ajax.getSize().getWidth());
    }

    private static Result scan(WebElement element) throws Exception {
        var image = ImageIO.read(new ByteArrayInputStream(element.getScreenshotAs(BYTES)));
        var width = image.getWidth();
        var height = image.getHeight();
        var source = new RGBLuminanceSource(width, height, image.getRGB(0, 0, width, height, null, 0, width));
        return new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(source)));
    }

}
