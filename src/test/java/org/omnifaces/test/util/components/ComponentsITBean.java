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
package org.omnifaces.test.util.components;

import static java.util.stream.Collectors.toList;

import java.io.IOException;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.component.UIViewRoot;
import jakarta.inject.Named;

import org.omnifaces.util.Components;
import org.omnifaces.util.Faces;

@Named
@RequestScoped
public class ComponentsITBean {

    private List<String> expressions;
    private List<Object> buildViewResources;
    private List<Object> currentViewResources;

    public void submit() {
        expressions = Components.getActionExpressionsAndListeners(Components.getCurrentActionSource());
    }

    public void addScriptResource() {
        Components.addScriptResource("omnifaces", "omnifaces.js");
    }

    public void buildView() throws IOException {
        buildViewResources = getResourceNames(Components.buildView("/ComponentsITBuildView.xhtml"));
        Faces.getApplication().createComponent("org.primefaces.component.InputMask");
        currentViewResources = getResourceNames(Faces.getViewRoot());
    }

    public List<String> getExpressions() {
        return expressions;
    }

    public List<Object> getBuildViewResources() {
        return buildViewResources;
    }

    public List<Object> getCurrentViewResources() {
        return currentViewResources;
    }

    private static List<Object> getResourceNames(UIViewRoot view) {
        return view.getComponentResources(Faces.getContext()).stream()
            .map(resource -> resource.getAttributes().get("name"))
            .collect(toList());
    }

}
