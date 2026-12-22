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
package org.omnifaces.test.component.viewaction;

import java.util.ListResourceBundle;
import java.util.Map;
import java.util.ResourceBundle;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

@Named
@RequestScoped
public class ViewActionITBean {

    private static final String REDIRECT = "ViewActionITTarget?faces-redirect=true&from=";

    public String submit() {
        return REDIRECT + "method";
    }

    public String getSubmit() {
        return REDIRECT + "getter";
    }

    public String getOutcome() {
        return REDIRECT + "property";
    }

    public ResourceBundle getBundle() {
        return new OutcomeBundle();
    }

    public Map<String, String> getMap() {
        return Map.of("home", REDIRECT + "map");
    }

    public static class OutcomeBundle extends ListResourceBundle {

        @Override
        protected Object[][] getContents() {
            return new Object[][] { { "home", REDIRECT + "bundle" } };
        }

    }

}
