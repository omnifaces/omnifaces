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
 * Tests for the integration of OmniFaces.Highlight.highlightChanges with jQuery and with the ajax engines of Faces and PrimeFaces.
 */

import { loadOmniFacesJs } from "../test-setup";

const listeners: Record<string, Function[]> = {};
const readyListeners: Function[] = [];
const addOnError = jest.fn();
const ajaxListeners: Function[] = [];

const highlight = () => OmniFaces.Highlight as Record<string, any>;
const input = () => document.getElementById("f:i") as HTMLInputElement;
const isChanged = () => input().classList.contains("changed");

function notifyJQuery(event: string, argument?: unknown) {
    listeners[event].forEach(listener => listener(argument));
}

function notifyFaces(status: string) {
    ajaxListeners.forEach(listener => listener({ status }));
}

function jQueryChange(value: string) {
    input().value = value;
    notifyJQuery("change", { target: input() });
}

beforeAll(() => {
    const events = { on: (event: string, listener: Function) => { (listeners[event] ??= []).push(listener); return events; } };
    (window as any).jQuery = (argument: unknown) => typeof argument === "function" ? readyListeners.push(argument) : events;
    (window as any).faces = { separatorchar: ":", ajax: { addOnEvent: (listener: Function) => ajaxListeners.push(listener), addOnError } };
    loadOmniFacesJs();
    highlight().highlightChanges("changed", null);
});

beforeEach(() => {
    document.body.innerHTML = `<form id="f"><input id="f:i" name="f:i" value="1234.5"></form>`;
    highlight().highlightChanges("changed", ["f"]);
});

test("takes initial values after ready listeners when document is still loading", () => {
    jest.useFakeTimers();
    const readyState = jest.spyOn(document, "readyState", "get").mockReturnValue("loading");
    highlight().highlightChanges("changed", ["f"]);
    readyState.mockRestore();
    readyListeners.forEach(listener => listener());
    input().value = "1,234.50";
    jest.runAllTimers();
    jest.useRealTimers();
    jQueryChange("1,234.50");
    expect(isChanged()).toBe(false);
});

test("notices change event triggered via jQuery", () => {
    jQueryChange("2");
    expect(isChanged()).toBe(true);
    jQueryChange("1234.5");
    expect(isChanged()).toBe(false);
});

test("does not register Faces ajax error listener because Mojarra then does not report errors itself", () => {
    expect(addOnError).not.toHaveBeenCalled();
});

test.each([
    ["Faces", () => notifyFaces("begin")],
    ["PrimeFaces", () => notifyJQuery("pfAjaxSend")],
])("keeps value changed during %s ajax submit highlighted", (_name, begin) => {
    jQueryChange("submitted");
    begin();
    jQueryChange("typed later");
    highlight().highlightChanges("changed", ["f"]);
    expect(isChanged()).toBe(true);
    jQueryChange("submitted");
    expect(isChanged()).toBe(false);
});

test("forgets values of failed PrimeFaces ajax submit", () => {
    jQueryChange("failed");
    notifyJQuery("pfAjaxSend");
    notifyJQuery("pfAjaxComplete");
    jQueryChange("submitted");
    highlight().highlightChanges("changed", ["f"]);
    expect(isChanged()).toBe(false);
});

test.each([
    ["Faces", () => notifyFaces("success")],
    ["PrimeFaces", () => notifyJQuery("pfAjaxComplete")],
])("removes error class from label when its input is replaced by %s ajax request", (_name, complete) => {
    document.body.innerHTML = `<label for="f:i">x</label><input id="f:i" name="f:i">`;
    const label = document.querySelector("label")!;
    highlight().highlightErrors(["f:i"], "error", false);
    complete();
    expect(label.className).toBe("error");
    input().outerHTML = `<input id="f:i" name="f:i">`;
    complete();
    expect(label.className).toBe("");
});
