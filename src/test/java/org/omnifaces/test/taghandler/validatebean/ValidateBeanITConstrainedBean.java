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

import static org.omnifaces.util.Messages.addGlobalInfo;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;

@Named
@RequestScoped
@ValidateBeanITBeanConstraint
public class ValidateBeanITConstrainedBean {

    @NotNull(message = "notNull", groups = ValidateBeanITValidationGroup.class)
    private Integer number1;

    @Max(value = 10, groups = ValidateBeanITValidationGroup.class, message = "group")
    private Integer number2;

    @Valid
    private ValidateBeanITEntity entity;

    @PostConstruct
    public void init() {
        entity = new ValidateBeanITEntity();
    }

    public void action() {
        addGlobalInfo("actionSuccess");
    }

    public Integer getNumber1() {
        return number1;
    }

    public void setNumber1(Integer number1) {
        this.number1 = number1;
    }

    public Integer getNumber2() {
        return number2;
    }

    public void setNumber2(Integer number2) {
        this.number2 = number2;
    }

    public ValidateBeanITEntity getEntity() {
        return entity;
    }

}
