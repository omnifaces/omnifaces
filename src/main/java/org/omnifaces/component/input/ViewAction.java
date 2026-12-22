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
package org.omnifaces.component.input;

import static jakarta.faces.view.facelets.FaceletContext.FACELET_CONTEXT_KEY;
import static org.omnifaces.util.Messages.addFlashGlobalWarn;
import static org.omnifaces.util.Utils.isEmpty;

import java.io.IOException;
import java.util.Map;
import java.util.ResourceBundle;

import jakarta.el.ELContext;
import jakarta.el.MethodExpression;
import jakarta.el.MethodInfo;
import jakarta.el.MethodNotFoundException;
import jakarta.el.PropertyNotFoundException;
import jakarta.el.ValueExpression;
import jakarta.el.ValueReference;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIViewAction;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.ExternalContextWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.FacesContextWrapper;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.FacesEvent;

import org.omnifaces.config.OmniFaces;
import org.omnifaces.util.State;

/**
 * <p>
 * The <code>&lt;o:viewAction&gt;</code> is a component that extends the standard <code>&lt;f:viewAction&gt;</code> and changes the <code>if</code> attribute to
 * be evaluated during <code>INVOKE_APPLICATION</code> phase instead of the <code>APPLY_REQUEST_VALUES</code> phase. This allows developers to let the
 * <code>if</code> attribute check the converted and validated model values before performing the view action, which results in much more intuitive behavior.
 * <p>
 * In below example, the <code>FooConverter</code> may convert a non-null parameter to <code>null</code> without causing a validation or conversion error, and
 * the intent is to redirect the current page to <code>otherpage.xhtml</code> when the converted result is <code>null</code>.
 *
 * <pre>
 * &lt;f:viewParam name="foo" value="#{bean.foo}" converter="fooConverter" /&gt;
 * &lt;f:viewAction action="otherpage" if="#{bean.foo eq null}" /&gt;
 * </pre>
 * <p>
 * This is however not possible with standard <code>&lt;f:viewAction&gt;</code> as it evaluates the <code>if</code> attribute already before the conversion has
 * taken place. This component solves that by postponing the evaluation of the <code>if</code> attribute to the <code>INVOKE_APPLICATION</code> phase.
 *
 * <pre>
 * &lt;f:viewParam name="foo" value="#{bean.foo}" converter="fooConverter" /&gt;
 * &lt;o:viewAction action="otherpage" if="#{bean.foo eq null}" /&gt;
 * </pre>
 * <p>
 * Only when you set <code>immediate="true"</code>, then it will behave the same as the standard <code>&lt;f:viewAction&gt;</code>.
 *
 * <h2>Postbacks</h2>
 * <p>
 * Like the standard <code>&lt;f:viewAction&gt;</code>, it is by default not invoked on postbacks, because its <code>onPostback</code> attribute defaults to
 * <code>false</code>. Set <code>onPostback="true"</code> to invoke it on postbacks as well. It then runs in the same <code>INVOKE_APPLICATION</code> phase as
 * the action of the submitted command, right before it.
 *
 * <h2>Usage</h2>
 * <p>
 * You can use it the same way as <code>&lt;f:viewAction&gt;</code>, you only need to change <code>f:</code> to <code>o:</code>.
 *
 * <pre>
 * &lt;o:viewAction action="otherpage" if="#{bean.property eq null}" /&gt;
 * </pre>
 *
 * <h2>Messaging</h2>
 * <p>
 * You can use the <code>message</code> attribute to add a global flash warning message.
 *
 * <pre>
 * &lt;o:viewAction ... message="Please use a valid link from within the site" /&gt;
 * </pre>
 * <p>
 * Note that the message will only be shown when the redirect has actually taken place. The support was added in OmniFaces 3.2.
 *
 * <h2>Value expression as action</h2>
 * <p>
 * The <code>action</code> attribute also accepts a property of an object which evaluates to the outcome, such as a resource bundle key or a bean property, in
 * the form of <code>#{base.property}</code> or <code>#{base['key']}</code>.
 *
 * <pre>
 * &lt;o:viewAction action="#{outcomes.home}" if="#{bean.property eq null}" /&gt;
 * </pre>
 * <p>
 * An action method always takes precedence. The expression is only evaluated as a value when there is no such method. When the property, bundle key or map key
 * does not exist either, then a <code>MethodNotFoundException</code> is thrown. This is specific to <code>&lt;o:viewAction&gt;</code>. The standard
 * <code>&lt;f:viewAction&gt;</code> and the command components only accept an action method or a literal outcome. The support was added in OmniFaces 5.6.
 *
 * @author Bauke Scholtz
 * @since 2.2
 */
@FacesComponent(value = ViewAction.COMPONENT_TYPE, namespace = OmniFaces.OMNIFACES_NAMESPACE)
public class ViewAction extends UIViewAction {

    // Constants ------------------------------------------------------------------------------------------------------

    /** The component type, which is {@value org.omnifaces.component.input.ViewAction#COMPONENT_TYPE}. */
    public static final String COMPONENT_TYPE = "org.omnifaces.component.input.ViewAction";

    enum PropertyKeys {
        // Cannot be uppercased. They have to exactly match the attribute names.
        message
    }

    // Variables ------------------------------------------------------------------------------------------------------

    private final State state = new State(getStateHelper());

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * Only broadcast the action event when {@link UIViewAction#isRendered()} returns <code>true</code>. The default implementation will always broadcast. The
     * {@link UIViewAction#isRendered()} is by default only considered during {@link #decode(jakarta.faces.context.FacesContext)}.
     * <p>
     * If the action event performs any redirect, then add any {@link #getMessage()} as a global flash warning message.
     */
    @Override
    public void broadcast(FacesEvent event) {
        if (super.isRendered()) {
            String message = getMessage();
            super.broadcast(isEmpty(message) ? event : new RedirectMessageEvent(event, message));
        }
    }

    private static class RedirectMessageEvent extends ActionEvent {

        private static final long serialVersionUID = 1L;

        private final FacesEvent wrapped;
        private final String message;

        public RedirectMessageEvent(FacesEvent wrapped, String message) {
            super(wrapped.getComponent());
            this.wrapped = wrapped;
            this.message = message;
        }

        @Override
        public FacesContext getFacesContext() {
            return new RedirectMessageFacesContext(wrapped.getFacesContext(), message);
        }

    }

    private static class RedirectMessageFacesContext extends FacesContextWrapper {

        private final String message;

        public RedirectMessageFacesContext(FacesContext wrapped, String message) {
            super(wrapped);
            this.message = message;
        }

        @Override
        public ExternalContext getExternalContext() {
            return new RedirectMessageExternalContext(getWrapped().getExternalContext(), message);
        }

    }

    private static class RedirectMessageExternalContext extends ExternalContextWrapper {

        private final String message;

        public RedirectMessageExternalContext(ExternalContext wrapped, String message) {
            super(wrapped);
            this.message = message;
        }

        @Override
        public void redirect(String url) throws IOException {
            addFlashGlobalWarn(message);
            super.redirect(url);
        }

    }

    /**
     * Invokes the action method, or evaluates the same expression as a value when there is no such method. When there is no such property, bundle key or map
     * key either, then the original {@link MethodNotFoundException} is thrown.
     */
    private static class ValueFallbackMethodExpression extends MethodExpression {

        private static final long serialVersionUID = 1L;

        private final MethodExpression method;
        private final ValueExpression value;

        public ValueFallbackMethodExpression(MethodExpression method, ValueExpression value) {
            this.method = method;
            this.value = value;
        }

        @Override
        public Object invoke(ELContext context, Object[] params) {
            try {
                return method.invoke(context, params);
            }
            catch (MethodNotFoundException methodNotFound) {
                try {
                    if (isMissingKey(value.getValueReference(context))) {
                        throw new PropertyNotFoundException("Key not found: " + getExpressionString());
                    }

                    return value.getValue(context);
                }
                catch (PropertyNotFoundException | MethodNotFoundException valueNotFound) {
                    methodNotFound.addSuppressed(valueNotFound);
                    throw methodNotFound;
                }
            }
        }

        private static boolean isMissingKey(ValueReference reference) {
            if (reference == null) {
                return false;
            }

            var base = reference.getBase();
            var key = reference.getProperty();

            if (base instanceof ResourceBundle bundle) {
                return !bundle.containsKey(key.toString());
            }

            return base instanceof Map<?, ?> map && !map.containsKey(key);
        }

        @Override
        public MethodInfo getMethodInfo(ELContext context) {
            return method.getMethodInfo(context);
        }

        @Override
        public String getExpressionString() {
            return method.getExpressionString();
        }

        @Override
        public boolean isLiteralText() {
            return method.isLiteralText();
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof ValueFallbackMethodExpression other && method.equals(other.method);
        }

        @Override
        public int hashCode() {
            return method.hashCode();
        }

    }

    // Getters/setters ------------------------------------------------------------------------------------------------

    /**
     * Sets the action expression. If it is not a literal outcome, then it may also reference a property which evaluates to the outcome. An action method takes
     * precedence over a property.
     */
    @Override
    public void setActionExpression(MethodExpression actionExpression) {
        super.setActionExpression(
            actionExpression == null || actionExpression.isLiteralText()
                ? actionExpression
                : new ValueFallbackMethodExpression(actionExpression, createValueExpression(actionExpression.getExpressionString()))
        );
    }

    /**
     * Returns <code>true</code> if the <code>immediate="true"</code> attribute is <strong>not</strong> set, otherwise delegate to super, hereby maintaining the
     * original behavior of <code>immediate="true"</code>.
     */
    @Override
    public boolean isRendered() {
        return !isImmediate() || super.isRendered();
    }

    /**
     * Returns the global flash warning message to be shown in the redirected page.
     *
     * @return The global flash warning message to be shown in the redirected page.
     * @since 3.2
     */
    public String getMessage() {
        return state.get(PropertyKeys.message);
    }

    /**
     * Sets the global flash warning message to be shown in the redirected page.
     *
     * @param message The global flash warning message to be shown in the redirected page.
     * @since 3.2
     */
    public void setMessage(String message) {
        state.put(PropertyKeys.message, message);
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    /**
     * The value expression must be created with the Facelet context when available, so that it captures the Facelets variables such as <code>ui:param</code>.
     */
    private static ValueExpression createValueExpression(String expression) {
        var context = FacesContext.getCurrentInstance();
        var faceletContext = (ELContext) context.getAttributes().get(FACELET_CONTEXT_KEY);
        var elContext = faceletContext != null ? faceletContext : context.getELContext();
        return context.getApplication().getExpressionFactory().createValueExpression(elContext, expression, Object.class);
    }

}
