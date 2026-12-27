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

import static java.util.Collections.unmodifiableMap;
import static org.omnifaces.config.OmniFaces.OMNIFACES_LIBRARY_NAME;
import static org.omnifaces.config.OmniFaces.OMNIFACES_SCRIPT_NAME;
import static org.omnifaces.resourcehandler.DefaultResourceHandler.RES_NOT_FOUND;
import static org.omnifaces.util.Components.VALUE_ATTRIBUTE;
import static org.omnifaces.util.FacesLocal.createResource;
import static org.omnifaces.util.Renderers.writeAttributes;
import static org.omnifaces.util.Renderers.writeIdAttributeIfNecessary;
import static org.omnifaces.util.Utils.coalesce;
import static org.omnifaces.util.Utils.isEmpty;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import jakarta.el.ValueExpression;
import jakarta.faces.application.Application;
import jakarta.faces.application.Resource;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.html.HtmlGraphicImage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import org.omnifaces.cdi.GraphicImageBean;
import org.omnifaces.config.OmniFaces;
import org.omnifaces.el.ExpressionInspector;
import org.omnifaces.el.MethodReference;
import org.omnifaces.resourcehandler.DefaultResourceHandler;
import org.omnifaces.resourcehandler.DynamicResource;
import org.omnifaces.resourcehandler.GraphicResource;
import org.omnifaces.resourcehandler.GraphicResourceHandler;
import org.omnifaces.util.Faces;
import org.omnifaces.util.State;

/**
 * <p>
 * The <code>&lt;o:graphicImage&gt;</code> is a component that extends the standard <code>&lt;h:graphicImage&gt;</code> with support for referencing an
 * {@link InputStream} or <code>byte[]</code> property in the <code>value</code> attribute, optionally as a data URI.
 *
 * <h2>Data URI</h2>
 * <p>
 * Set <code>dataURI</code> attribute to <code>true</code> in order to render image in <a href="https://en.wikipedia.org/wiki/Data_URI_scheme">data URI
 * format</a>.
 *
 * <pre>
 * &lt;o:graphicImage name="icon.png" dataURI="true" /&gt; &lt;!-- Faces resource as data URI --&gt;
 * &lt;o:graphicImage value="#{bean.icon}" dataURI="true" /&gt; &lt;!-- byte[]/InputStream property as data URI --&gt;
 * </pre>
 * <p>
 * This basically renders the image inline in HTML output immediately during Faces render response phase. This approach is very useful for a "preview" feature
 * of uploaded images and works also in combination with view scoped beans. This approach is however <em>not</em> recommended for "permanent" and/or "large"
 * images as it doesn't offer the browser any opportunity to cache the images for reuse, ~10KB would typically be the max even less so if there are more such
 * images on the same page.
 *
 * <h2>Image streaming</h2>
 * <p>
 * When not rendered as data URI, the {@link InputStream} or <code>byte[]</code> property <strong>must</strong> point to a <em>stateless</em>
 * <code>&#64;</code>{@link GraphicImageBean} or <code>@Named @ApplicationScoped</code> bean. The property will namely be evaluated at the moment the browser
 * requests the image content based on the URL as specified in HTML <code>&lt;img src&gt;</code>, which is usually a different request than the one which
 * rendered the Faces page. E.g.
 *
 * <pre>
 * &#64;Named
 * &#64;RequestScoped
 * public class Bean {
 *
 *     private List&lt;Image&gt; images; // Image class should NOT have "content" property, or at least it be lazy loaded.
 *
 *     &#64;Inject
 *     private ImageService service;
 *
 *     &#64;PostConstruct
 *     public void init() {
 *         images = service.list();
 *     }
 *
 *     public List&lt;Image&gt; getImages() {
 *         return images;
 *     }
 *
 * }
 * </pre>
 *
 * <pre>
 * &#64;GraphicImageBean
 * public class Images {
 *
 *     &#64;Inject
 *     private ImageService service;
 *
 *     public byte[] get(Long id) {
 *         return service.getContent(id);
 *     }
 *
 * }
 * </pre>
 *
 * <pre>
 * &lt;ui:repeat value="#{bean.images}" var="image"&gt;
 *     &lt;o:graphicImage value="#{images.get(image.id)}" /&gt;
 * &lt;/ui:repeat&gt;
 * </pre>
 * <p>
 * A <code>@RequestScoped</code> and <code>@SessionScoped</code> bean would theoretically work, but this is wrong design (a servlet is inherently also
 * application scoped and stateless, not without reason). A <code>@ViewScoped</code> wouldn't work because the image request doesn't share the Faces view state.
 * <p>
 * In case the property is a method expression taking arguments, each of those arguments will be converted to a string HTTP request parameter and back to actual
 * objects using the converters registered by class as available via {@link Application#createConverter(Class)}. So, most of standard types like {@link Long}
 * are already implicitly supported. In case you need to supply a custom object as argument for some reason, you need to explicitly register a converter for it
 * yourself via <code>&#64;FacesConverter(forClass)</code>.
 *
 * <h2>Caching</h2>
 * <p>
 * In case your "image" entity supports it, you can also supply the "last modified" property which will be used in the <code>ETag</code> and
 * <code>Last-Modified</code> headers and in <code>If-Modified-Since</code> checks, hereby improving browser caching. The <code>lastModified</code> attribute
 * supports both {@link Date} and {@link Long} as timestamp in milliseconds.
 *
 * <pre>
 * &lt;ui:repeat value="#{bean.images}" var="image"&gt;
 *     &lt;o:graphicImage value="#{images.get(image.id)}" lastModified="#{image.lastModified}" /&gt;
 * &lt;/ui:repeat&gt;
 * </pre>
 * <p>
 * When unspecified, then the "default resource maximum age" as set in either the Mojarra specific context parameter
 * <code>com.sun.faces.defaultResourceMaxAge</code> or MyFaces specific context parameter <code>org.apache.myfaces.RESOURCE_MAX_TIME_EXPIRES</code> will be
 * used, else a default of 1 week will be assumed.
 *
 * <h2>Image types</h2>
 * <p>
 * When rendered as data URI, the content type will be guessed based on content header. So far, WEBP, JPEG, PNG, GIF, ICO, SVG, BMP and TIFF are recognized. If
 * the content header is unrecognized, or when the image is rendered as regular image source, then the content type will default to <code>"image"</code> without
 * any subtype. This should work for most images in most browsers. This may however fail on newer images or in older browsers. In that case, you can explicitly
 * specify the image type via the <code>type</code> attribute which must represent a valid image file extension. E.g.
 *
 * <pre>
 * &lt;o:graphicImage value="#{images.get(image.id)}" type="svg" /&gt;
 * </pre>
 * <p>
 * The content type will be resolved via {@link Faces#getMimeType(String)}. You can add unrecognized ones as <code>&lt;mime-mapping&gt;</code> in
 * <code>web.xml</code>. The content type must start with <code>image/</code>. E.g.
 *
 * <pre>
 * &lt;mime-mapping&gt;
 *     &lt;extension&gt;svg&lt;/extension&gt;
 *     &lt;mime-type&gt;image/svg+xml&lt;/mime-type&gt;
 * &lt;/mime-mapping&gt;
 * </pre>
 *
 * <h2>SVG view modes</h2>
 * <p>
 * When serving a SVG image, you can use <code>fragment</code> attribute to trigger <a href="https://www.w3.org/TR/SVG/linking.html#LinksIntoSVG">SVG view
 * modes</a> (beware of <a href="https://caniuse.com/#feat=svg-fragment">browser support</a>). E.g.
 *
 * <pre>
 * &lt;o:graphicImage value="#{images.get(image.id)}" type="svg" fragment="svgView(viewBox(0,50,200,200))" /&gt;
 * </pre>
 *
 * <h2>Lazy loading</h2>
 * <p>
 * Since OmniFaces 3.10, you can set the <code>lazy</code> attribute to <code>true</code> to indicate that the referenced image should only be loaded when the
 * window is finished loading and the image is visible in the viewport.
 *
 * <pre>
 * &lt;o:graphicImage ... lazy="true" /&gt;
 * </pre>
 * <p>
 * This attribute is <strong>ignored</strong> when the <code>dataURI</code> attribute is set to <code>true</code>.
 *
 * <h2>Design notes</h2>
 * <p>
 * The bean class name and method name will end up in the image source URL. Although this is technically harmless and not tamperable by hackers, you might want
 * to choose a "sensible" class and method name for this purpose.
 * <p>
 * Like <code>&lt;h:graphicImage&gt;</code>, the <code>value</code> attribute is <strong>ignored</strong> when the <code>name</code> attribute is specified (for
 * Faces resources). And, the <code>value</code> attribute of <code>&lt;o:graphicImage&gt;</code> does <strong>not</strong> support URLs anymore. For that, just
 * keep using <code>&lt;h:graphicImage&gt;</code> or even plain <code>&lt;img&gt;</code>.
 *
 * @author Bauke Scholtz
 * @since 2.0
 * @see GraphicImageBean
 * @see GraphicResource
 * @see DynamicResource
 * @see GraphicResourceHandler
 * @see DefaultResourceHandler
 * @see ExpressionInspector
 * @see MethodReference
 */
@FacesComponent(value = GraphicImage.COMPONENT_TYPE, namespace = OmniFaces.OMNIFACES_NAMESPACE)
@ResourceDependency(library = OMNIFACES_LIBRARY_NAME, name = OMNIFACES_SCRIPT_NAME, target = "head") // Specifically GraphicImage.ts.
public class GraphicImage extends HtmlGraphicImage {

    // Constants ------------------------------------------------------------------------------------------------------

    /** The component type, which is {@value org.omnifaces.component.output.GraphicImage#COMPONENT_TYPE}. */
    public static final String COMPONENT_TYPE = "org.omnifaces.component.output.GraphicImage";

    /** Attribute names inherited from superclass. */
    protected static final Map<String, String> ATTRIBUTE_NAMES = collectAttributeNames();

    private static final String ERROR_MISSING_VALUE = "o:graphicImage 'name' or 'value' attribute must be specified.";

    private enum PropertyKeys {
        // Cannot be uppercased. They have to exactly match the attribute names.
        name,
        library,
        type,
        fragment,
        lastModified,
        dataURI,
        lazy;
    }

    // Variables ------------------------------------------------------------------------------------------------------

    private final State state = new State(getStateHelper());

    // Constructors ---------------------------------------------------------------------------------------------------

    /**
     * Constructs the GraphicImage component.
     */
    public GraphicImage() {
        setRendererType(null);
    }

    // Actions --------------------------------------------------------------------------------------------------------

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        ResponseWriter writer = context.getResponseWriter();
        writer.startElement("img", this);
        writeIdAttributeIfNecessary(writer, this);
        String src = getSrc(context);

        if (isLazy() && !isDataURI()) {
            writer.writeAttribute("src", "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg'/%3E", null);
            writer.writeAttribute("data-src", src, "value");
            writer.writeAttribute("data-lazy", "true", "lazy");
        }
        else {
            // h:graphicImage uses writeURIAttribute(), but it kills URL fragment identifiers, so we use writeAttribute() instead.
            writer.writeAttribute("src", src, "value");
        }

        writeAttributes(writer, this, GraphicImage.ATTRIBUTE_NAMES);
    }

    @Override
    public void encodeEnd(FacesContext context) throws IOException {
        ResponseWriter writer = context.getResponseWriter();
        writer.endElement("img");
    }

    /**
     * Returns the URL needed for the 'src' attribute.
     *
     * @param context The involved faces context.
     * @return The URL needed for the 'src' attribute.
     * @throws IOException When something fails at I/O level.
     */
    protected String getSrc(FacesContext context) throws IOException {
        var name = getName();
        boolean dataURI = isDataURI();

        Resource resource;

        if (name != null) {
            resource = createGraphicResourceByName(context, name, dataURI);
        }
        else {
            ValueExpression value = getValueExpression(VALUE_ATTRIBUTE);

            if (value != null) {
                resource = createGraphicResourceByValue(context, value, dataURI);
            }
            else {
                throw new IllegalArgumentException(ERROR_MISSING_VALUE);
            }
        }

        if (resource == null) {
            return RES_NOT_FOUND;
        }

        String url = context.getExternalContext().encodeResourceURL(resource.getRequestPath());
        var fragment = getFragment();

        if (dataURI || isEmpty(fragment)) {
            return url;
        }

        return url + (fragment.charAt(0) == '#' ? "" : "#") + fragment;
    }

    private Resource createGraphicResourceByName(FacesContext context, String name, boolean dataURI) throws IOException {
        var library = getLibrary();
        Resource resource = createResource(context, library, name);

        if (resource != null && dataURI && resource.getContentType().startsWith("image")) {
            resource = new GraphicResource(resource.getInputStream(), resource.getContentType());
        }

        return resource;
    }

    private Resource createGraphicResourceByValue(FacesContext context, ValueExpression value, boolean dataURI) {
        var type = getType();

        if (dataURI) {
            return new GraphicResource(value.getValue(context.getELContext()), type);
        }
        else {
            return GraphicResource.create(context, value, type, getLastModified());
        }
    }

    // Attribute getters/setters --------------------------------------------------------------------------------------

    /**
     * Returns an empty string as default value instead of <code>null</code>, so that the attribute is always rendered, as mandated by HTML5.
     */
    @Override
    public String getAlt() {
        return coalesce(super.getAlt(), "");
    }

    /**
     * Returns the resource name of the resource. Works the same way as on {@code <h:graphicImage>}. When this attribute is specified, 'value', 'type' and
     * 'lastModified' attributes are ignored.
     *
     * @return The resource name.
     */
    public String getName() {
        return state.get(PropertyKeys.name);
    }

    /**
     * Sets the resource name of the resource. Works the same way as on {@code <h:graphicImage>}. When this attribute is specified, 'value', 'type' and
     * 'lastModified' attributes are ignored.
     *
     * @param name The resource name.
     */
    public void setName(String name) {
        state.put(PropertyKeys.name, name);
    }

    /**
     * Returns the resource library name of the resource. Works the same way as on {@code <h:graphicImage>}. This attribute is only used when 'name' attribute
     * is specified.
     *
     * @return The resource library name.
     */
    public String getLibrary() {
        return state.get(PropertyKeys.library);
    }

    /**
     * Sets the resource library name of the resource. Works the same way as on {@code <h:graphicImage>}. This attribute is only used when 'name' attribute is
     * specified.
     *
     * @param library The resource library name.
     */
    public void setLibrary(String library) {
        state.put(PropertyKeys.library, library);
    }

    /**
     * Returns the image type, represented as file extension. E.g. "webp", "jpg", "png", "gif", "ico", "svg", "bmp", "tiff", etc. This attribute is ignored when
     * 'name' attribute is specified.
     *
     * @return The image type.
     */
    public String getType() {
        return state.get(PropertyKeys.type);
    }

    /**
     * Sets the image type, represented as file extension. E.g. "webp", "jpg", "png", "gif", "ico", "svg", "bmp", "tiff", etc. This attribute is ignored when
     * 'name' attribute is specified.
     *
     * @param type The image type.
     */
    public void setType(String type) {
        state.put(PropertyKeys.type, type);
    }

    /**
     * Returns the URL fragment identifier, which will be appended to generated resource URL. This is particularly useful with SVG images with view modes. The
     * value does not necessarily need to start with '#', this will be checked. This attribute is ignored when 'dataURI' attribute is set to 'true'.
     *
     * @return The URL fragment identifier.
     */
    public String getFragment() {
        return state.get(PropertyKeys.fragment);
    }

    /**
     * Sets the URL fragment identifier, which will be appended to generated resource URL. This is particularly useful with SVG images with view modes. The
     * value does not necessarily need to start with '#', this will be checked. This attribute is ignored when 'dataURI' attribute is set to 'true'.
     *
     * @param fragment The URL fragment identifier.
     */
    public void setFragment(String fragment) {
        state.put(PropertyKeys.fragment, fragment);
    }

    /**
     * Returns the "last modified" timestamp, can be either a {@link Long}, or {@link Date}, or {@link String} which is parseable as {@link Long}. This
     * attribute is ignored when 'name' attribute is specified or when 'dataURI' attribute is set to 'true'.
     *
     * @return The "last modified" timestamp.
     */
    public Object getLastModified() {
        return state.get(PropertyKeys.lastModified);
    }

    /**
     * Sets the "last modified" timestamp, can be either a {@link Long}, or {@link Date}, or {@link String} which is parseable as {@link Long}. This attribute
     * is ignored when 'name' attribute is specified or when 'dataURI' attribute is set to 'true'.
     *
     * @param lastModified The "last modified" timestamp.
     */
    public void setLastModified(Object lastModified) {
        state.put(PropertyKeys.lastModified, lastModified);
    }

    /**
     * Returns whether or not to render image in data URI format.
     *
     * @return Whether or not to render image in data URI format.
     * @since 3.10
     */
    public boolean isDataURI() {
        return state.get(PropertyKeys.dataURI, false);
    }

    /**
     * Sets whether or not to render image in data URI format.
     *
     * @param dataURI Whether or not to render image in data URI format.
     * @since 3.10.1
     */
    public void setDataURI(boolean dataURI) {
        state.put(PropertyKeys.dataURI, dataURI);
    }

    /**
     * Returns whether or not to lazily load image.
     *
     * @return Whether or not to lazily load image.
     * @since 3.10
     */
    public boolean isLazy() {
        return state.get(PropertyKeys.lazy, false);
    }

    /**
     * Sets whether or not to lazily load image.
     *
     * @param lazy Whether or not to lazily load image.
     * @since 3.10
     */
    public void setLazy(boolean lazy) {
        state.put(PropertyKeys.lazy, lazy);
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static Map<String, String> collectAttributeNames() {
        var propertyKeys = HtmlGraphicImage.PropertyKeys.values();
        var attributeNames = new HashMap<String, String>(propertyKeys.length, 1);

        for (var propertyKey : propertyKeys) {
            var name = propertyKey.name();
            attributeNames.put(name, "styleClass".equals(name) ? "class" : propertyKey.toString());
        }

        return unmodifiableMap(attributeNames);
    }

}
