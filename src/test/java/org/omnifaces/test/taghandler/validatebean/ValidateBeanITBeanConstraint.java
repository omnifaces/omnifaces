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

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

@Constraint(validatedBy = ValidateBeanITBeanConstraint.Validator.class)
@Target(TYPE)
@Retention(RUNTIME)
public @interface ValidateBeanITBeanConstraint {

    String message() default "invalidBean";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidateBeanITBeanConstraint, ValidateBeanITConstrainedBean> {

        @Override
        public boolean isValid(ValidateBeanITConstrainedBean bean, ConstraintValidatorContext context) {
            return bean.getNumber1() == null || bean.getNumber2() == null || bean.getNumber1() < bean.getNumber2();
        }

    }

}
