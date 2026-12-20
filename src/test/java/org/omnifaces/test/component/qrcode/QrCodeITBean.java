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
package org.omnifaces.test.component.qrcode;

import java.io.Serializable;
import java.net.URI;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class QrCodeITBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String value;

    public void set(String value) {
        this.value = value;
    }

    public void clear() {
        value = null;
    }

    public String getValue() {
        return value;
    }

    public URI getUri() {
        return URI.create("https://example.com/uri");
    }

    public String getErrorCorrection() {
        return "Q";
    }

}
