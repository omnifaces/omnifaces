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
package org.omnifaces.component.output;

import static org.omnifaces.util.QrCodes.MODULE_WIDTH;
import static org.omnifaces.util.QrCodes.encode;
import static org.omnifaces.util.QrCodes.getWidthWithQuietZone;
import static org.omnifaces.util.QrCodes.toSvgPath;
import static org.omnifaces.util.Renderers.writeAttribute;
import static org.omnifaces.util.Renderers.writeIdAttributeIfNecessary;
import static org.omnifaces.util.Utils.isEmpty;

import java.io.IOException;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import org.omnifaces.config.OmniFaces;
import org.omnifaces.filter.CacheControlFilter;
import org.omnifaces.util.QrCodes;
import org.omnifaces.util.QrCodes.ErrorCorrection;
import org.omnifaces.util.State;

/**
 * <p>
 * The <code>&lt;o:qrCode&gt;</code> is a component which renders the given value as a QR code, in an inline SVG image.
 * <p>
 * The image is part of the page itself. There is no second request and no JavaScript.
 *
 * <h2>Usage</h2>
 *
 * <pre>
 * &lt;o:qrCode value="https://example.com" alt="Link to example.com" /&gt;
 * &lt;o:qrCode value="#{bean.ticketCode}" alt="Your ticket" errorCorrection="H" styleClass="ticket" /&gt;
 * </pre>
 * <p>
 * The <code>value</code> is the text to encode. Any other object is converted by its {@link Object#toString()}. The text is encoded as UTF-8. An
 * {@link IllegalArgumentException} is thrown when it does not fit in a QR code. The most is 2953 bytes with error correction level <code>L</code>, 2331 with
 * <code>M</code>, 1663 with <code>Q</code> and 1273 with <code>H</code>, and one byte less when the text has non-ASCII characters.
 * <p>
 * The <code>alt</code> is the text for screen readers. When it is absent, then the image is hidden from screen readers.
 * <p>
 * Here is an example for the MFA setup of an authenticator app. The user can also type the secret, e.g. when the page is opened on the phone itself. See also
 * the section about secrets below.
 *
 * <pre>
 * &lt;p&gt;Scan this QR code with your authenticator app:&lt;/p&gt;
 * &lt;o:qrCode value="#{mfaSetup.uri}" alt="QR code for your authenticator app" /&gt;
 * &lt;p&gt;Or enter this key: &lt;code&gt;#{mfaSetup.secret}&lt;/code&gt;&lt;/p&gt;
 * </pre>
 *
 * <pre>
 * &#64;Named
 * &#64;RequestScoped
 * public class MfaSetup {
 *
 *     &#64;Inject
 *     private UserService userService;
 *
 *     private String uri;
 *     private String secret;
 *
 *     &#64;PostConstruct
 *     public void init() {
 *         User user = userService.getCurrentUser();
 *         secret = user.getTotpSecret(); // In Base32.
 *         uri = "otpauth://totp/Example:" + Utils.encodeURI(user.getEmail()) + "?secret=" + secret + "&amp;issuer=Example";
 *     }
 *
 *     public String getUri() {
 *         return uri;
 *     }
 *
 *     public String getSecret() {
 *         return secret;
 *     }
 *
 * }
 * </pre>
 *
 * <h2>Error correction</h2>
 * <p>
 * The <code>errorCorrection</code> is how much of the QR code may be damaged or covered: <code>L</code> (about 7%), <code>M</code> (about 15%, the default),
 * <code>Q</code> (about 25%) or <code>H</code> (about 30%). A higher level gives a QR code with more and thus smaller modules. The default is fine for a
 * screen. Consider a higher level when the page will be printed.
 *
 * <h2>Size</h2>
 * <p>
 * Each module is by default 4 pixels wide, so a longer value gives a larger image. You can set any other size by CSS without loss of quality.
 *
 * <pre>
 * .ticket {
 *     width: 10em;
 *     height: 10em;
 * }
 * </pre>
 * <p>
 * The light border of 4 modules is part of the QR code, because a scanner needs it to find the code.
 *
 * <h2>Colors</h2>
 * <p>
 * The modules are by default black on a white background, also on a dark page. The background includes the light border. You can set other colors by CSS on the
 * <code>path</code> and the <code>rect</code>. A CSS border on the component itself is drawn around the light border.
 *
 * <pre>
 * .ticket {
 *     border: 1px solid gray;
 * }
 * .ticket rect { &#47;* Background. *&#47;
 *     fill: #ffffe0;
 * }
 * .ticket path { &#47;* Modules. *&#47;
 *     fill: navy;
 * }
 * </pre>
 * <p>
 * Keep the modules clearly darker than the background, because not every scanner can read light modules on a dark background.
 *
 * <h2>Ajax</h2>
 * <p>
 * The component can be updated by ajax on its own <code>id</code>. When the value is <code>null</code> or empty, then an invisible placeholder is rendered, so
 * that a next ajax update can find it, and an ajax update which clears the value also removes the QR code from the page.
 *
 * <h2>Secrets</h2>
 * <p>
 * The value is only sent to the browser, as part of the page. When the <code>value</code> attribute is an EL expression, then the component does not store the
 * value anywhere. This makes it suitable for a secret, such as the <code>otpauth://</code> URI for an authenticator app. A value which is set by
 * {@link #setValue(Object)} becomes part of the view state.
 * <p>
 * The browser may however cache the page, and thus also the secret. Map the {@link CacheControlFilter} without <code>expires</code> on such a page, so that the
 * browser is told not to store it.
 *
 * <pre>
 * &lt;filter&gt;
 *     &lt;filter-name&gt;noCache&lt;/filter-name&gt;
 *     &lt;filter-class&gt;org.omnifaces.filter.CacheControlFilter&lt;/filter-class&gt;
 * &lt;/filter&gt;
 * &lt;filter-mapping&gt;
 *     &lt;filter-name&gt;noCache&lt;/filter-name&gt;
 *     &lt;url-pattern&gt;/mfa.xhtml&lt;/url-pattern&gt;
 * &lt;/filter-mapping&gt;
 * </pre>
 *
 * @author Bauke Scholtz
 * @since 5.6
 * @see QrCodes
 * @see CacheControlFilter
 * @see OutputFamily
 */
@FacesComponent(value = QrCode.COMPONENT_TYPE, namespace = OmniFaces.OMNIFACES_NAMESPACE)
public class QrCode extends OutputFamily {

    // Public constants -----------------------------------------------------------------------------------------------

    /** The component type, which is {@value org.omnifaces.component.output.QrCode#COMPONENT_TYPE}. */
    public static final String COMPONENT_TYPE = "org.omnifaces.component.output.QrCode";

    // Private constants ----------------------------------------------------------------------------------------------

    private static final String ERROR_INVALID_ERROR_CORRECTION = "o:qrCode 'errorCorrection' attribute must be one of L, M, Q or H. Encountered an invalid value of '%s'.";

    private enum PropertyKeys {
        // Cannot be uppercased. They have to exactly match the attribute names.
        value,
        errorCorrection,
        alt,
        style,
        styleClass;
    }

    // Variables ------------------------------------------------------------------------------------------------------

    private final State state = new State(getStateHelper());

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * Returns <code>false</code>.
     */
    @Override
    public boolean getRendersChildren() {
        return false;
    }

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        super.encodeBegin(context);

        if (!isRendered()) {
            return;
        }

        var value = getValue();
        var text = value == null ? null : value.toString();
        var modules = isEmpty(text) ? null : encode(text, getErrorCorrection());
        var writer = context.getResponseWriter();
        writer.startElement("svg", this);
        writeIdAttributeIfNecessary(writer, this);

        if (modules == null) {
            writeSize(writer, 0);
            writer.writeAttribute("aria-hidden", "true", null);
        }
        else {
            encodeModules(writer, modules);
        }
    }

    @Override
    public void encodeEnd(FacesContext context) throws IOException {
        if (isRendered()) {
            context.getResponseWriter().endElement("svg");
        }

        super.encodeEnd(context);
    }

    private void encodeModules(ResponseWriter writer, boolean[][] modules) throws IOException {
        var width = getWidthWithQuietZone(modules);
        var alt = getAlt();

        writeAttribute(writer, this, PropertyKeys.style.name());
        writeAttribute(writer, this, PropertyKeys.styleClass.name(), "class");

        if (isEmpty(alt)) {
            writer.writeAttribute("aria-hidden", "true", null);
        }
        else {
            writer.writeAttribute("role", "img", null);
            writer.writeAttribute("aria-label", alt, PropertyKeys.alt.name());
        }

        writer.writeAttribute("viewBox", "0 0 " + width + " " + width, null);
        writeSize(writer, width * MODULE_WIDTH);
        writer.writeAttribute("shape-rendering", "crispEdges", null);

        writer.startElement("rect", null);
        writeSize(writer, width);
        writer.writeAttribute("fill", "#fff", null);
        writer.endElement("rect");

        writer.startElement("path", null);
        writer.writeAttribute("d", toSvgPath(modules), null);
        writer.endElement("path");
    }

    private static void writeSize(ResponseWriter writer, int size) throws IOException {
        writer.writeAttribute("width", size, null);
        writer.writeAttribute("height", size, null);
    }

    // Attribute getters/setters --------------------------------------------------------------------------------------

    /**
     * Returns the value to encode.
     *
     * @return The value to encode.
     */
    public Object getValue() {
        return state.get(PropertyKeys.value);
    }

    /**
     * Sets the value to encode. When it is <code>null</code> or empty, then only an invisible placeholder is rendered.
     *
     * @param value The value to encode.
     */
    public void setValue(Object value) {
        state.put(PropertyKeys.value, value);
    }

    /**
     * Returns the error correction level. Defaults to <code>M</code>.
     *
     * @return The error correction level.
     */
    public ErrorCorrection getErrorCorrection() {
        Object errorCorrection = state.get(PropertyKeys.errorCorrection, ErrorCorrection.M);

        try {
            return ErrorCorrection.valueOf(errorCorrection.toString());
        }
        catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(ERROR_INVALID_ERROR_CORRECTION.formatted(errorCorrection), e);
        }
    }

    /**
     * Sets the error correction level: <code>L</code>, <code>M</code>, <code>Q</code> or <code>H</code>. This is how much of the QR code may be damaged or
     * covered, about 7%, 15%, 25% or 30%. Defaults to <code>M</code>.
     *
     * @param errorCorrection The error correction level.
     */
    public void setErrorCorrection(ErrorCorrection errorCorrection) {
        state.put(PropertyKeys.errorCorrection, errorCorrection);
    }

    /**
     * Returns the text for screen readers.
     *
     * @return The text for screen readers.
     */
    public String getAlt() {
        return state.get(PropertyKeys.alt);
    }

    /**
     * Sets the text for screen readers. When it is absent, then the image is hidden from screen readers.
     *
     * @param alt The text for screen readers.
     */
    public void setAlt(String alt) {
        state.put(PropertyKeys.alt, alt);
    }

    /**
     * Returns the CSS style of the SVG element.
     *
     * @return The CSS style of the SVG element.
     */
    public String getStyle() {
        return state.get(PropertyKeys.style);
    }

    /**
     * Sets the CSS style of the SVG element.
     *
     * @param style The CSS style of the SVG element.
     */
    public void setStyle(String style) {
        state.put(PropertyKeys.style, style);
    }

    /**
     * Returns the CSS style class of the SVG element.
     *
     * @return The CSS style class of the SVG element.
     */
    public String getStyleClass() {
        return state.get(PropertyKeys.styleClass);
    }

    /**
     * Sets the CSS style class of the SVG element.
     *
     * @param styleClass The CSS style class of the SVG element.
     */
    public void setStyleClass(String styleClass) {
        state.put(PropertyKeys.styleClass, styleClass);
    }

}
