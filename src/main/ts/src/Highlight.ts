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

import { Util } from "./Util";

/**
 * Highlight/focus.
 *
 * @author Bauke Scholtz
 * @see org.omnifaces.component.script.Highlight
 */
export namespace Highlight {

    // "Constant" fields ----------------------------------------------------------------------------------------------

    export const DATA_HIGHLIGHT_CLASS = "data-omnifaces-highlight-class";
    export const DATA_HIGHLIGHT_LABEL = "data-omnifaces-highlight-label";
    export const DATA_HIGHLIGHT_TRACKED = "data-omnifaces-highlight-tracked";

    const FACES_PARAM_PREFIX = "jakarta.faces.";
    const PRIMEFACES_INPUT_SUFFIX = /(_(h?input|editableInput|hidden|countryCode|color|source|target|value|text)|\W\d+)$/;
    const PRIMEFACES_WIDGET_CLASS = /(^|\s)(ui|p)-[a-z]/; // The prefix is "ui-" until PrimeFaces 16, and "p-" since PrimeFaces 17.
    const PRIMEFACES_KNOB = ".ui-knob, .p-knob";
    const PRIMEFACES_HELPER_FIELDS = [".ui", ".p"].flatMap(prefix => [
        ...["column", "tree", "picklist", "selectlistbox", "selectonemenu", "selectcheckboxmenu", "splitbuttonmenu"].map(name => `${prefix}-${name}-filter`),
        `${prefix}-datatable-filter-matchmode-input`,
        `${prefix}-knob + [type=hidden]`,
        `${prefix}-paginator *`,
        `${prefix}-reflow-dropdown`,
        `${prefix}-datatable [name$=_checkbox]`,
        `${prefix}-datatable [name$=_radio]`,
        `${prefix}-treetable [name$=_checkbox]`,
        `${prefix}-helper-hidden-accessible [name$=_focus]`,
        `${prefix}-hidden-accessible [name$=_focus]`,
    ]).join();
    const BUTTON_TYPES = ["button", "image", "reset", "submit"];
    const CHECKABLE_TYPES = ["checkbox", "radio"];
    const NON_TEXT_TYPES = [...CHECKABLE_TYPES, "color", "range"];
    const INTERACTION_EVENTS = ["change", "click", "keyup", "pointerup", "focusout"];

    // Private interfaces ---------------------------------------------------------------------------------------------

    type Field = HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement;

    // Private static fields ------------------------------------------------------------------------------------------

    const errorLabels = new Map<HTMLElement, HTMLElement>();
    let initialValues = new Map<string, string>();
    let labelsByChangedInput = new Map<HTMLElement, HTMLElement | null>();
    let valuesBeforeAjax: Map<string, string> | undefined;
    let changedStyleClass: string | undefined;
    let refreshTimeout: ReturnType<typeof setTimeout> | undefined;
    let errorListenersAdded = false;

    // Public static functions ----------------------------------------------------------------------------------------

    /**
     * Highlight the invalid inputs. Add the given error style class to all input elements of the given client IDs and their
     * associated labels. If doFocus is <code>true</code>, then also set the focus on the first input element. All
     * non-existing input elements are ignored.
     * @param clientIds Array of client IDs of elements to highlight.
     * @param errorClass CSS style class, or space separated classes, to be set on the elements and the associated label elements.
     * @param doFocus Whether or not to put focus on the first highlighted element.
     */
    export function highlightErrors(clientIds: string[], errorClass: string, doFocus: boolean) {
        if (!errorListenersAdded) {
            addAjaxListener("success", "pfAjaxComplete", removeObsoleteErrorLabels);
            errorListenersAdded = true;
        }

        removeObsoleteErrorLabels();
        const labels = getLabelsByFor();

        for (const clientId of clientIds) {
            const input = getElementByIdOrName(clientId);

            if (input) {
                input.classList.add(...splitClasses(errorClass));
                input.setAttribute(DATA_HIGHLIGHT_CLASS, errorClass);
                const label = getLabel(input, labels);

                if (label) {
                    label.classList.add(...splitClasses(errorClass));
                    label.setAttribute(DATA_HIGHLIGHT_CLASS, errorClass);
                    input.setAttribute(DATA_HIGHLIGHT_LABEL, "true");
                    errorLabels.set(input, label);
                }

                if (doFocus) {
                    input.focus();
                    doFocus = false;
                }

                Util.addEventListener(input, "click input", removeHighlight);
            }
        }
    }

    /**
     * Highlight the changed inputs. Add the given changed style class to all input elements whose value differs from the
     * initial value and their associated labels, and remove it from all others. The first invocation remembers the
     * current values as initial values. Any next invocation does that for new input elements only, and, if the submitted
     * client IDs are given, also for the ones which are submitted or updated since the previous invocation.
     * @param changedClass CSS style class, or space separated classes, to be set on the elements and the associated label elements.
     * @param submittedClientIds Client IDs of elements whose inputs have been successfully submitted. When it is empty, then
     * only updated input elements get a new initial value. When it is absent, then all initial values are retained.
     */
    export function highlightChanges(changedClass: string, submittedClientIds?: string[] | null) {
        if (window.jQuery && document.readyState === "loading") {
            window.jQuery(() => setTimeout(() => highlightChanges(changedClass, submittedClientIds))); // PrimeFaces widgets can format the value during ready event.
            return;
        }

        if (!changedStyleClass) {
            addChangeListeners();
        }
        else if (changedStyleClass != changedClass) {
            setChangedInputs(new Map());
        }

        changedStyleClass = changedClass;
        const previousValues = initialValues;
        const fieldsByName = getFieldsByName();
        initialValues = new Map();

        for (const [name, fields] of fieldsByName) {
            const updated = fields.some(field => !field.hasAttribute(DATA_HIGHLIGHT_TRACKED)); // Mojarra updates input elements in place, which drops unknown data attributes.
            let initialValue = previousValues.get(name) ?? getValue(fields);

            if (submittedClientIds && updated) {
                initialValue = getValue(fields);
            }
            else if (submittedClientIds?.some(clientId => isSubmitted(clientId, name, fields))) {
                initialValue = valuesBeforeAjax?.get(name) ?? getValue(fields);
            }

            fields.forEach(field => field.setAttribute(DATA_HIGHLIGHT_TRACKED, "true"));
            initialValues.set(name, initialValue);
        }

        forgetValues();
        refreshChanges(fieldsByName, null, new Map());
    }

    // Private static functions ---------------------------------------------------------------------------------------

    /**
     * Register the listener for the given event of the ajax engine of Faces, and the given one of PrimeFaces.
     */
    function addAjaxListener(facesStatus: string, primeFacesEvent: string, listener: () => void) {
        window.faces?.ajax?.addOnEvent?.((data: any) => data.status === facesStatus && listener());
        window.jQuery?.(document).on(primeFacesEvent, () => listener());
    }

    /**
     * Register the listeners which update the changed style class. PrimeFaces triggers the change event via jQuery, which
     * is only noticed by listeners registered via jQuery. Those also notice native events. Many PrimeFaces widgets do not
     * trigger any change event, so the values are also checked after any other user interaction.
     */
    function addChangeListeners() {
        addAjaxListener("begin", "pfAjaxSend", rememberValues);

        if (window.jQuery) {
            window.jQuery(document).on("change", () => refreshChanges()).on("pfAjaxComplete", forgetValues);
        }
        else {
            Util.addEventListener(document, "change", () => refreshChanges());
        }

        INTERACTION_EVENTS.forEach(event => document.addEventListener(event, scheduleRefreshChanges, true)); // Capture, because widgets can stop the propagation.
        Util.addEventListener(document, "reset", scheduleRefreshChanges); // The reset event is fired before the values are reset.
    }

    /**
     * Refresh the changed inputs after all other listeners of the current event have been invoked.
     */
    function scheduleRefreshChanges() {
        clearTimeout(refreshTimeout);
        refreshTimeout = setTimeout(() => refreshChanges(getFieldsByName(), document.activeElement));
    }

    /**
     * Highlight all inputs whose current value differs from the initial value. A text field which is being edited keeps its
     * current state until its change event. The already known labels are reused, because looking them up is expensive.
     */
    function refreshChanges(fieldsByName = getFieldsByName(), activeElement: Element | null = null, knownLabels = labelsByChangedInput) {
        const changedInputs = new Map<HTMLElement, HTMLElement | null>();
        let labels: Record<string, HTMLLabelElement> | undefined;

        for (const [name, fields] of fieldsByName) {
            const initialValue = initialValues.get(name);

            if (initialValue === undefined) {
                continue;
            }

            const editing = fields.some(field => field === activeElement && isTextField(field));

            if (!editing && getValue(fields) === initialValue) {
                continue;
            }

            const input = getInput(name, fields);

            if (!editing || labelsByChangedInput.has(input)) {
                const label = knownLabels.get(input);
                const reusable = label === null || label?.isConnected;
                changedInputs.set(input, reusable ? label! : getLabel(input, labels ??= getLabelsByFor()));
            }
        }

        setChangedInputs(changedInputs);
    }

    function setChangedInputs(changedInputs: Map<HTMLElement, HTMLElement | null>) {
        const classes = splitClasses(changedStyleClass!);
        const elements = new Set([...changedInputs].flat());
        [...labelsByChangedInput].flat().forEach(element => elements.has(element) || element?.classList.remove(...classes));
        elements.forEach(element => element?.classList.add(...classes));
        labelsByChangedInput = changedInputs;
    }

    /**
     * Remember the current values, so that a value which is changed during an ajax request is not taken for a submitted one.
     */
    function rememberValues() {
        valuesBeforeAjax = new Map(Array.from(getFieldsByName(), ([name, fields]) => [name, getValue(fields)]));
    }

    function forgetValues() {
        valuesBeforeAjax = undefined;
    }

    /**
     * Return whether the fields are covered by the submitted client ID. The client ID of e.g. a composite component does
     * not necessarily have an associated element.
     */
    function isSubmitted(clientId: string, name: string, fields: Field[]): boolean {
        const separator = window.faces?.separatorchar ?? ":";
        const element = document.getElementById(clientId);
        return name === clientId || name.startsWith(clientId + separator) || fields.some(field => element?.contains(field));
    }

    /**
     * Return a mapping of all fields of all forms keyed by their name. Radio buttons and checkboxes can share a name.
     */
    function getFieldsByName(): Map<string, Field[]> {
        const fieldsByName = new Map<string, Field[]>();

        for (const form of Array.from(document.forms)) {
            for (const field of Array.from(form.elements) as Field[]) {
                if (isTrackable(field)) {
                    const fields = fieldsByName.get(field.name);

                    if (fields) {
                        fields.push(field);
                    }
                    else {
                        fieldsByName.set(field.name, [field]);
                    }
                }
            }
        }

        return fieldsByName;
    }

    function isTrackable(field: Field): boolean {
        return !!field.name && !field.name.startsWith(FACES_PARAM_PREFIX) && "value" in field && !BUTTON_TYPES.includes(field.type)
            && !field.matches(PRIMEFACES_HELPER_FIELDS);
    }

    /**
     * Return a comparable representation of the submitted values of the given fields.
     */
    function getValue(fields: Field[]): string {
        return JSON.stringify(fields.flatMap(field => {
            if (field instanceof HTMLSelectElement) {
                return Array.from(field.selectedOptions).map(option => option.value);
            }

            const unchecked = field instanceof HTMLInputElement && CHECKABLE_TYPES.includes(field.type) && !field.checked;
            return unchecked ? [] : [field.value];
        }));
    }

    /**
     * Return the element which represents the given fields. This is the widget in case of a PrimeFaces component, which can
     * have multiple fields, such as a hidden one next to a visible one.
     */
    function getInput(name: string, fields: Field[]): HTMLElement {
        const widget = PRIMEFACES_INPUT_SUFFIX.test(name) ? document.getElementById(name.replace(PRIMEFACES_INPUT_SUFFIX, "")) : null;

        if (widget && PRIMEFACES_WIDGET_CLASS.test(widget.className) && widget.contains(fields[0])) {
            return widget;
        }

        const input = document.getElementById(name) ?? fields[0];
        return input.closest<HTMLElement>(PRIMEFACES_KNOB) ?? input;
    }

    /**
     * Return the label of the given input element. When the input element is a container, such as a PrimeFaces widget or
     * a group of radio buttons, then the label can refer to any element inside it, or be referred by it via ARIA.
     */
    function getLabel(input: HTMLElement, labels: Record<string, HTMLLabelElement>): HTMLElement | null {
        return labels[input.id]
            ?? getAriaLabel(input)
            ?? (isField(input) ? null : Object.values(labels).find(label => !input.contains(label) && input.contains(document.getElementById(label.htmlFor))))
            ?? null;
    }

    /**
     * Return the label to which the given input element, or else any element inside it, refers via ARIA.
     */
    function getAriaLabel(input: HTMLElement): HTMLElement | undefined {
        return [input, ...Array.from(input.querySelectorAll("[aria-labelledby]"))]
            .map(element => document.getElementById(element.getAttribute("aria-labelledby") ?? ""))
            .find(label => label instanceof HTMLLabelElement && !input.contains(label)) ?? undefined;
    }

    function isTextField(field: Field): boolean {
        return !(field instanceof HTMLSelectElement) && !NON_TEXT_TYPES.includes(field.type) && !field.readOnly;
    }

    function isField(element: HTMLElement): boolean {
        return element instanceof HTMLInputElement || element instanceof HTMLSelectElement || element instanceof HTMLTextAreaElement;
    }

    /**
     * Return a mapping of all <code>label</code> elements keyed by their <code>for</code> attribute.
     * @return A mapping of all <code>label</code> elements keyed by their <code>for</code> attribute.
     */
    function getLabelsByFor(): Record<string, HTMLLabelElement> {
        const labels = document.getElementsByTagName("LABEL") as HTMLCollectionOf<HTMLLabelElement>;
        const labelsByFor: Record<string, HTMLLabelElement> = {};

        for (const label of Array.from(labels)) {
            const htmlFor = label.htmlFor;

            if (htmlFor) {
                labelsByFor[htmlFor] = label;
            }
        }

        return labelsByFor;
    }

    /**
     * Returns an element by ID or name.
     * @param Client ID.
     * @return HTML element identified by given client ID, if any.
     */
    function getElementByIdOrName(clientId: string): HTMLElement | null {
        let element = document.getElementById(clientId);

        if (!element) {
            const elements = document.getElementsByName(clientId); // #21

            if (elements?.length) {
                element = elements[0];
            }
        }

        return element;
    }

    function splitClasses(styleClass: string): string[] {
        return styleClass.split(/\s+/).filter(Boolean);
    }

    /**
     * Remove the highlight of an invalid input. Remove the error style class from involved input element and its associated label.
     */
    function removeHighlight(this: HTMLElement) {
        Util.removeEventListener(this, "click input", removeHighlight);
        removeErrorClass(this);
        this.removeAttribute(DATA_HIGHLIGHT_LABEL);
        removeObsoleteErrorLabels();
    }

    /**
     * Remove the error style class from all labels whose input element is not highlighted anymore, or is updated by ajax.
     */
    function removeObsoleteErrorLabels() {
        const obsoleteEntries = [...errorLabels].filter(([input]) => !input.isConnected || !input.hasAttribute(DATA_HIGHLIGHT_CLASS));
        obsoleteEntries.forEach(([input]) => errorLabels.delete(input));
        const remainingLabels = new Set(errorLabels.values());
        obsoleteEntries.filter(([, label]) => !remainingLabels.has(label)).forEach(([, label]) => removeErrorClass(label));
    }

    function removeErrorClass(element: HTMLElement) {
        element.classList.remove(...splitClasses(element.getAttribute(DATA_HIGHLIGHT_CLASS) ?? ""));
        element.removeAttribute(DATA_HIGHLIGHT_CLASS);
    }
}
