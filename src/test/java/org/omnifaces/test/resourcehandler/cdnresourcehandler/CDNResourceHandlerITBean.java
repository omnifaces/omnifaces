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
package org.omnifaces.test.resourcehandler.cdnresourcehandler;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import org.omnifaces.util.Faces;

@Named("cdnSettings")
@RequestScoped
public class CDNResourceHandlerITBean {

    private boolean disabled;
    private int checks;

    public boolean isDisabled() {
        checks++;
        return disabled || Faces.isDevelopment();
    }

    public int countChecks(String library, String name) {
        int before = checks;
        Faces.createResource(library, name);
        return checks - before;
    }

    public String urlWithCdnDisabled(String name) {
        disabled = true;

        try {
            return Faces.createResource("cdn", name).getRequestPath();
        }
        finally {
            disabled = false;
        }
    }

}
