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
package org.omnifaces.resourcehandler;

import static jakarta.servlet.http.HttpServletResponse.SC_NOT_FOUND;
import static jakarta.servlet.http.HttpServletResponse.SC_NOT_MODIFIED;
import static java.util.logging.Level.FINE;
import static org.omnifaces.facesviews.FacesViews.isMultiViewsEnabled;
import static org.omnifaces.util.Faces.getInitParameter;
import static org.omnifaces.util.Faces.getMapping;
import static org.omnifaces.util.Faces.getRequestContextPath;
import static org.omnifaces.util.Faces.getServletContext;
import static org.omnifaces.util.Faces.isPrefixMapping;
import static org.omnifaces.util.FacesLocal.getRequestURI;
import static org.omnifaces.util.Utils.coalesce;
import static org.omnifaces.util.Utils.csvToList;
import static org.omnifaces.util.Utils.stream;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map.Entry;
import java.util.logging.Logger;

import jakarta.faces.application.Resource;
import jakarta.faces.application.ResourceHandler;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.webapp.FacesServlet;

import org.omnifaces.util.FacesLocal;
import org.omnifaces.util.Hacks;

/**
 * <p>
 * This {@link ResourceHandler} implementation allows the developer to map Faces resources on an URL pattern of
 * <code>/jakarta.faces.resource/*</code> (basically, the value of {@link ResourceHandler#RESOURCE_IDENTIFIER}) without
 * the need for an additional {@link FacesServlet} prefix or suffix URL pattern in the default produced resource URLs,
 * such as <code>/jakarta.faces.resource/faces/css/style.css</code> or
 * <code>/jakarta.faces.resource/css/style.css.xhtml</code>. This resource handler will produce unmapped URLs like
 * <code>/jakarta.faces.resource/css/style.css</code>. This has the major advantage that the developer don't need the
 * <code>#{resource}</code> EL expression anymore in order to properly reference relative URLs to images in CSS files.
 * <p>
 * So, given the following folder structure,
 * <pre>
 * WebContent
 *  `-- resources
 *       `-- css
 *            |-- images
 *            |    `-- background.png
 *            `-- style.css
 * </pre>
 * <p>And the following CSS file reference (note: the <code>library</code> is <strong>not</strong> supported by the
 * <code>UnmappedResourceHandler</code>! this is a technical limitation, just exclusively use <code>name</code>):
 * <pre>
 * &lt;h:outputStylesheet name="css/style.css" /&gt;
 * </pre>
 * <p>you can in <code>css/style.css</code> just use:
 * <pre>
 * body {
 *     background: url("images/background.png");
 * }
 * </pre>
 * <p>instead of
 * <pre>
 * body {
 *     background: url("#{resource['css/images/background.png']}");
 * }
 * </pre>
 * <p>
 * This has in turn the advantage that you don't need to modify the background image or font face URLs in CSS files from
 * 3rd party libraries such as Twitter Bootstrap, FontAwesome, etcetera.
 *
 * <h2>Installation</h2>
 * <p>
 * To get it to run, this handler needs be registered as follows in <code>faces-config.xml</code>:
 * <pre>
 * &lt;application&gt;
 *     &lt;resource-handler&gt;org.omnifaces.resourcehandler.UnmappedResourceHandler&lt;/resource-handler&gt;
 * &lt;/application&gt;
 * </pre>
 * <p>
 * And the {@link FacesServlet} needs to have an additional mapping <code>/jakarta.faces.resource/*</code> in
 * <code>web.xml</code>. You can just add it as a new <code>&lt;url-pattern&gt;</code> entry to the existing mapping
 * of the {@link FacesServlet}. For example, assuming that you've already a mapping on <code>*.xhtml</code>:
 * <pre>
 * &lt;servlet-mapping&gt;
 *     ...
 *     &lt;url-pattern&gt;*.xhtml&lt;/url-pattern&gt;
 *     &lt;url-pattern&gt;/jakarta.faces.resource/*&lt;/url-pattern&gt;
 * &lt;/servlet-mapping&gt;
 * </pre>
 *
 * <h2>CombinedResourceHandler</h2>
 * <p>
 * If you're also using the {@link CombinedResourceHandler} or any other custom resource handler, then you need to
 * ensure that this is in <code>faces-config.xml</code> declared <strong>before</strong> the
 * <code>UnmappedResourceHandler</code>. Thus, like so:
 * <pre>
 * &lt;application&gt;
 *     &lt;resource-handler&gt;org.omnifaces.resourcehandler.CombinedResourceHandler&lt;/resource-handler&gt;
 *     &lt;resource-handler&gt;org.omnifaces.resourcehandler.UnmappedResourceHandler&lt;/resource-handler&gt;
 * &lt;/application&gt;
 * </pre>
 * <p>
 * Otherwise the combined resource handler will still produce mapped URLs. In essence, the one which is later
 * registered wraps the previously registered one.
 *
 * <h2>Excluded resources</h2>
 * <p>
 * Resources whose name ends with one of the extensions in {@link ResourceHandler#RESOURCE_EXCLUDES_PARAM_NAME}
 * (default {@link ResourceHandler#RESOURCE_EXCLUDES_DEFAULT_VALUE}) are not served, the same as with the default
 * resource handler.
 *
 * @author Bauke Scholtz
 * @since 1.4
 * @see RemappedResource
 * @see DefaultResourceHandler
 */
public class UnmappedResourceHandler extends DefaultResourceHandler {

    // Constants ------------------------------------------------------------------------------------------------------

    private static final Logger logger = Logger.getLogger(UnmappedResourceHandler.class.getName());

    // Properties -----------------------------------------------------------------------------------------------------

    private final List<String> excludedExtensions;

    // Constructors ---------------------------------------------------------------------------------------------------

    /**
     * Creates a new instance of this unmapped resource handler which wraps the given resource handler.
     * @param wrapped The resource handler to be wrapped.
     */
    public UnmappedResourceHandler(ResourceHandler wrapped) {
        super(wrapped);
        excludedExtensions = csvToList(coalesce(getInitParameter(RESOURCE_EXCLUDES_PARAM_NAME), RESOURCE_EXCLUDES_DEFAULT_VALUE), " ");
    }

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * If the given resource is not <code>null</code>, then decorate it as an unmapped resource.
     */
    @Override
    public Resource decorateResource(Resource resource) {
        if (resource == null) {
            return resource;
        }

        String path = fixMyFacesMultiViewsPrefixMappingIfNecessary(resource.getRequestPath());
        return isResourceRequest(path) ? new RemappedResource(resource, unmapRequestPath(path)) : resource;
    }

    @Override
    public boolean isResourceRequest(FacesContext context) {
        return isResourceRequest(getRequestURI(context)) || super.isResourceRequest(context);
    }

    @Override
    public void handleResourceRequest(FacesContext context) throws IOException {
        Resource resource = createResource(context);

        if (resource == null) {
            super.handleResourceRequest(context);
            return;
        }

        ExternalContext externalContext = context.getExternalContext();

        if (!resource.userAgentNeedsUpdate(context)) {
            externalContext.setResponseStatus(SC_NOT_MODIFIED);
            return;
        }

        InputStream inputStream = null;

        try {
            inputStream = resource.getInputStream();
        }
        catch (Exception resourceNameIsProbablyInvalid) {
            logger.log(FINE, "Ignoring thrown exception; this can only be caused by a spoofed request.", resourceNameIsProbablyInvalid);
        }

        if (inputStream == null) {
            externalContext.setResponseStatus(SC_NOT_FOUND);
            return;
        }

        externalContext.setResponseContentType(resource.getContentType());

        for (Entry<String, String> header : resource.getResponseHeaders().entrySet()) {
            externalContext.setResponseHeader(header.getKey(), header.getValue());
        }

        stream(inputStream, externalContext.getResponseOutputStream());
    }

    // Helpers --------------------------------------------------------------------------------------------------------

    private static boolean isResourceRequest(String path) {
        return path.startsWith(getRequestContextPath() + RESOURCE_IDENTIFIER);
    }

    private static String fixMyFacesMultiViewsPrefixMappingIfNecessary(String path) {
        if (!(Hacks.isMyFacesUsed() && isMultiViewsEnabled(getServletContext()) && isPrefixMapping())) {
            return path;
        }

        int resourceIdentifierIndex = path.indexOf(RESOURCE_IDENTIFIER);

        if (resourceIdentifierIndex > -1) {
            String contextPath = getRequestContextPath();

            if (path.startsWith(contextPath)) {
                String resourcePath = contextPath + RESOURCE_IDENTIFIER;

                if (!path.startsWith(resourcePath)) {
                    return resourcePath + path.substring(resourceIdentifierIndex);
                }
            }
        }

        return path;
    }

    private static String unmapRequestPath(String path) {
        String mapping = getMapping();

        if (isPrefixMapping(mapping)) {
            return path.replaceFirst(mapping, "");
        }
        else if (path.contains("?")) {
            return path.replace(mapping + "?", "?");
        }
        else if (path.endsWith(mapping)) {
            return path.substring(0, path.length() - mapping.length());
        }
        else {
            return path;
        }
    }

    private Resource createResource(FacesContext context) {
        if (Hacks.isPrimeFacesDynamicResourceRequest(context)) {
            return null;
        }

        String pathInfo = context.getExternalContext().getRequestPathInfo();
        String resourceName = (pathInfo != null) ? pathInfo.substring(1) : "";

        if (resourceName.isEmpty() || isExcluded(resourceName)) {
            return null;
        }

        String libraryName = context.getExternalContext().getRequestParameterMap().get("ln");
        return FacesLocal.createResource(context, libraryName, resourceName);
    }

    private boolean isExcluded(String resourceName) {
        for (String excludedExtension : excludedExtensions) {
            if (resourceName.endsWith(excludedExtension)) {
                return true;
            }
        }

        return false;
    }

}
