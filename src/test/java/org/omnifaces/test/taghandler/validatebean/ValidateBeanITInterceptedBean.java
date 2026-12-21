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
import static org.omnifaces.util.Messages.addGlobalInfo;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InterceptorBinding;
import jakarta.interceptor.InvocationContext;
import jakarta.validation.Valid;

@Named
@RequestScoped
@ValidateBeanITInterceptedBean.Intercepted
public class ValidateBeanITInterceptedBean {

    @Valid
    private ValidateBeanITEntity entity;

    @PostConstruct
    public void init() {
        entity = new ValidateBeanITEntity();
    }

    public void action() {
        addGlobalInfo("actionSuccess");
    }

    public ValidateBeanITEntity getEntity() {
        return entity;
    }

    @InterceptorBinding
    @Target(TYPE)
    @Retention(RUNTIME)
    public @interface Intercepted {
        //
    }

    @Intercepted
    @Interceptor
    @Priority(Interceptor.Priority.APPLICATION)
    public static class PassthroughInterceptor {

        @AroundInvoke
        public Object proceed(InvocationContext context) throws Exception {
            return context.proceed();
        }

    }

}
