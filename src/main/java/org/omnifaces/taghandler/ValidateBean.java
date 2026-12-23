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
package org.omnifaces.taghandler;

import static jakarta.faces.component.visit.VisitHint.SKIP_UNRENDERED;
import static jakarta.faces.event.PhaseId.PROCESS_VALIDATIONS;
import static jakarta.faces.event.PhaseId.RESTORE_VIEW;
import static jakarta.faces.event.PhaseId.UPDATE_MODEL_VALUES;
import static jakarta.faces.view.facelets.ComponentHandler.isNew;
import static java.text.MessageFormat.format;
import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.Collections.singleton;
import static java.util.logging.Level.FINEST;
import static java.util.logging.Level.SEVERE;
import static java.util.logging.Level.WARNING;
import static org.omnifaces.el.ExpressionInspector.getValueReference;
import static org.omnifaces.util.Beans.isProxy;
import static org.omnifaces.util.Beans.unwrapIfNecessary;
import static org.omnifaces.util.Components.VALUE_ATTRIBUTE;
import static org.omnifaces.util.Components.getClosestParent;
import static org.omnifaces.util.ComponentsLocal.forEachComponent;
import static org.omnifaces.util.ComponentsLocal.getCurrentForm;
import static org.omnifaces.util.ComponentsLocal.getLabel;
import static org.omnifaces.util.ComponentsLocal.hasInvokedSubmit;
import static org.omnifaces.util.Events.subscribeToRequestAfterPhase;
import static org.omnifaces.util.Events.subscribeToRequestBeforePhase;
import static org.omnifaces.util.Events.subscribeToViewEvent;
import static org.omnifaces.util.Facelets.getBoolean;
import static org.omnifaces.util.Facelets.getString;
import static org.omnifaces.util.Facelets.getValueExpression;
import static org.omnifaces.util.Faces.getELContext;
import static org.omnifaces.util.Faces.getMessageBundle;
import static org.omnifaces.util.Faces.renderResponse;
import static org.omnifaces.util.Faces.validationFailed;
import static org.omnifaces.util.FacesLocal.evaluateExpressionGet;
import static org.omnifaces.util.FacesLocal.isDevelopment;
import static org.omnifaces.util.Messages.addError;
import static org.omnifaces.util.Messages.addGlobalError;
import static org.omnifaces.util.Reflection.getBaseBeanPropertyPaths;
import static org.omnifaces.util.Reflection.instance;
import static org.omnifaces.util.Reflection.modifyField;
import static org.omnifaces.util.Reflection.setBeanProperties;
import static org.omnifaces.util.Reflection.toClass;
import static org.omnifaces.util.Utils.csvToList;
import static org.omnifaces.util.Utils.isBlank;
import static org.omnifaces.util.Utils.isEmpty;
import static org.omnifaces.util.Utils.replacePrefix;
import static org.omnifaces.util.Utils.splitByWhitespace;
import static org.omnifaces.util.Validators.resolveViolatedBasesAndProperties;
import static org.omnifaces.util.Validators.validateBean;

import java.beans.Introspector;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Consumer;
import java.util.logging.Logger;

import jakarta.el.ValueExpression;
import jakarta.faces.FacesException;
import jakarta.faces.component.UICommand;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIForm;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PostValidateEvent;
import jakarta.faces.event.PreValidateEvent;
import jakarta.faces.validator.BeanValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagHandler;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;

import org.omnifaces.config.OmniFaces;
import org.omnifaces.eventlistener.BeanValidationEventListener;
import org.omnifaces.util.Reflection.PropertyPath;
import org.omnifaces.util.copier.CloneCopier;
import org.omnifaces.util.copier.Copier;
import org.omnifaces.util.copier.CopyCtorCopier;
import org.omnifaces.util.copier.MultiStrategyCopier;
import org.omnifaces.util.copier.NewInstanceCopier;
import org.omnifaces.util.copier.SerializationCopier;
import org.omnifaces.vdl.FacesAttribute;
import org.omnifaces.vdl.FacesTagHandler;

/**
 * <p>
 * The <code>&lt;o:validateBean&gt;</code> allows the developer to control bean validation on a per-{@link UICommand} or {@link UIInput} component basis, as
 * well as validating a given bean at the class level.
 *
 * <p>
 * The standard <code>&lt;f:validateBean&gt;</code> only allows validation control on a per-form or a per-request basis (by using multiple tags and conditional
 * EL expressions in its attributes) which may end up in boilerplate code.
 *
 * <p>
 * The standard <code>&lt;f:validateBean&gt;</code> also, despite its name, does not actually have any facilities to validate a bean at all.
 *
 * <h2>Usage</h2>
 * <p>
 * Some examples
 *
 * <p>
 * <b>Control bean validation per component</b>
 *
 * <pre>
 * &lt;h:commandButton value="submit" action="#{bean.submit}"&gt;
 *     &lt;o:validateBean validationGroups="jakarta.validation.groups.Default,com.example.MyGroup" /&gt;
 * &lt;/h:commandButton&gt;
 * </pre>
 *
 * <pre>
 * &lt;h:selectOneMenu value="#{bean.selectedItem}"&gt;
 *     &lt;f:selectItems value="#{bean.availableItems}" /&gt;
 *     &lt;o:validateBean disabled="true" /&gt;
 *     &lt;f:ajax execute="@form" listener="#{bean.itemChanged}" render="@form" /&gt;
 * &lt;/h:selectOneMenu&gt;
 * </pre>
 *
 * <p>
 * <b>Validate a bean at the class level</b>
 *
 * <pre>
 * &lt;h:inputText value="#{bean.product.item}" /&gt;
 * &lt;h:inputText value="#{bean.product.order}" /&gt;
 *
 * &lt;o:validateBean value="#{bean.product}" /&gt;
 * </pre>
 *
 * <p>
 * <b>Since OmniFaces 3.8, nested properties are also supported with <code>@jakarta.validation.Valid</code> cascade</b>
 *
 * <pre>
 * &lt;h:inputText value="#{bean.product.item}" /&gt;
 * &lt;h:inputText value="#{bean.product.order}" /&gt;
 *
 * &lt;o:validateBean value="#{bean}" /&gt;
 * </pre>
 * <p>
 * Whereby the <code>product</code> property looks like this:
 * </p>
 *
 * <pre>
 *
 * &#64;Valid
 * private Product product;
 * </pre>
 *
 * <p>
 * When using <code>&lt;o:validateBean method="validateCopy" /&gt;</code> (which is the default), then only beans, lists, maps and arrays are considered as
 * nested properties and the copied bean will be autopopulated with defaults. If this fails, then consider creating a custom copier as instructed in next
 * section.
 *
 * <h2>Class level validation details</h2>
 * <p>
 * In order to validate a bean at the class level, all values from input components should first be actually set on that bean and only thereafter should the
 * bean be validated. This however does not play well with the Faces approach where a model is only updated when validation passes. But for class level
 * validation we seemingly can not validate until the model is updated. To break this tie, a <em>copy</em> of the model bean is made first, and then values are
 * stored in this copy and validated there. If validation passes, the original bean is updated.
 *
 * <p>
 * A bean is copied using the following strategies (in the order indicated):
 * <ol>
 * <li><b>Cloning</b> - Bean must implement the {@link Cloneable} interface and support cloning according to the rules of that interface. See
 * {@link CloneCopier}
 * <li><b>Serialization</b> - Bean must implement the {@link Serializable} interface and support serialization according to the rules of that interface. See
 * {@link SerializationCopier}
 * <li><b>Copy constructor</b> - Bean must have an additional constructor (next to the default constructor) taking a single argument of its own type that
 * initializes itself with the values of that passed in type. See {@link CopyCtorCopier}
 * <li><b>New instance</b> - Bean should have a public no arguments (default) constructor. Every official JavaBean satisfies this requirement. Note that in this
 * case no copy is made of the original bean, but just a new instance is created. See {@link NewInstanceCopier}
 * </ol>
 *
 * <p>
 * If the above order is not ideal, or if an custom copy strategy is needed (e.g. when it's only needed to copy a few fields for the validation) a strategy can
 * be supplied explicitly via the <code>copier</code> attribute. The value of this attribute can be any of the build-in copier implementations given above, or
 * can be a custom implementation of the {@link Copier} interface.
 * <p>
 * If the copying strategy is not possible due to technical limitations, then you could set <code>method</code> attribute to <code>"validateActual"</code>.
 *
 * <pre>
 * &lt;o:validateBean value="#{bean.product}" method="validateActual" /&gt;
 * </pre>
 * <p>
 * This will update the model values and run the validation after update model values phase instead of the validations phase. The disadvantage is that the
 * invalid values remain in the model and that the action method is anyway invoked. You would need an additional check for
 * {@link FacesContext#isValidationFailed()} in the action method to see if it has failed or not.
 *
 * <h2>Faces messages</h2>
 * <p>
 * When using <code>&lt;o:validateBean method="validateCopy" /&gt;</code> (which is the default), then a violation of a property is not shown when the
 * associated input component is already invalid by its own conversion or validation. It is only shown once the input component's own validation error is
 * resolved. This also applies when the violation comes from another validation group. Class level violations are not affected, unless their property path
 * refers to the property of such an input component.
 * <p>
 * By default, the faces message is added with client ID of the parent {@link UIForm}.
 *
 * <pre>
 * &lt;h:form id="formId"&gt;
 *     ...
 *     &lt;h:message for="formId" /&gt;
 *     &lt;o:validateBean ... /&gt;
 * &lt;/h:form&gt;
 * </pre>
 * <p>
 * The faces message can also be shown for all invalidated components using <code>showMessageFor="@all"</code>.
 *
 * <pre>
 * &lt;h:form&gt;
 *     &lt;h:inputText id="foo" /&gt;
 *     &lt;h:message for="foo" /&gt;
 *     &lt;h:inputText id="bar" /&gt;
 *     &lt;h:message for="bar" /&gt;
 *     ...
 *     &lt;o:validateBean ... showMessageFor="@all" /&gt;
 * &lt;/h:form&gt;
 * </pre>
 * <p>
 * The faces message can also be shown as global message using <code>showMessageFor="@global"</code>.
 *
 * <pre>
 * &lt;h:form&gt;
 *     ...
 *     &lt;o:validateBean ... showMessageFor="@global" /&gt;
 * &lt;/h:form&gt;
 * &lt;h:messages globalOnly="true" /&gt;
 * </pre>
 * <p>
 * The faces message can also be shown for specific components referenced by a space separated collection of their client IDs in <code>showMessageFor</code>
 * attribute.
 *
 * <pre>
 * &lt;h:form&gt;
 *     &lt;h:inputText id="foo" /&gt;
 *     &lt;h:message for="foo" /&gt;
 *     &lt;h:inputText id="bar" /&gt;
 *     &lt;h:message for="bar" /&gt;
 *     ...
 *     &lt;o:validateBean ... showMessageFor="foo bar" /&gt;
 * &lt;/h:form&gt;
 * </pre>
 * <p>
 * The faces message can also be shown for components which match {@link jakarta.validation.ConstraintViolation#getPropertyPath() Property Path of the
 * ConstraintViolation} using <code>showMessageFor="@violating"</code>. When no matching component can be found, the violation is not displayed and does not
 * fail validation, so that bean properties which are not bound to any input component in the form cannot block the form submit. A class level constraint
 * violation matches all components bound to the validated bean.
 *
 * <pre>
 * &lt;h:form&gt;
 *     ...
 *     &lt;h:inputText id="foo" value="#{bean.product.item}" /&gt;
 *
 *     &lt;!-- Messages where ConstraintViolation PropertyPath is "item" are shown here: --&gt;
 *     &lt;h:message for="foo" /&gt;
 *     ...
 *     &lt;o:validateBean ... value="#{bean.product}" showMessageFor="@violating" /&gt;
 * &lt;/h:form&gt;
 * </pre>
 * <p>
 * Since OmniFaces 3.14.28, a fallback can be specified after <code>@violating</code>, separated by a space. This can be <code>@form</code>, <code>@all</code>,
 * <code>@global</code>, or a space separated collection of client IDs. Class level constraint violations and violations without a matching component will then
 * fail validation and be shown for the fallback. With <code>@all</code> and client IDs, the components are invalidated and labeled as described above. With
 * <code>@form</code> and <code>@global</code>, the message is only added, without label and without invalidating any component.
 *
 * <pre>
 * &lt;h:form id="formId"&gt;
 *     ...
 *     &lt;!-- Class level and unmatched messages are shown here: --&gt;
 *     &lt;h:message for="formId" /&gt;
 *     ...
 *     &lt;h:inputText id="foo" value="#{bean.product.item}" /&gt;
 *
 *     &lt;!-- Messages where ConstraintViolation PropertyPath is "item" are shown here: --&gt;
 *     &lt;h:message for="foo" /&gt;
 *     ...
 *     &lt;o:validateBean ... value="#{bean.product}" showMessageFor="@violating @form" /&gt;
 * &lt;/h:form&gt;
 * </pre>
 * <p>
 * The <code>showMessageFor</code> attribute accepts at most two keywords, and only in the form of <code>@violating</code> followed by a fallback keyword. Any
 * other combination of keywords, or of keywords and client IDs, is logged as warning, and then only its first valid part is used. For example,
 * <code>@all @global</code> is treated as <code>@all</code>, and <code>@violating @global @form</code> is treated as <code>@violating @global</code>.
 * <p>
 * The <code>showMessageFor</code> attribute is new since OmniFaces 2.6 and it defaults to <code>@form</code>. When <code>method="validateActual"</code> is
 * used, the validated input components are not collected. In that case <code>@all</code>, also as fallback of <code>@violating</code>, does not show any
 * message, and <code>@form</code> and <code>@global</code> show the message without labels.
 *
 * <h3>Message format</h3>
 * <p>
 * The faces message uses a predefined message format, which corresponds to the value of {@link BeanValidator#MESSAGE_ID} in the message bundle. The default
 * message format of <code>{1}: {0}</code> prepends the labels of all the validated fields. This is useful in the case of validating a single bean property, but
 * sometimes confusing in the case of validating a bean with many properties.
 * <p>
 * In a form containing properties like <i>First Name</i>, <i>Last Name</i>, <i>Address</i>, <i>Zip Code</i>, and <i>Phone Number</i> where at the bean level,
 * at least one of the name fields must be non-null, overriding the message format can help make a more clear error message.
 * <p>
 * This can be done by overriding the {@link BeanValidator#MESSAGE_ID} line in the message bundle:
 *
 * <pre>
 * jakarta.faces.validator.BeanValidator.MESSAGE = Errors encountered: {0}
 * </pre>
 * <p>
 * However, this change affects all bean validation messages site-wide. In case you'd like to fine-tune the bean validation message on a
 * per-<code>&lt;o:validateBean&gt;</code>-basis, then you can since OmniFaces 3.12 use the <code>messageFormat</code> attribute. Any <code>{0}</code>
 * placeholder will be substituted with the error message and any <code>{1}</code> placeholder will be substituted with the labels of all validated fields.
 *
 * <pre>
 * &lt;!-- Displays: "First Name, Last Name, Address, Zip Code, Phone Number: First Name and Last Name cannot both be null" --&gt;
 * &lt;o:validateBean /&gt;
 *
 * &lt;!-- Displays: "Errors encountered: First Name and Last Name cannot both be null" --&gt;
 * &lt;o:validateBean messageFormat="Errors encountered: {0}" /&gt;"
 * </pre>
 *
 * @author Bauke Scholtz
 * @author Arjan Tijms
 * @author Andre Wachsmuth
 * @see BeanValidationEventListener
 */
@FacesTagHandler(namespace = OmniFaces.OMNIFACES_NAMESPACE)
public class ValidateBean extends TagHandler {

    // Constants ------------------------------------------------------------------------------------------------------

    private static final Logger logger = Logger.getLogger(ValidateBean.class.getName());

    private static final String DEFAULT_SHOWMESSAGEFOR = "@form";
    private static final String SHOWMESSAGEFOR_VIOLATING = "@violating";
    private static final int MAX_SHOWMESSAGEFOR_KEYWORDS = 2;
    private static final String ERROR_MISSING_FORM = "o:validateBean must be nested in an UIForm.";
    private static final String ERROR_INVALID_PARENT = "o:validateBean parent must be an instance of UIInput or UICommand.";
    private static final String WARN_UNDISPLAYED_VIOLATION = "o:validateBean could not display violation message '%s' for property path '%s'.";
    private static final String WARN_TOO_MANY_KEYWORDS = "o:validateBean showMessageFor '%s' has more than " + MAX_SHOWMESSAGEFOR_KEYWORDS
        + " keywords; only '%s' is used.";
    private static final String WARN_INVALID_COMBINATION = "o:validateBean showMessageFor '%s' is an invalid combination; only '%s' is used.";

    // Enums ----------------------------------------------------------------------------------------------------------

    private enum ValidateMethod {

        validateCopy,
        validateActual;

        public static ValidateMethod of(String name) {
            if (isEmpty(name)) {
                return validateCopy;
            }

            return valueOf(name);
        }

    }

    // Variables ------------------------------------------------------------------------------------------------------

    @FacesAttribute(
        description = "If specified, then only the given bean will be validated at class level. If unspecified, then only the bean properties bound to the in the current request processed/executed input fields will be validated \"as usual\"."
    )
    private ValueExpression value;

    @FacesAttribute(description = "A boolean value enabling page level determination of whether or not this validator is enabled.")
    private boolean disabled;

    @FacesAttribute(
        description = "Set the class level validation method, which can be either 'validateCopy' or 'validateActual'. Defaults to 'validateCopy'. This attribute is ignored when the 'value' attribute is unspecified."
    )
    private ValidateMethod method;

    @FacesAttribute(description = "A comma-separated list of validation groups. A validation group is a fully-qualified class name.")
    private String validationGroups;

    @FacesAttribute(
        description = "Set the bean copy strategy to use in case 'value' attribute is specified and the 'method' attribute is set (or defaulted) to 'validateCopy'. This attribute is ignored when the 'value' attribute is unspecified, or when the 'method' attribute is not set to 'validateCopy'."
    )
    private String copier;

    @FacesAttribute(
        description = "The identifier for which this validator should show the message. Defaults to \"@form\" which is the parent UIForm. Other available values are \"@all\", \"@invalid\", \"@global\" and \"@violating\". Any other space separated value will be treated as client ID of UI input component. Since OmniFaces 3.14.28, \"@violating\" can be followed by a space separated fallback, e.g. \"@violating @global\", which will be used for class level constraint violations and violations without a matching component."
    )
    private String showMessageFor;

    @FacesAttribute(
        description = "The faces message format. Any \"{0}\" placeholder will be substituted with the error message and any \"{1}\" placeholder will be substituted with the labels of all validated fields."
    )
    private String messageFormat;

    // Constructors ---------------------------------------------------------------------------------------------------

    /**
     * The tag constructor.
     *
     * @param config The tag config.
     */
    public ValidateBean(TagConfig config) {
        super(config);
    }

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * If the parent component has the <code>value</code> attribute or is an instance of {@link UICommand} or {@link UIInput} and is new and we're in the
     * restore view phase of a postback, then delegate to {@link #processValidateBean(FacesContext, UIComponent)}.
     *
     * @throws IllegalArgumentException When the <code>value</code> attribute is absent and the parent component is not an instance of {@link UICommand} or
     * {@link UIInput}.
     */
    @Override
    public void apply(FaceletContext context, UIComponent parent) throws IOException {
        if (getAttribute(VALUE_ATTRIBUTE) == null && !(parent instanceof UICommand) && !(parent instanceof UIInput)) {
            throw new IllegalArgumentException(ERROR_INVALID_PARENT);
        }

        var facesContext = context.getFacesContext();

        if (!isNew(parent) || !facesContext.isPostback() || facesContext.getCurrentPhaseId() != RESTORE_VIEW) {
            return;
        }

        value = getValueExpression(context, getAttribute(VALUE_ATTRIBUTE), Object.class);
        disabled = getBoolean(context, getAttribute("disabled"));
        method = ValidateMethod.of(getString(context, getAttribute("method")));
        validationGroups = getString(context, getAttribute("validationGroups"));
        copier = getString(context, getAttribute("copier"));
        showMessageFor = getString(context, getAttribute("showMessageFor"));
        messageFormat = getString(context, getAttribute("messageFormat"));

        // We can't use getCurrentForm() or hasInvokedSubmit() before the component is added to view, because the client ID isn't available.
        // Hence, we subscribe this check to after phase of restore view.
        subscribeToRequestAfterPhase(RESTORE_VIEW, () -> processValidateBean(facesContext, parent));
    }

    /**
     * Check if the given component has participated in submitting the current form or action and if so, then perform the bean validation depending on the
     * attributes set.
     *
     * @param context The involved faces context.
     * @param component The involved component.
     * @throws IllegalStateException When the parent form is missing.
     */
    protected void processValidateBean(FacesContext context, UIComponent component) {
        var form = component instanceof UIForm uiForm ? uiForm : getClosestParent(component, UIForm.class);

        if (form == null) {
            throw new IllegalStateException(ERROR_MISSING_FORM);
        }

        if (!form.equals(getCurrentForm(context)) || !(component instanceof UIForm) && !hasInvokedSubmit(context, component)) {
            return;
        }

        var showMessageForAndFallback = parseShowMessageFor(showMessageFor);

        Object bean = null;

        if (value != null) {
            var found = new Object[1];
            forEachComponent(context).fromRoot(form).invoke(target -> found[0] = value.getValue(getELContext()));
            bean = found[0];
        }

        if (bean == null) {
            validateForm();
            return;
        }

        if (!disabled) {
            if (method == ValidateMethod.validateActual) {
                validateActualBean(form, bean, showMessageForAndFallback);
            }
            else {
                validateCopiedBean(form, bean, showMessageForAndFallback);
            }
        }
    }

    /**
     * After update model values phase, validate actual bean. But don't proceed to render response on fail.
     */
    private void validateActualBean(UIForm form, Object bean, Entry<String, String> showMessageForAndFallback) {
        var validateActualBean = new ValidateBeanCallback() {

            @Override
            public void invoke() {
                var context = FacesContext.getCurrentInstance();
                validate(context, form, bean, getViolations(getProxiedInstance(unwrapIfNecessary(bean))), new HashSet<>(0), showMessageForAndFallback, false);
            }

        };

        subscribeToRequestAfterPhase(UPDATE_MODEL_VALUES, validateActualBean);
    }

    /**
     * Before validations phase of current request, collect all client IDs and bean properties.
     *
     * After validations phase of current request, collect all properties of invalid inputs, create a copy of the bean, set all collected properties there, then
     * validate copied bean and proceed to render response on fail. Violations of properties of invalid inputs are skipped, because these inputs already show
     * the message of their own validation. The validation of the copied bean can invalidate inputs as well, hence it starts only after every
     * <code>&lt;o:validateBean&gt;</code> in the form has collected its properties of invalid inputs.
     */
    private void validateCopiedBean(UIForm form, Object bean, Entry<String, String> showMessageForAndFallback) {
        var collectedClientIds = new HashSet<String>();
        var collectedProperties = new HashMap<PropertyPath, Object>();
        var invalidProperties = new ArrayList<Entry<Object, String>>();
        var actualBean = unwrapIfNecessary(bean);
        var knownBaseProperties = getBaseBeanPropertyPaths(actualBean, this::isValidAnnotationPresent);
        var collectingInputs = new ArrayList<UIInput>();
        var collectingValidator = new CollectingValidator(collectedClientIds, collectedProperties, knownBaseProperties);
        var collectBeanProperties = new ValidateBeanCallback() {

            @Override
            public void invoke() {
                var context = FacesContext.getCurrentInstance();
                forEachInputWithMatchingBase(
                    context, form, knownBaseProperties.keySet(),
                    input -> {
                        if (addCollectingValidatorIfAbsent(input, collectingValidator)) {
                            collectingInputs.add(input);
                        }
                    }
                );
            }

        };

        var collectInvalidProperties = new ValidateBeanCallback() {

            @Override
            public void invoke() {
                var context = FacesContext.getCurrentInstance();
                collectingInputs.forEach(input -> input.removeValidator(collectingValidator));

                if (context.isValidationFailed()) {
                    forEachInputWithMatchingBase(context, form, knownBaseProperties.keySet(), input -> addPropertyIfInvalid(context, input, invalidProperties));
                }
            }

        };

        var checkConstraints = new ValidateBeanCallback() {

            @Override
            public void invoke() {
                var context = FacesContext.getCurrentInstance();
                var copiedBean = getCopier(context, copier).copy(toProxylessInstance(actualBean));
                setBeanProperties(copiedBean, collectedProperties);
                var violations = getViolations(copiedBean);
                violations.removeIf(violation -> isAnyPropertyViolated(actualBean, violation, invalidProperties));
                validate(context, form, actualBean, violations, collectedClientIds, showMessageForAndFallback, true);
            }

        };

        subscribeToRequestBeforePhase(PROCESS_VALIDATIONS, collectBeanProperties);
        subscribeToRequestAfterPhase(PROCESS_VALIDATIONS, collectInvalidProperties);
        subscribeToRequestBeforePhase(PROCESS_VALIDATIONS, () -> subscribeToRequestAfterPhase(PROCESS_VALIDATIONS, checkConstraints));
    }

    /**
     * Returns true if the property associated with given getter method is annotated with {@link Valid}.
     */
    private boolean isValidAnnotationPresent(Method getter) {
        var proxylessGetter = getProxylessMethod(getter);

        if (proxylessGetter.isAnnotationPresent(Valid.class)) {
            return true;
        }

        var beanClass = proxylessGetter.getDeclaringClass();

        if (beanClass.isAnnotationPresent(Valid.class)) {
            return true;
        }

        var propertyName = Introspector.decapitalize(replacePrefix(getter.getName(), "get", ""));
        var property = stream(beanClass.getDeclaredFields()).filter(field -> field.getName().equals(propertyName)).findFirst().orElse(null);

        if (property == null) {
            return false;
        }

        if (property.isAnnotationPresent(Valid.class)) {
            return true;
        }

        if (property.getAnnotatedType() instanceof AnnotatedParameterizedType annotatedParameterizedType) {
            for (var type : annotatedParameterizedType.getAnnotatedActualTypeArguments()) {
                if (type.isAnnotationPresent(Valid.class)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Before validations phase of current request, subscribe the {@link BeanValidationEventListener} to validate the form based on groups.
     */
    private void validateForm() {
        var validateForm = new ValidateBeanCallback() {

            @Override
            public void invoke() {
                var listener = new BeanValidationEventListener(validationGroups, disabled);
                subscribeToViewEvent(PreValidateEvent.class, listener);
                subscribeToViewEvent(PostValidateEvent.class, listener);
            }

        };

        subscribeToRequestBeforePhase(PROCESS_VALIDATIONS, validateForm);
    }

    /**
     * Returns a modifiable set of all constraint violations of the given bean for the specified validation groups.
     */
    @SuppressWarnings({ "rawtypes" })
    private Set<ConstraintViolation<?>> getViolations(Object bean) {
        var groupClasses = new ArrayList<Class>();

        for (var group : csvToList(validationGroups)) {
            groupClasses.add(toClass(group));
        }

        return new LinkedHashSet<>(validateBean(bean, groupClasses.toArray(new Class[groupClasses.size()])));
    }

    private void validate(
        FacesContext context, UIForm form, Object actualBean, Set<ConstraintViolation<?>> violations, Set<String> clientIds,
        Entry<String, String> showMessageForAndFallback, boolean renderResponseOnFail
    )
    {
        if (!violations.isEmpty()) {
            var target = showMessageForAndFallback.getKey();

            if (SHOWMESSAGEFOR_VIOLATING.equals(target)) {
                invalidateInputsByPropertyPathAndShowMessages(
                    context, form, actualBean, violations, clientIds, showMessageForAndFallback.getValue(), messageFormat
                );
            }
            else if (target.charAt(0) != '@') {
                invalidateInputsByShowMessageForAndShowMessages(context, form, violations, target, messageFormat);
            }
            else {
                invalidateInputsByClientIdsAndShowMessages(context, form, violations, clientIds, target, messageFormat);
            }

            if (context.isValidationFailed() && renderResponseOnFail) {
                context.renderResponse();
            }
        }
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    /**
     * Returns the target of showMessageFor and the fallback of @violating, if any. There is only one target: either a keyword or a collection of client IDs.
     * Only @violating can be followed by a fallback, which is in turn one target. Any other combination is logged as warning and resolved to its first valid
     * part.
     */
    private static Entry<String, String> parseShowMessageFor(String showMessageFor) {
        if (isBlank(showMessageFor)) {
            return new SimpleEntry<>(DEFAULT_SHOWMESSAGEFOR, null);
        }

        var targets = asList(splitByWhitespace(showMessageFor.trim()));
        var targetAndFallback = resolveShowMessageFor(targets);
        var used = targetAndFallback.getValue() == null ? targetAndFallback.getKey() : targetAndFallback.getKey() + " " + targetAndFallback.getValue();

        if (targets.stream().filter(ValidateBean::isKeyword).count() > MAX_SHOWMESSAGEFOR_KEYWORDS) {
            logger.log(WARNING, () -> WARN_TOO_MANY_KEYWORDS.formatted(showMessageFor, used));
        }
        else if (!used.equals(String.join(" ", targets))) {
            logger.log(WARNING, () -> WARN_INVALID_COMBINATION.formatted(showMessageFor, used));
        }

        return targetAndFallback;
    }

    private static Entry<String, String> resolveShowMessageFor(List<String> targets) {
        if (!SHOWMESSAGEFOR_VIOLATING.equals(targets.get(0))) {
            return new SimpleEntry<>(resolveSingleTarget(targets), null);
        }

        var fallbacks = new ArrayList<>(targets.subList(1, targets.size()));
        fallbacks.removeIf(SHOWMESSAGEFOR_VIOLATING::equals);
        return new SimpleEntry<>(SHOWMESSAGEFOR_VIOLATING, fallbacks.isEmpty() ? null : resolveSingleTarget(fallbacks));
    }

    private static String resolveSingleTarget(List<String> targets) {
        return targets.stream().anyMatch(ValidateBean::isKeyword) ? targets.get(0) : String.join(" ", targets);
    }

    private static boolean isKeyword(String target) {
        return target.charAt(0) == '@';
    }

    private static void forEachInputWithMatchingBase(FacesContext context, UIComponent form, Set<Object> bases, String property, Consumer<UIInput> callback) {
        forEachComponent(context)
            .fromRoot(form)
            .ofTypes(UIInput.class)
            .withHints(SKIP_UNRENDERED/* , SKIP_ITERATION */) // SKIP_ITERATION fails in Apache EL (Tomcat 8.0.32 tested) but works in Oracle EL.
            .<UIInput>invoke(input -> {
                var valueExpression = input.getValueExpression(VALUE_ATTRIBUTE);

                if (valueExpression != null) {
                    var valueReference = getValueReference(context.getELContext(), valueExpression);
                    var referencedBase = valueReference.getBase();
                    var referencedProperty = valueReference.getProperty();

                    if (bases.contains(referencedBase) && (property == null || property.equals(referencedProperty))) {
                        callback.accept(input);
                    }
                    else if (property == null && referencedBase instanceof List && referencedProperty instanceof Integer) {
                        var referencedItem = ((List<?>) referencedBase).get((Integer) referencedProperty);

                        if (bases.contains(referencedItem)) {
                            callback.accept(input);
                        }
                    }
                }
            });
    }

    private static void forEachInputWithMatchingBase(FacesContext context, UIComponent form, Set<Object> bases, Consumer<UIInput> callback) {
        forEachInputWithMatchingBase(context, form, bases, null, callback);
    }

    private static boolean addCollectingValidatorIfAbsent(UIInput input, CollectingValidator collectingValidator) {
        if (asList(input.getValidators()).contains(collectingValidator)) {
            return false; // An iterating component such as ui:repeat reuses one and the same input for all of its rows, so it must be collected only once.
        }

        input.addValidator(collectingValidator);
        return true;
    }

    private static void addPropertyIfInvalid(FacesContext context, UIInput input, List<Entry<Object, String>> invalidProperties) {
        if (!input.isValid()) {
            var valueReference = getValueReference(context.getELContext(), input.getValueExpression(VALUE_ATTRIBUTE));
            invalidProperties.add(new SimpleEntry<>(valueReference.getBase(), String.valueOf(valueReference.getProperty())));
        }
    }

    private static boolean isAnyPropertyViolated(Object bean, ConstraintViolation<?> violation, List<Entry<Object, String>> properties) {
        return !properties.isEmpty() && resolveViolatedBasesAndProperties(bean, violation).stream().anyMatch(
            violated -> properties.stream().anyMatch(property -> property.getKey() == violated.getKey() && property.getValue().equals(violated.getValue()))
        );
    }

    /**
     * Returns the instance to which the given bean delegates when it is an intercept proxy which does not hold the state itself, such as in OpenWebBeans. The
     * proxy class then declares a field of the actual bean class. Returns the given bean itself when it is not a proxy or when it holds the state itself, such
     * as in Weld.
     */
    private static Object getProxiedInstance(Object bean) {
        if (!isProxy(bean)) {
            return bean;
        }

        var beanClass = unwrapIfNecessary(bean.getClass());

        try {
            for (var field : bean.getClass().getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && field.getType() == beanClass) {
                    field.setAccessible(true);
                    var proxiedInstance = field.get(bean);

                    if (proxiedInstance != null) {
                        return proxiedInstance;
                    }
                }
            }
        }
        catch (Exception ignore) {
            logger.log(FINEST, "Ignoring thrown exception; the proxy itself will be used instead.", ignore);
        }

        return bean;
    }

    /**
     * Returns an instance of the actual bean class with the same state when the given bean is an instance of a generated proxy class, such as an intercepted
     * CDI bean. This is the proxied instance if any, else a new instance with the same field values. A copy of a proxy misses the interceptor handler and is
     * therefore not usable. Returns the given bean itself when it is not a proxy or when the actual bean class cannot be instantiated or accessed.
     */
    private static Object toProxylessInstance(Object bean) {
        var proxiedInstance = getProxiedInstance(bean);

        if (!isProxy(proxiedInstance)) {
            return proxiedInstance;
        }

        var beanClass = unwrapIfNecessary(bean.getClass());

        try {
            var constructor = beanClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            var instance = constructor.newInstance();

            for (Class<?> type = beanClass; type != Object.class; type = type.getSuperclass()) {
                copyFields(type, bean, instance);
            }

            return instance;
        }
        catch (Exception ignore) {
            logger.log(FINEST, "Ignoring thrown exception; the proxy itself will be copied instead.", ignore);
            return bean;
        }
    }

    /**
     * Returns the method which is overridden by the given method when it is declared by a generated proxy class. Annotations and fields of the actual bean
     * class are not available via the proxy class. Returns the given method itself when it is not declared by a proxy class or when it does not override any
     * method.
     */
    private static Method getProxylessMethod(Method method) {
        var declaringClass = method.getDeclaringClass();

        if (!isProxy(declaringClass)) {
            return method;
        }

        try {
            return unwrapIfNecessary(declaringClass).getMethod(method.getName(), method.getParameterTypes());
        }
        catch (NoSuchMethodException ignore) {
            logger.log(FINEST, "Ignoring thrown exception; the method is declared by the proxy class only.", ignore);
            return method;
        }
    }

    private static void copyFields(Class<?> type, Object source, Object target) throws IllegalAccessException {
        for (var field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                modifyField(target, field, field.get(source));
            }
        }
    }

    private static Copier getCopier(FacesContext context, String copierName) {
        Copier copier = null;

        if (!isEmpty(copierName)) {
            var expressionResult = evaluateExpressionGet(context, copierName);

            if (expressionResult instanceof Copier expressionResultAsCopier) {
                copier = expressionResultAsCopier;
            }
            else if (expressionResult instanceof String expressionResultAsString) {
                copier = instance(expressionResultAsString);
            }
        }

        if (copier == null) {
            copier = new MultiStrategyCopier();
        }

        return copier;
    }

    private static void invalidateInputsByPropertyPathAndShowMessages(
        FacesContext context, UIForm form, Object bean, Set<ConstraintViolation<?>> violations,
        Set<String> clientIds, String fallback, String messageFormat
    )
    {
        var undisplayed = new HashSet<>(violations);

        for (var violation : violations) {
            invalidateFirstMatchingInputsAndShowMessage(context, form, bean, violation, fallback, messageFormat, undisplayed);
        }

        if (undisplayed.isEmpty()) {
            return;
        }

        if (fallback != null) {
            showFallbackMessages(context, form, undisplayed, clientIds, fallback, messageFormat);
        }
        else if (isDevelopment(context)) {
            for (var violation : undisplayed) {
                logger.log(WARNING, () -> WARN_UNDISPLAYED_VIOLATION.formatted(violation.getMessage(), violation.getPropertyPath()));
            }
        }
    }

    private static void invalidateFirstMatchingInputsAndShowMessage(
        FacesContext context, UIForm form, Object bean, ConstraintViolation<?> violation,
        String fallback, String messageFormat, Set<ConstraintViolation<?>> undisplayed
    )
    {
        for (var baseAndProperty : resolveViolatedBasesAndProperties(bean, violation)) {
            var property = baseAndProperty.getValue();

            if (property == null && fallback != null) {
                continue;
            }

            forEachInputWithMatchingBase(context, form, singleton(baseAndProperty.getKey()), property, input -> {
                context.validationFailed();
                input.setValid(false);
                var clientId = input.getClientId(context);
                addError(clientId, formatMessage(violation.getMessage(), getLabel(context, input), messageFormat));
                undisplayed.remove(violation);
            });

            if (!undisplayed.contains(violation)) {
                return;
            }
        }
    }

    private static void showFallbackMessages(
        FacesContext context, UIForm form, Set<ConstraintViolation<?>> violations,
        Set<String> clientIds, String fallback, String messageFormat
    )
    {
        if (fallback.charAt(0) != '@') {
            invalidateInputsByShowMessageForAndShowMessages(context, form, violations, fallback, messageFormat);
        }
        else if ("@all".equals(fallback)) {
            invalidateInputsByClientIdsAndShowMessages(context, form, violations, clientIds, fallback, messageFormat);
        }
        else {
            context.validationFailed();
            showMessages(context, form, violations, clientIds, null, fallback, messageFormat);
        }
    }

    private static void invalidateInputsByShowMessageForAndShowMessages(
        FacesContext context, UIForm form, Set<ConstraintViolation<?>> violations,
        String showMessageFor, String messageFormat
    )
    {
        for (var forId : splitByWhitespace(showMessageFor)) {
            var component = form.findComponent(forId);
            context.validationFailed();

            if (component instanceof UIInput input) {
                input.setValid(false);
            }

            var clientId = component.getClientId(context);
            addErrors(clientId, violations, getLabel(context, component), messageFormat);
        }
    }

    private static void invalidateInputsByClientIdsAndShowMessages(
        final FacesContext context, UIForm form, Set<ConstraintViolation<?>> violations,
        Set<String> clientIds, String showMessageFor, String messageFormat
    )
    {
        context.validationFailed();
        var labels = new StringBuilder();

        if (!clientIds.isEmpty()) {
            forEachComponent(context).fromRoot(form).havingIds(clientIds).<UIInput>invoke(input -> {
                input.setValid(false);

                if (!labels.isEmpty()) {
                    labels.append(", ");
                }

                labels.append(getLabel(context, input));
            });
        }

        showMessages(context, form, violations, clientIds, labels.toString(), showMessageFor, messageFormat);
    }

    private static void showMessages(
        FacesContext context, UIForm form, Set<ConstraintViolation<?>> violations, Set<String> clientIds, String labels,
        String showMessagesFor, String messageFormat
    )
    {
        if ("@form".equals(showMessagesFor)) {
            var formId = form.getClientId(context);
            addErrors(formId, violations, labels, messageFormat);
        }
        else if ("@all".equals(showMessagesFor)) {
            for (var clientId : clientIds) {
                addErrors(clientId, violations, labels, messageFormat);
            }
        }
        else if ("@global".equals(showMessagesFor)) {
            for (var violation : violations) {
                addGlobalError(formatMessage(violation.getMessage(), labels, messageFormat));
            }
        }
        else {
            for (var clientId : splitByWhitespace(showMessagesFor)) {
                addErrors(clientId, violations, labels, messageFormat);
            }
        }
    }

    private static void addErrors(String clientId, Set<ConstraintViolation<?>> violations, String labels, String messageFormat) {
        for (var violation : violations) {
            addError(clientId, formatMessage(violation.getMessage(), labels, messageFormat));
        }
    }

    private static String formatMessage(String message, String label, String messageFormat) {
        if (!isEmpty(label)) {
            var pattern = messageFormat;

            if (pattern == null) {
                var messageBundle = getMessageBundle();

                if (messageBundle != null && messageBundle.containsKey(BeanValidator.MESSAGE_ID)) {
                    pattern = messageBundle.getString(BeanValidator.MESSAGE_ID);
                }
            }

            if (pattern != null) {
                return format(pattern, message, label);
            }
        }

        return message;
    }

    // Nested classes -------------------------------------------------------------------------------------------------

    private static final class CollectingValidator implements Validator<Object> {

        private final Set<String> collectedClientIds;
        private final Map<PropertyPath, Object> collectedProperties;
        private final Map<Object, PropertyPath> knownBaseProperties;

        public CollectingValidator(
            Set<String> collectedClientIds, Map<PropertyPath, Object> collectedProperties,
            Map<Object, PropertyPath> knownBaseProperties
        )
        {
            this.collectedClientIds = collectedClientIds;
            this.collectedProperties = collectedProperties;
            this.knownBaseProperties = knownBaseProperties;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void validate(FacesContext context, UIComponent component, Object value) {
            var valueExpression = component.getValueExpression(VALUE_ATTRIBUTE);

            if (valueExpression != null) {
                collectedClientIds.add(component.getClientId(context));
                var valueReference = getValueReference(context.getELContext(), valueExpression);
                var property = (Comparable<? extends Serializable>) valueReference.getProperty();
                var basePath = knownBaseProperties.get(valueReference.getBase());
                var path = basePath != null ? basePath.with(property) : PropertyPath.of(property);
                collectedProperties.put(path, value);
            }
        }

    }

    // Callbacks ------------------------------------------------------------------------------------------------------

    private abstract static class ValidateBeanCallback implements Runnable {

        @Override
        public void run() {
            try {
                invoke();
            }
            catch (Exception e) {
                // Explicitly log since exceptions in PhaseListeners will be largely swallowed and ignored by Faces runtime.
                logger.log(SEVERE, "Exception occured while doing validation.", e);

                // Set validation failed and proceed to render response.
                validationFailed();
                renderResponse();

                throw new FacesException(e); // Rethrow, but Faces runtime will do little with it.
            }

        }

        public abstract void invoke();

    }

}
