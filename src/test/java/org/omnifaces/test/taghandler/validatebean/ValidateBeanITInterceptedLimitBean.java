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
package org.omnifaces.test.taghandler.validatebean;

import static org.omnifaces.util.Faces.isValidationFailed;
import static org.omnifaces.util.Messages.addGlobalInfo;
import static org.omnifaces.util.Messages.addGlobalWarn;

import java.io.Serializable;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotNull;

@Named
@RequestScoped
@ValidateBeanITInterceptedBean.Intercepted
@ValidateBeanITLimitConstraint
public class ValidateBeanITInterceptedLimitBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer number;

    @NotNull(message = "limitNotNull")
    private Integer limit;

    @PostConstruct
    public void init() {
        limit = 10;
    }

    public void action() {
        if (isValidationFailed()) {
            addGlobalWarn(" actionValidationFailed");
        }
        else {
            addGlobalInfo("actionSuccess");
        }
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public Integer getLimit() {
        return limit;
    }

}
