///
/// Copyright OmniFaces
///
/// Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
/// the License. You may obtain a copy of the License at
///
///     https://www.apache.org/licenses/LICENSE-2.0
///
/// Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
/// an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
/// specific language governing permissions and limitations under the License.
///

/**
 * Tests for the OmniFaces.Highlight namespace.
 */

import { loadOmniFacesJs } from "../test-setup";

beforeAll(() => loadOmniFacesJs());

const highlight = () => OmniFaces.Highlight as Record<string, any>;

describe("OmniFaces.Highlight constants", () => {
    test("DATA_HIGHLIGHT_CLASS is 'data-omnifaces-highlight-class'", () => {
        expect(highlight().DATA_HIGHLIGHT_CLASS).toBe("data-omnifaces-highlight-class");
    });

    test("DATA_HIGHLIGHT_LABEL is 'data-omnifaces-highlight-label'", () => {
        expect(highlight().DATA_HIGHLIGHT_LABEL).toBe("data-omnifaces-highlight-label");
    });
});

describe("OmniFaces.Highlight.highlightErrors", () => {

    let input: HTMLInputElement;
    let label: HTMLLabelElement;

    beforeEach(() => {
        input = document.createElement("input");
        input.id = "myInput";
        input.type = "text";
        document.body.appendChild(input);

        label = document.createElement("label");
        label.htmlFor = "myInput";
        document.body.appendChild(label);
    });

    afterEach(() => {
        input?.remove();
        label?.remove();
    });

    test("adds styleClass to input element", () => {
        highlight().highlightErrors(["myInput"], "error", false);
        expect(input.classList.contains("error")).toBe(true);
    });

    test("sets DATA_HIGHLIGHT_CLASS attribute on input", () => {
        highlight().highlightErrors(["myInput"], "error", false);
        expect(input.getAttribute("data-omnifaces-highlight-class")).toBe("error");
    });

    test("adds styleClass to associated label", () => {
        highlight().highlightErrors(["myInput"], "error", false);
        expect(label.classList.contains("error")).toBe(true);
    });

    test("sets DATA_HIGHLIGHT_LABEL attribute when label exists", () => {
        highlight().highlightErrors(["myInput"], "error", false);
        expect(input.getAttribute("data-omnifaces-highlight-label")).toBe("true");
    });

    test("focuses first element when doFocus is true", () => {
        const focusSpy = jest.spyOn(input, "focus");
        highlight().highlightErrors(["myInput"], "error", true);
        expect(focusSpy).toHaveBeenCalledTimes(1);
    });

    test("focuses only the first element when multiple clientIds", () => {
        const input2 = document.createElement("input");
        input2.id = "myInput2";
        input2.type = "text";
        document.body.appendChild(input2);

        const focusSpy1 = jest.spyOn(input, "focus");
        const focusSpy2 = jest.spyOn(input2, "focus");

        highlight().highlightErrors(["myInput", "myInput2"], "error", true);

        expect(focusSpy1).toHaveBeenCalledTimes(1);
        expect(focusSpy2).not.toHaveBeenCalled();
        input2.remove();
    });

    test("does not focus when doFocus is false", () => {
        const focusSpy = jest.spyOn(input, "focus");
        highlight().highlightErrors(["myInput"], "error", false);
        expect(focusSpy).not.toHaveBeenCalled();
    });

    test("skips non-existing clientIds", () => {
        expect(() => highlight().highlightErrors(["nonExistent", "myInput"], "error", false)).not.toThrow();
        expect(input.classList.contains("error")).toBe(true);
    });

    test("handles empty clientIds array", () => {
        expect(() => highlight().highlightErrors([], "error", false)).not.toThrow();
    });

    test("applies to multiple inputs", () => {
        const input2 = document.createElement("input");
        input2.id = "myInput2";
        input2.type = "text";
        document.body.appendChild(input2);

        highlight().highlightErrors(["myInput", "myInput2"], "error", false);

        expect(input.classList.contains("error")).toBe(true);
        expect(input2.classList.contains("error")).toBe(true);
        input2.remove();
    });

    test("finds element by name when not found by id", () => {
        const namedInput = document.createElement("input");
        namedInput.setAttribute("name", "namedField");
        namedInput.type = "text";
        document.body.appendChild(namedInput);

        highlight().highlightErrors(["namedField"], "error", false);
        expect(namedInput.classList.contains("error")).toBe(true);
        namedInput.remove();
    });

    test("does not add styleClass to label when no label exists for input", () => {
        label.remove();
        const orphanInput = document.createElement("input");
        orphanInput.id = "orphan";
        orphanInput.type = "text";
        document.body.appendChild(orphanInput);

        highlight().highlightErrors(["orphan"], "error", false);
        expect(orphanInput.classList.contains("error")).toBe(true);
        expect(orphanInput.hasAttribute("data-omnifaces-highlight-label")).toBe(false);
        orphanInput.remove();
    });
});

describe("OmniFaces.Highlight.highlightErrors with multiple classes and updated inputs", () => {

    const input = () => document.getElementById("i") as HTMLInputElement;
    const label = () => document.getElementById("l") as HTMLLabelElement;

    beforeEach(() => document.body.innerHTML = `<label id="l" for="i" class="x">x</label><input id="i" name="i" class="x">`);
    afterEach(() => document.body.innerHTML = "");

    test("adds and removes multiple space separated classes", () => {
        highlight().highlightErrors(["i"], " a  b ", false);
        expect([input().className, label().className]).toEqual(["x a b", "x a b"]);
        input().dispatchEvent(new Event("click"));
        expect([input().className, label().className]).toEqual(["x", "x"]);
    });

    test("keeps class on shared label until none of its inputs is highlighted", () => {
        document.body.innerHTML = `<label id="l">x</label><input id="i" aria-labelledby="l"><input id="j" aria-labelledby="l">`;
        highlight().highlightErrors(["i", "j"], "error", false);
        input().dispatchEvent(new Event("click"));
        expect(label().className).toBe("error");
        document.getElementById("j")!.dispatchEvent(new Event("click"));
        expect(label().className).toBe("");
    });

    test("removes class from label when its input is replaced and no longer invalid", () => {
        highlight().highlightErrors(["i"], "error", false);
        input().outerHTML = `<input id="i" name="i">`;
        highlight().highlightErrors([], "error", false);
        expect(label().className).toBe("x");
    });

    test("keeps class on label when its input is replaced and still invalid", () => {
        highlight().highlightErrors(["i"], "error", false);
        input().outerHTML = `<input id="i" name="i">`;
        highlight().highlightErrors(["i"], "error", false);
        expect(label().className).toBe("x error");
    });
});

describe("OmniFaces.Highlight: remove highlight on click/input", () => {

    let input: HTMLInputElement;
    let label: HTMLLabelElement;

    beforeEach(() => {
        input = document.createElement("input");
        input.id = "clickInput";
        input.type = "text";
        document.body.appendChild(input);

        label = document.createElement("label");
        label.htmlFor = "clickInput";
        document.body.appendChild(label);
    });

    afterEach(() => {
        input?.remove();
        label?.remove();
    });

    test("removes styleClass from input on click", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        expect(input.classList.contains("error")).toBe(true);

        input.dispatchEvent(new Event("click"));
        expect(input.classList.contains("error")).toBe(false);
    });

    test("removes styleClass from input on input event", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        input.dispatchEvent(new Event("input"));
        expect(input.classList.contains("error")).toBe(false);
    });

    test("removes styleClass from associated label on click", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        expect(label.classList.contains("error")).toBe(true);

        input.dispatchEvent(new Event("click"));
        expect(label.classList.contains("error")).toBe(false);
    });

    test("removes DATA_HIGHLIGHT_CLASS attribute on click", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        input.dispatchEvent(new Event("click"));
        expect(input.hasAttribute("data-omnifaces-highlight-class")).toBe(false);
    });

    test("removes DATA_HIGHLIGHT_LABEL attribute on click", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        input.dispatchEvent(new Event("click"));
        expect(input.hasAttribute("data-omnifaces-highlight-label")).toBe(false);
    });

    test("click listener is removed after first trigger", () => {
        highlight().highlightErrors(["clickInput"], "error", false);
        input.dispatchEvent(new Event("click"));
        // Re-apply manually
        input.classList.add("error");
        input.dispatchEvent(new Event("click"));
        // Should still have the class because listener was removed
        expect(input.classList.contains("error")).toBe(true);
    });
});

describe("OmniFaces.Highlight.highlightChanges", () => {

    const PRIMEFACES_PREFIXES = ["ui", "p"];

    const byId = (id: string) => document.getElementById(id) as HTMLInputElement;
    const isChanged = (id: string) => byId(id).classList.contains("changed");

    function change(id: string, value: string) {
        byId(id).value = value;
        byId(id).dispatchEvent(new Event("change", { bubbles: true }));
    }

    function check(id: string, checked: boolean) {
        byId(id).checked = checked;
        byId(id).dispatchEvent(new Event("change", { bubbles: true }));
    }

    function render(html: string) {
        document.body.innerHTML = html;
        highlight().highlightChanges("changed", [document.forms[0].id]);
    }

    afterEach(() => document.body.innerHTML = "");

    test("adds class to input and label when value is changed", () => {
        render(`<form id="f"><label id="l" for="f:i">x</label><input id="f:i" name="f:i" value="foo"></form>`);
        expect(isChanged("f:i")).toBe(false);
        change("f:i", "bar");
        expect(isChanged("f:i")).toBe(true);
        expect(isChanged("l")).toBe(true);
    });

    test("removes class from input and label when value is changed back", () => {
        render(`<form id="f"><label id="l" for="f:i">x</label><input id="f:i" name="f:i" value="foo"></form>`);
        change("f:i", "bar");
        change("f:i", "foo");
        expect(isChanged("f:i")).toBe(false);
        expect(isChanged("l")).toBe(false);
    });

    test("retains initial value when input is replaced without submit", () => {
        render(`<form id="f"><input id="f:i" name="f:i" value="foo"></form>`);
        change("f:i", "bar");
        byId("f:i").outerHTML = `<input id="f:i" name="f:i" value="bar">`;
        highlight().highlightChanges("changed", null);
        expect(isChanged("f:i")).toBe(true);
        change("f:i", "foo");
        expect(isChanged("f:i")).toBe(false);
    });

    test("renews initial value of replaced inputs only when nothing is submitted", () => {
        render(`<form id="f"><input id="i" name="i" value="record1"><input id="o" name="o" value="foo"></form>`);
        change("o", "bar");
        byId("i").outerHTML = `<input id="i" name="i" value="record2">`;
        highlight().highlightChanges("changed", []);
        expect([isChanged("i"), isChanged("o")]).toEqual([false, true]);
    });

    test("renews initial value of input which is updated in place by Mojarra", () => {
        render(`<form id="f"><input id="i" name="i" value="record1"></form>`);
        byId("i").value = "record2";
        Object.keys(byId("i").dataset).forEach(key => delete byId("i").dataset[key]);
        highlight().highlightChanges("changed", []);
        expect(isChanged("i")).toBe(false);
    });

    test("renews initial value of radio buttons when only one of them is updated or submitted", () => {
        const radio2 = `<input type="radio" id="r2" name="r" value="2">`;
        render(`<form id="f"><input type="radio" id="r1" name="r" value="1" checked>${radio2}</form>`);
        byId("r2").outerHTML = radio2.replace(">", " checked>");
        highlight().highlightChanges("changed", []);
        expect(document.querySelector(".changed")).toBeNull();
        check("r1", true);
        expect(document.querySelector(".changed")).not.toBeNull();
        highlight().highlightChanges("changed", ["r2"]);
        expect(document.querySelector(".changed")).toBeNull();
    });

    test("renews initial value of submitted inputs only", () => {
        render(`<form id="f"><div id="f:p"><input id="f:p:i" name="f:p:i" value="foo"></div><input id="f:o" name="f:o" value="foo"></form>`);
        change("f:p:i", "bar");
        change("f:o", "bar");
        highlight().highlightChanges("changed", ["f:p"]);
        expect(isChanged("f:p:i")).toBe(false);
        expect(isChanged("f:o")).toBe(true);
        change("f:p:i", "foo");
        expect(isChanged("f:p:i")).toBe(true);
    });

    test("renews initial value of replaced input after submit of another form", () => {
        render(`<form id="f"></form><form id="dialog"><input id="dialog:i" name="dialog:i" value="record1"></form>`);
        byId("dialog:i").outerHTML = `<input id="dialog:i" name="dialog:i" value="record2">`;
        highlight().highlightChanges("changed", ["f"]);
        expect(isChanged("dialog:i")).toBe(false);
    });

    test("supports checkbox, textarea and select", () => {
        render(`<form id="f"><input type="checkbox" id="c" name="c"><textarea id="t" name="t">foo</textarea>
            <select id="s" name="s"><option value="1" selected>1</option><option value="2">2</option></select></form>`);
        check("c", true);
        change("t", "bar");
        change("s", "2");
        expect([isChanged("c"), isChanged("t"), isChanged("s")]).toEqual([true, true, true]);
        check("c", false);
        change("t", "foo");
        change("s", "1");
        expect([isChanged("c"), isChanged("t"), isChanged("s")]).toEqual([false, false, false]);
    });

    test("adds class to container of radio buttons", () => {
        render(`<form id="f"><table id="r"><tr><td><input type="radio" id="r:0" name="r" value="0" checked>
            <input type="radio" id="r:1" name="r" value="1"></td></tr></table></form>`);
        check("r:1", true);
        expect(isChanged("r")).toBe(true);
        check("r:0", true);
        expect(isChanged("r")).toBe(false);
    });

    test("adds class to label of radio buttons but not to labels of its options", () => {
        render(`<form id="f"><label id="l">x</label><div id="r" role="radiogroup" aria-labelledby="l"><input type="radio" id="r:0" name="r" value="0" checked>
            <label id="l0" for="r:0">0</label><input type="radio" id="r:1" name="r" value="1"><label id="l1" for="r:1">1</label></div></form>`);
        check("r:1", true);
        expect([isChanged("r"), isChanged("l"), isChanged("l0"), isChanged("l1")]).toEqual([true, true, false, false]);
    });

    test.each(PRIMEFACES_PREFIXES)("adds class to PrimeFaces widget and label of its input (%s)", prefix => {
        render(`<form id="f"><label id="l" for="w_input">x</label><div id="w" class="${prefix}-inputnumber"><input id="w_input" name="w_input" value="foo"></div></form>`);
        change("w_input", "bar");
        expect([isChanged("w"), isChanged("w_input"), isChanged("l")]).toEqual([true, false, true]);
    });

    test("adds class to label which refers to another element of PrimeFaces widget", () => {
        render(`<form id="f"><label id="l" for="w_label">x</label><div id="w" class="ui-widget"><span id="w_label"></span><select id="w_input" name="w_input">
            <option value="1" selected>1</option><option value="2">2</option></select></div></form>`);
        change("w_input", "2");
        expect([isChanged("w"), isChanged("l")]).toEqual([true, true]);
    });

    test("detects changed hidden input", () => {
        render(`<form id="f"><input type="hidden" id="h" name="h" value="foo"></form>`);
        change("h", "bar");
        expect(isChanged("h")).toBe(true);
    });

    test("removes class from label when only the input is replaced after submit", () => {
        render(`<form id="f"><label id="l" for="f:i">x</label><input id="f:i" name="f:i" value="foo"></form>`);
        change("f:i", "bar");
        byId("f:i").outerHTML = `<input id="f:i" name="f:i" value="bar">`;
        highlight().highlightChanges("changed", ["f"]);
        expect(isChanged("l")).toBe(false);
    });

    test("renews initial value of inputs in submitted naming container without element", () => {
        render(`<form id="f"><input id="f:cc:i" name="f:cc:i" value="foo"><input id="f:cc2" name="f:cc2" value="foo"></form>`);
        change("f:cc:i", "bar");
        change("f:cc2", "bar");
        highlight().highlightChanges("changed", ["f:cc"]);
        expect([isChanged("f:cc:i"), isChanged("f:cc2")]).toEqual([false, true]);
    });

    test("replaces previous class when changed class differs", () => {
        render(`<form id="f"><input id="i" name="i" value="foo"></form>`);
        change("i", "bar");
        highlight().highlightChanges("other", null);
        expect(byId("i").className).toBe("other");
        highlight().highlightChanges("changed", null);
        expect(byId("i").className).toBe("changed");
    });

    test("adds and removes multiple space separated classes", () => {
        render(`<form id="f"><input id="i" name="i" value="foo"></form>`);
        highlight().highlightChanges("a b", null);
        change("i", "bar");
        expect(byId("i").className).toBe("a b");
        change("i", "foo");
        expect(byId("i").className).toBe("");
        highlight().highlightChanges("changed", null);
    });

    describe("without change event", () => {

        beforeEach(() => jest.useFakeTimers());
        afterEach(() => jest.useRealTimers());

        function interact(event: string) {
            document.body.dispatchEvent(new Event(event, { bubbles: true }));
            jest.runAllTimers();
        }

        test.each(["click", "keyup", "pointerup", "focusout"])("detects changed PrimeFaces widget after %s", event => {
            render(`<form id="f"><label id="l" for="w_input">x</label><div id="w" class="ui-widget"><input id="w_input" name="w_input">
                <select id="w_hinput" name="w_hinput" multiple><option value="1" selected>1</option></select></div></form>`);
            byId("w_hinput").insertAdjacentHTML("beforeend", `<option value="2" selected>2</option>`);
            interact(event);
            expect([isChanged("w"), isChanged("w_hinput"), isChanged("l")]).toEqual([true, false, true]);
            byId("w_hinput").lastElementChild!.remove();
            interact(event);
            expect([isChanged("w"), isChanged("l")]).toEqual([false, false]);
        });

        test("does not touch text field which is being edited", () => {
            render(`<form id="f"><input id="i" name="i" value="foo"></form>`);
            byId("i").focus();
            byId("i").value = "bar";
            interact("keyup");
            expect(isChanged("i")).toBe(false);
            byId("i").blur();
            interact("focusout");
            expect(isChanged("i")).toBe(true);
        });

        test("detects changed readonly input which has focus", () => {
            render(`<form id="f"><input id="i" name="i" value="0" readonly></form>`);
            byId("i").focus();
            byId("i").value = "1";
            interact("click");
            expect(isChanged("i")).toBe(true);
        });

        test("detects changed range input which has focus", () => {
            render(`<form id="f"><input type="range" id="i" name="i" value="2" min="0" max="5"></form>`);
            byId("i").focus();
            byId("i").value = "4";
            interact("click");
            expect(isChanged("i")).toBe(true);
        });
    });

    test("adds class to input and not to surrounding panel with similar ID", () => {
        render(`<form id="f"><div id="price" class="p-3"><input id="price_value" name="price_value" value="1"></div></form>`);
        change("price_value", "2");
        expect([isChanged("price"), isChanged("price_value")]).toEqual([false, true]);
    });

    test.each(PRIMEFACES_PREFIXES)("adds class to PrimeFaces knob and its label (%s)", prefix => {
        render(`<form id="f"><label id="l" for="k">x</label><div class="${prefix}-knob"><input id="k" name="k" value="1" disabled></div>
            <input type="hidden" id="k_hidden" name="k_hidden" value="1"></form>`);
        byId("k").value = byId("k_hidden").value = "2";
        highlight().highlightChanges("changed", null);
        expect(Array.from(document.querySelectorAll(".changed")).map(element => element.className)).toEqual(["changed", `${prefix}-knob changed`]);
    });

    test.each(["w_hidden", "w_countryCode", "w:1"])("adds class to PrimeFaces 17 widget and label when field %s is changed", name => {
        render(`<form id="f"><label id="l" for="w_0">x</label><div id="w" class="p-widget"><input id="w_0"><input id="${name}" name="${name}" value="1"></div></form>`);
        change(name, "2");
        expect([isChanged("w"), isChanged(name), isChanged("l")]).toEqual([true, false, true]);
    });

    test("adds class to new label when label of changed input is replaced by a script", () => {
        render(`<form id="f"><label id="l" for="i">x</label><input id="i" name="i" value="1"></form>`);
        change("i", "2");
        byId("l").outerHTML = `<label id="l" for="i">y</label>`;
        change("i", "3");
        expect(isChanged("l")).toBe(true);
    });

    test("adds class to label to which an element inside PrimeFaces widget refers", () => {
        render(`<form id="f"><label id="l">x</label><div id="w" class="p-texteditor"><span id="s" aria-labelledby="t"></span><span id="t"></span>
            <div aria-labelledby="l"></div><input type="hidden" id="w_input" name="w_input" value="1"></div></form>`);
        change("w_input", "2");
        expect([isChanged("w"), isChanged("l"), isChanged("t")]).toEqual([true, true, false]);
    });

    test("adds class to PrimeFaces pick list when item is moved from source to target", () => {
        render(`<form id="f"><label id="l" for="w">x</label><div id="w" class="ui-picklist"><select id="w_source" name="w_source" multiple>
            <option value="1" selected>1</option></select><select id="w_target" name="w_target" multiple></select></div></form>`);
        byId("w_target").append(byId("w_source").firstElementChild!);
        change("w_target", "1");
        expect(Array.from(document.querySelectorAll(".changed")).map(element => element.id)).toEqual(["l", "w"]);
    });

    test("adds class to editable PrimeFaces menu and its label", () => {
        render(`<form id="f"><label id="l" for="w_focus">x</label><div id="w" class="ui-selectonemenu"><input id="w_focus">
            <input id="w_editableInput" name="w_editableInput" value="foo"></div></form>`);
        change("w_editableInput", "bar");
        expect([isChanged("w"), isChanged("l")]).toEqual([true, true]);
    });

    test("does not ignore input with own style class ending with filter", () => {
        render(`<form id="f"><input id="i" name="i" value="1" class="ui-inputfield product-filter"></form>`);
        change("i", "2");
        expect(isChanged("i")).toBe(true);
    });

    test.each(PRIMEFACES_PREFIXES)("ignores filter, paginator, row selection and focus fields of PrimeFaces (%s)", prefix => {
        render(`<form id="f"><input id="a" name="a_filter" class="${prefix}-selectonemenu-filter" value="1">
            <div class="${prefix}-paginator"><select id="b" name="b_rppDD"><option value="5" selected>5</option><option value="10">10</option></select></div>
            <div class="${prefix}-datatable"><input type="checkbox" id="d" name="t_checkbox"><select id="e" name="t_reflowDD" class="${prefix}-reflow-dropdown">
            <option value="1" selected>1</option><option value="2">2</option></select></div>
            <div class="${prefix === "ui" ? "ui-helper" : "p"}-hidden-accessible"><input id="c_focus" name="c_focus"></div></form>`);
        check("d", true);
        change("e", "2");
        change("a", "2");
        change("b", "10");
        change("c_focus", "x");
        expect(document.querySelector(".changed")).toBeNull();
    });

    test("ignores view state", () => {
        render(`<form id="f"><input type="hidden" id="v" name="jakarta.faces.ViewState" value="1"></form>`);
        byId("v").value = "2";
        highlight().highlightChanges("changed", null);
        expect(isChanged("v")).toBe(false);
    });

    test("removes class when form is reset", () => {
        jest.useFakeTimers();
        render(`<form id="f"><input id="i" name="i" value="foo"></form>`);
        change("i", "bar");
        document.forms[0].reset();
        jest.runAllTimers();
        jest.useRealTimers();
        expect(isChanged("i")).toBe(false);
    });
});
