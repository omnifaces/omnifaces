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
package org.omnifaces.component.script;

import static jakarta.faces.application.ResourceHandler.FACES_SCRIPT_LIBRARY_NAME;
import static jakarta.faces.application.ResourceHandler.FACES_SCRIPT_RESOURCE_NAME;
import static java.lang.Boolean.TRUE;
import static java.util.Collections.emptySet;
import static org.omnifaces.config.OmniFaces.OMNIFACES_LIBRARY_NAME;
import static org.omnifaces.config.OmniFaces.OMNIFACES_SCRIPT_NAME;
import static org.omnifaces.util.ComponentsLocal.getCurrentActionSource;
import static org.omnifaces.util.ComponentsLocal.getCurrentForm;
import static org.omnifaces.util.FacesLocal.isAjaxRequestWithPartialRendering;
import static org.omnifaces.util.Utils.isBlank;

import java.io.IOException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.ActionSource;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIForm;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;

import org.omnifaces.config.OmniFaces;
import org.omnifaces.util.Json;
import org.omnifaces.util.State;

/**
 * <p>
 * The <code>&lt;o:highlight&gt;</code> is a helper component which highlights all invalid {@link UIInput} components and the associated labels by adding an
 * error style class to them. Additionally, it by default focuses the first invalid {@link UIInput} component. It can also highlight all changed inputs. The
 * <code>&lt;o:highlight /&gt;</code> component can be placed anywhere in the view, as long as there's only one of it. Preferably put it somewhere in the master
 * template for forms.
 *
 * <pre>
 * &lt;h:form&gt;
 *     &lt;h:inputText value="#{bean.input1}" required="true" /&gt;
 *     &lt;h:inputText value="#{bean.input2}" required="true" /&gt;
 *     &lt;h:commandButton value="Submit" action="#{bean.submit}" /&gt;
 * &lt;/h:form&gt;
 * &lt;o:highlight /&gt;
 * </pre>
 *
 * <h2>Invalid inputs</h2>
 * <p>
 * The default error style class name is <code>error</code>. You need to specify a CSS style associated with the class yourself. For example,
 *
 * <pre>
 * label.error {
 *     color: #f00;
 * }
 * input.error, select.error, textarea.error {
 *     background-color: #fee;
 * }
 * </pre>
 * <p>
 * You can override the default error style class by the <code>errorClass</code> attribute. It accepts multiple space separated style classes, as does the
 * <code>changedClass</code> attribute.
 *
 * <pre>
 * &lt;o:highlight errorClass="invalid" /&gt;
 * </pre>
 * <p>
 * You can disable the default focus on the first invalid input element setting the <code>focus</code> attribute.
 *
 * <pre>
 * &lt;o:highlight errorClass="invalid" focus="false" /&gt;
 * </pre>
 * <p>
 * Since version 2.5, the error style class will be removed from the input element and its associated label when the enduser starts using the input element.
 *
 * <h2>Changed inputs</h2>
 * <p>
 * Since version 5.6, you can also highlight all inputs whose value has been changed by the enduser, by specifying the <code>changedClass</code> attribute.
 * There is no default changed style class; when the attribute is absent, then changed inputs are not highlighted.
 *
 * <pre>
 * &lt;o:highlight changedClass="changed" /&gt;
 * </pre>
 * <p>
 * You need to specify a CSS style associated with the class yourself. For example,
 *
 * <pre>
 * .changed:not(label) {
 *     outline: 2px solid #f90;
 * }
 * </pre>
 * <p>
 * Note that the theme of a component library can override it while the input has focus. If the highlight must stay visible during focus, then use a more
 * specific selector, for example with the ID of the form/content wrapper.
 *
 * <pre>
 * #form .changed:not(label) {
 *     outline: 2px solid #f90;
 * }
 * </pre>
 * <p>
 * The changed style class will be added to the input element and its associated label when the value differs from the initial value, and it will be removed
 * when the enduser changes the value back to the initial value. The initial value is the value during page load. It is retained when the input element is
 * updated by an ajax request which is fired by an input component, such as <code>&lt;h:inputText&gt;&lt;f:ajax render="@this" /&gt;&lt;/h:inputText&gt;</code>.
 * <p>
 * When an ajax request is fired by any other component, such as a command button, and there is no validation error, then the submitted values of all executed
 * inputs and the current values of all updated inputs become the new initial values. An immediate command button does not process the inputs, so then only the
 * updated inputs get a new initial value. Note that a non-ajax submit always loads a new page and thus also sets new initial values, also when there is a
 * validation error.
 *
 * @author Bauke Scholtz
 * @see OnloadScript
 * @see ScriptFamily
 */
@FacesComponent(value = Highlight.COMPONENT_TYPE, namespace = OmniFaces.OMNIFACES_NAMESPACE)
@ResourceDependency(library = FACES_SCRIPT_LIBRARY_NAME, name = FACES_SCRIPT_RESOURCE_NAME, target = "head") // Required for faces.ajax.request.
@ResourceDependency(library = OMNIFACES_LIBRARY_NAME, name = OMNIFACES_SCRIPT_NAME, target = "head") // Specifically Highlight.ts.
public class Highlight extends OnloadScript {

    // Public constants -----------------------------------------------------------------------------------------------

    /** The component type, which is {@value org.omnifaces.component.script.Highlight#COMPONENT_TYPE}. */
    public static final String COMPONENT_TYPE = "org.omnifaces.component.script.Highlight";

    // Private constants ----------------------------------------------------------------------------------------------

    private static final Set<VisitHint> VISIT_HINTS = EnumSet.of(VisitHint.SKIP_UNRENDERED);
    private static final String DEFAULT_ERRORCLASS = "error";
    private static final Boolean DEFAULT_FOCUS = TRUE;
    private static final String SCRIPT_ERRORS = "OmniFaces.Highlight.highlightErrors([%s], %s, %s);";
    private static final String SCRIPT_CHANGES = "OmniFaces.Highlight.highlightChanges(%s, %s);";

    private enum PropertyKeys {
        // Cannot be uppercased. They have to exactly match the attribute names.
        styleClass,
        errorClass,
        changedClass,
        focus
    }

    // Variables ------------------------------------------------------------------------------------------------------

    private final State state = new State(getStateHelper());

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * Encode the script which highlights the invalid inputs if the validation has failed, and the script which highlights the changed inputs if the changed
     * style class is specified.
     */
    @Override
    public void encodeChildren(FacesContext context) throws IOException {
        if (isValidationFailed(context)) {
            encodeErrors(context);
        }

        if (isHighlightChanges()) {
            encodeChanges(context);
        }
    }

    /**
     * Visit all components of the current {@link UIForm}, check if they are an instance of {@link UIInput} and are not {@link UIInput#isValid()} and finally
     * append them to an array in JSON format and render the script.
     * <p>
     * Note that the {@link FacesContext#getClientIdsWithMessages()} could also be consulted, but it does not indicate whether the components associated with
     * those client IDs are actually {@link UIInput} components which are not {@link UIInput#isValid()}. Also note that the highlighting is been done by
     * delegating the job to JavaScript instead of directly changing the component's own <code>styleClass</code> attribute; this is chosen so because we don't
     * want the changed style class to be saved in the server side view state as it may result in potential inconsistencies because it's supposed to be an
     * one-time change.
     */
    private void encodeErrors(FacesContext context) throws IOException {
        var form = getCurrentForm(context);

        if (form == null) {
            return;
        }

        var clientIds = new StringBuilder();
        form.visitTree(VisitContext.createVisitContext(context, null, VISIT_HINTS), (visitContext, component) -> {
            if (component instanceof UIInput input && !input.isValid()) {
                if (!clientIds.isEmpty()) {
                    clientIds.append(',');
                }

                var clientId = component.getClientId(visitContext.getFacesContext());
                clientIds.append('"').append(clientId).append('"');
            }

            return VisitResult.ACCEPT;
        });

        if (!clientIds.isEmpty()) {
            context.getResponseWriter().write(SCRIPT_ERRORS.formatted(clientIds, Json.encode(getErrorClass()), isFocus()));
        }
    }

    /**
     * Render the script along with the client IDs whose inputs have been submitted by the current ajax request.
     */
    private void encodeChanges(FacesContext context) throws IOException {
        context.getResponseWriter().write(SCRIPT_CHANGES.formatted(Json.encode(getChangedClass()), Json.encode(getSubmittedClientIds(context))));
    }

    /**
     * This component is per definition only rendered when the current request is a postback request and the validation has failed, or when the changed style
     * class is specified.
     */
    @Override
    public boolean isRendered() {
        return (isValidationFailed(getFacesContext()) || isHighlightChanges()) && super.isRendered();
    }

    private boolean isHighlightChanges() {
        return !isBlank(getChangedClass());
    }

    // Getters/setters ------------------------------------------------------------------------------------------------

    /**
     * Returns the error style class which is to be applied on invalid inputs. Defaults to <code>error</code>.
     *
     * @return The error style class which is to be applied on invalid inputs.
     * @deprecated Since 5.6; use {@link #getErrorClass()} instead.
     */
    @Deprecated(since = "5.6")
    public String getStyleClass() {
        return state.get(PropertyKeys.styleClass, DEFAULT_ERRORCLASS);
    }

    /**
     * Sets the error style class which is to be applied on invalid inputs. Defaults to {@code "error"}. This is ignored when <code>errorClass</code> is set.
     *
     * @param styleClass The error style class which is to be applied on invalid inputs.
     * @deprecated Since 5.6; use {@link #setErrorClass(String)} instead.
     */
    @Deprecated(since = "5.6")
    public void setStyleClass(String styleClass) {
        state.put(PropertyKeys.styleClass, styleClass);
    }

    /**
     * Returns the error style class which is to be applied on invalid inputs. Defaults to <code>error</code>.
     *
     * @return The error style class which is to be applied on invalid inputs.
     * @since 5.6
     */
    public String getErrorClass() {
        return state.get(PropertyKeys.errorClass, getStyleClass());
    }

    /**
     * Sets the error style class which is to be applied on invalid inputs. Defaults to {@code "error"}.
     *
     * @param errorClass The error style class which is to be applied on invalid inputs.
     * @since 5.6
     */
    public void setErrorClass(String errorClass) {
        state.put(PropertyKeys.errorClass, errorClass);
    }

    /**
     * Returns the changed style class which is to be applied on changed inputs. When it is <code>null</code> or blank, then changed inputs are not highlighted.
     *
     * @return The changed style class which is to be applied on changed inputs.
     * @since 5.6
     */
    public String getChangedClass() {
        return state.get(PropertyKeys.changedClass);
    }

    /**
     * Sets the changed style class which is to be applied on changed inputs. When it is not set, then changed inputs are not highlighted.
     *
     * @param changedClass The changed style class which is to be applied on changed inputs.
     * @since 5.6
     */
    public void setChangedClass(String changedClass) {
        state.put(PropertyKeys.changedClass, changedClass);
    }

    /**
     * Returns whether the first error element should gain focus. Defaults to <code>true</code>.
     *
     * @return Whether the first error element should gain focus.
     */
    public boolean isFocus() {
        return state.get(PropertyKeys.focus, DEFAULT_FOCUS);
    }

    /**
     * Sets whether the first error element should gain focus. Defaults to {@code true}.
     *
     * @param focus Whether the first error element should gain focus.
     */
    public void setFocus(boolean focus) {
        state.put(PropertyKeys.focus, focus);
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static boolean isValidationFailed(FacesContext context) {
        return context.isPostback() && context.isValidationFailed();
    }

    /**
     * Returns the client IDs whose inputs have been submitted by the current ajax request, or <code>null</code> when the changed inputs must stay as is. An
     * ajax request which is fired by an input component merely synchronizes the input value with the model, hence it does not count as a submit. An immediate
     * command component does not process the inputs, hence it submits none, but it can update inputs with new values.
     */
    private static Collection<String> getSubmittedClientIds(FacesContext context) {
        if (!isAjaxRequestWithPartialRendering(context) || isValidationFailed(context)) {
            return null;
        }

        var source = getCurrentActionSource(context);

        if (source instanceof UIInput) {
            return null;
        }

        return source instanceof ActionSource actionSource && actionSource.isImmediate() ? emptySet() : getExecutedClientIds(context);
    }

    private static Collection<String> getExecutedClientIds(FacesContext context) {
        var partialViewContext = context.getPartialViewContext();

        if (!partialViewContext.isExecuteAll()) {
            return partialViewContext.getExecuteIds();
        }

        var form = getCurrentForm(context);
        return form != null ? Set.of(form.getClientId(context)) : emptySet();
    }

}
