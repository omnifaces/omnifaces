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
package org.omnifaces.test.component.highlight;

import static java.util.Arrays.stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

public class HighlightIT extends OmniFacesIT {

    @FindBy(id = "form:input")
    private WebElement input;

    @FindBy(id = "form:ajaxInput")
    private WebElement ajaxInput;

    @FindBy(id = "form:textarea")
    private WebElement textarea;

    @FindBy(id = "form:menu")
    private WebElement menu;

    @FindBy(id = "form:checkbox")
    private WebElement checkbox;

    @FindBy(id = "form:submit")
    private WebElement submit;

    @FindBy(id = "form:submitInput")
    private WebElement submitInput;

    @FindBy(id = "form:submitAll")
    private WebElement submitAll;

    @FindBy(id = "form:immediate")
    private WebElement immediate;

    @FindBy(id = "form:load")
    private WebElement load;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return createWebArchive(HighlightIT.class);
    }

    @Test
    void changedInputIsHighlightedUntilChangedBack() {
        assertHighlighted("input", "");
        change(input, "bar");
        assertHighlighted("input", "changed");
        change(input, "foo");
        assertHighlighted("input", "");
    }

    @Test
    void changedInputStaysHighlightedWhenUpdatedByItsOwnAjaxRequest() {
        guardAjax(() -> change(ajaxInput, "bar"));
        assertHighlighted("ajaxInput", "changed");
        guardAjax(() -> change(ajaxInput, "foo"));
        assertHighlighted("ajaxInput", "");
    }

    @Test
    void changedTextareaIsHighlightedUntilChangedBack() {
        guardAjax(() -> change(textarea, "bar"));
        assertHighlighted("textarea", "changed");
        guardAjax(() -> change(textarea, "foo"));
        assertHighlighted("textarea", "");
    }

    @Test
    void changedMenuIsHighlightedUntilChangedBack() {
        guardAjax(() -> new Select(menu).selectByValue("two"));
        assertHighlighted("menu", "changed");
        guardAjax(() -> new Select(menu).selectByValue("one"));
        assertHighlighted("menu", "");
    }

    @Test
    void changedCheckboxIsHighlightedUntilChangedBack() {
        guardAjax(checkbox::click);
        assertHighlighted("checkbox", "changed");
        guardAjax(checkbox::click);
        assertHighlighted("checkbox", "");
    }

    @Test
    void changedRadioIsHighlightedUntilChangedBack() {
        guardAjax(() -> clickItem("radio", "two"));
        assertHighlighted("radio", "changed");
        guardAjax(() -> clickItem("radio", "one"));
        assertHighlighted("radio", "");
    }

    @Test
    void changedCheckboxesAreHighlightedUntilChangedBack() {
        guardAjax(() -> clickItem("checkboxes", "two"));
        assertHighlighted("checkboxes", "changed");
        guardAjax(() -> clickItem("checkboxes", "two"));
        assertHighlighted("checkboxes", "");
    }

    @Test
    void changedInputIsNotHighlightedAnymoreAfterSuccessfulSubmit() {
        change(input, "bar");
        guardAjax(submit::click);
        assertHighlighted("input", "");
        change(input, "foo");
        assertHighlighted("input", "changed");
    }

    @Test
    void onlyExecutedInputIsNotHighlightedAnymoreAfterPartialSubmit() {
        guardAjax(() -> change(ajaxInput, "bar"));
        change(input, "bar");
        guardAjax(submitInput::click);
        assertHighlighted("input", "");
        assertHighlighted("ajaxInput", "changed");
    }

    @Test
    void changedInputIsNotHighlightedAnymoreAfterSubmitOfWholeView() {
        change(input, "bar");
        guardAjax(submitAll::click);
        assertHighlighted("input", "");
    }

    @Test
    void changedInputStaysHighlightedAfterImmediateCommand() {
        change(input, "bar");
        guardAjax(immediate::click);
        assertHighlighted("input", "changed");
    }

    @Test
    void inputUpdatedWithNewValueByImmediateCommandIsNotHighlighted() {
        change(input, "bar");
        guardAjax(load::click);
        assertEquals("loaded", browser.findElement(By.id("form:ajaxInput")).getAttribute("value"));
        assertHighlighted("ajaxInput", "");
        assertHighlighted("input", "changed");
    }

    @Test
    void invalidInputIsHighlightedWithErrorClassAndOtherInputStaysChanged() {
        guardAjax(() -> change(ajaxInput, "bar"));
        change(input, "");
        guardAjax(submit::click);
        assertHighlighted("input", "changed invalid");
        assertHighlighted("ajaxInput", "changed");
    }

    @Test
    void labelIsNotHighlightedAnymoreWhenOnlyItsInvalidInputIsUpdated() {
        open("HighlightITStyleClass.xhtml");
        change(input, "");
        guardAjax(submit::click);
        assertHighlighted("input", "legacy");
        guardAjax(load::click);
        assertHighlighted("input", "");
    }

    @Test
    void styleClassIsUsedWhenErrorClassIsAbsent() {
        open("HighlightITStyleClass.xhtml");
        change(input, "");
        guardAjax(submit::click);
        assertHighlighted("input", "legacy");
    }

    private static void change(WebElement input, String value) {
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE + value + Keys.TAB);
    }

    private void clickItem(String id, String value) {
        browser.findElement(By.cssSelector("input[name='form:" + id + "'][value='" + value + "']")).click();
    }

    private void assertHighlighted(String id, String expectedClasses) {
        assertEquals(expectedClasses, getHighlightClasses(By.id("form:" + id)), id);
        assertEquals(expectedClasses, getHighlightClasses(By.id("form:" + id + "Label")), id + " label");
    }

    private String getHighlightClasses(By locator) {
        var classes = browser.findElement(locator).getAttribute("class").split("\\s+");
        return String.join(" ", stream(classes).filter(c -> c.matches("changed|invalid|legacy")).sorted().toList());
    }

}
