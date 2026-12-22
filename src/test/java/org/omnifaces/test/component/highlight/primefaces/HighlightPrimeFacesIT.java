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
package org.omnifaces.test.component.highlight.primefaces;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;

/**
 * The CSS selectors in this test do not contain the prefix of the PrimeFaces style classes, because that depends on the PrimeFaces version.
 */
public class HighlightPrimeFacesIT extends OmniFacesIT {

    private static final By KNOB = By.cssSelector("[class*='-knob']");

    @FindBy(id = "title")
    private WebElement title;

    @FindBy(id = "form:submit")
    private WebElement submit;

    @FindBy(id = "form:immediate")
    private WebElement immediate;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(HighlightPrimeFacesIT.class)
            .withPrimeFaces()
            .createDeployment();
    }

    @Test
    void autoComplete() {
        find("form:autoComplete_input").sendKeys("two");
        waitUntilTextContent("form:autoComplete_panel");
        find("form:autoComplete_input").sendKeys(Keys.ENTER);
        assertOnlyHighlighted("autoComplete");
    }

    @Test
    void chips() {
        find("form:chips_input").sendKeys("two", Keys.ENTER);
        assertOnlyHighlighted("chips");
    }

    @Test
    void editor() {
        find(By.cssSelector("[id='form:editor'] .ql-editor")).sendKeys("bar");
        assertOnlyHighlighted("editor");
    }

    @Test
    void knob() {
        var dial = find(By.cssSelector("[class*='-knob'] canvas, [class*='-knob'] svg"));
        new Actions(browser).moveToElement(dial, dial.getSize().getWidth() * 2 / 5, 0).click().perform();
        assertOnlyHighlighted(KNOB, "knob");
    }

    @Test
    void many() {
        clickLabelOfItem("many", 1);
        assertOnlyHighlighted("many");
        clickLabelOfItem("many", 1);
        assertNothingHighlighted();
    }

    @Test
    void menu() {
        selectMenuItem("two");
        assertOnlyHighlighted("menu");
        selectMenuItem("one");
        assertNothingHighlighted();
    }

    @Test
    void numberFormattedDuringLoadIsNotHighlighted() {
        assertEquals("1,234.50", find("form:number_input").getAttribute("value"));
        guardAjax(immediate::click);
        assertNothingHighlighted();
    }

    @Test
    void number() {
        find("form:number_input").sendKeys(Keys.chord(Keys.CONTROL, "a"), "5");
        assertOnlyHighlighted("number");
    }

    @Test
    void radio() {
        clickLabelOfItem("radio", 1);
        assertOnlyHighlighted("radio");
        clickLabelOfItem("radio", 0);
        assertNothingHighlighted();
    }

    @Test
    void ratingIsHighlightedWhileItHasFocus() {
        find(By.cssSelector("[id='form:rating'] > :last-child")).click();
        assertEquals("form:rating_input", browser.switchTo().activeElement().getAttribute("id"));
        assertHighlighted(By.id("form:rating"), "rating");
    }

    @Test
    void signature() {
        new Actions(browser).moveToElement(find(By.cssSelector("[id='form:signature'] canvas"))).clickAndHold().moveByOffset(20, 10).release().perform();
        assertOnlyHighlighted("signature");
    }

    @Test
    void tableFilterIsNotHighlighted() {
        var filter = find(By.cssSelector("[id='form:table'] input[name$='filter']"));
        filter.sendKeys("two");
        leaveInput();
        assertEquals("two", filter.getAttribute("value"));
        assertNothingHighlighted();
    }

    @Test
    void changedInputsAreNotHighlightedAnymoreAfterSuccessfulSubmit() {
        find("form:chips_input").sendKeys("two", Keys.ENTER);
        clickLabelOfItem("radio", 1);
        assertHighlighted(By.id("form:chips"), "chips");
        assertHighlighted(By.id("form:radio"), "radio");
        guardAjax(submit::click);
        assertNothingHighlighted();
    }

    private WebElement find(String id) {
        return find(By.id(id));
    }

    private WebElement find(By locator) {
        return browser.findElement(locator);
    }

    private void clickLabelOfItem(String id, int index) {
        find(By.cssSelector("label[for='form:" + id + ":" + index + "']")).click();
    }

    private void selectMenuItem(String label) {
        executeScript("var menu = PrimeFaces.getWidgetById('form:menu'); menu.selectValue('" + label + "'); menu.triggerChange()");
    }

    private void leaveInput() {
        title.click();
    }

    private void assertOnlyHighlighted(String id) {
        assertOnlyHighlighted(By.id("form:" + id), id);
    }

    private void assertOnlyHighlighted(By input, String id) {
        leaveInput();
        assertHighlighted(input, id);
        assertEquals(2, findHighlighted().size(), "Only " + id + " and its label");
    }

    private void assertHighlighted(By input, String id) {
        var highlighted = findHighlighted();
        assertTrue(highlighted.contains(find(input)), id);
        assertTrue(highlighted.contains(find("form:" + id + "Label")), id + " label");
    }

    private void assertNothingHighlighted() {
        leaveInput();
        assertEquals(List.of(), findHighlighted());
    }

    /**
     * The script checks the values in a timeout after each user interaction, so this first waits until all pending timeouts have run.
     */
    private List<WebElement> findHighlighted() {
        ((JavascriptExecutor) browser).executeAsyncScript("setTimeout(arguments[0])");
        return browser.findElements(By.className("changed"));
    }

}
