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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.OmniFacesIT.FacesConfig.withMessageBundle;
import static org.openqa.selenium.Keys.TAB;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfSystemProperty;
import org.omnifaces.test.OmniFacesIT;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ValidateBeanIT extends OmniFacesIT {

    @FindBy(id = "messages")
    private WebElement messages;

    @FindBy(id = "validateByCommand:input")
    private WebElement input;

    @FindBy(id = "validateByCommand:validateDefaultByCommand")
    private WebElement validateDefaultByCommand;

    @FindBy(id = "validateByCommand:validateGroupByCommand")
    private WebElement validateGroupByCommand;

    @FindBy(id = "validateByCommand:validateDefaultAndGroupByCommand")
    private WebElement validateDefaultAndGroupByCommand;

    @FindBy(id = "validateByCommand:validateDisabledByCommand")
    private WebElement validateDisabledByCommand;

    @FindBy(id = "validateByInput:validateDefaultByInput")
    private WebElement validateDefaultByInput;

    @FindBy(id = "validateByInput:validateGroupByInput")
    private WebElement validateGroupByInput;

    @FindBy(id = "validateByInput:validateDefaultAndGroupByInput")
    private WebElement validateDefaultAndGroupByInput;

    @FindBy(id = "validateByInput:validateDisabledByInput")
    private WebElement validateDisabledByInput;

    @FindBy(id = "validateDefaultWithMessageForViolating:input")
    private WebElement validateDefaultWithMessageForViolatingInput;

    @FindBy(id = "validateDefaultWithMessageForViolating:inputMessage")
    private WebElement validateDefaultWithMessageForViolatingInputMessage;

    @FindBy(id = "validateDefaultWithMessageForViolating:inputMessages")
    private WebElement validateDefaultWithMessageForViolatingInputMessages;

    @FindBy(id = "validateDefaultWithMessageForViolating:formMessage")
    private WebElement validateDefaultWithMessageForViolatingFormMessage;

    @FindBy(id = "validateDefaultWithMessageForViolating:command")
    private WebElement validateDefaultWithMessageForViolatingCommand;

    @FindBy(id = "validateDefaultWithMessageForViolatingAndForm:input")
    private WebElement validateDefaultWithMessageForViolatingAndFormInput;

    @FindBy(id = "validateDefaultWithMessageForViolatingAndForm:inputMessage")
    private WebElement validateDefaultWithMessageForViolatingAndFormInputMessage;

    @FindBy(id = "validateDefaultWithMessageForViolatingAndForm:formMessage")
    private WebElement validateDefaultWithMessageForViolatingAndFormFormMessage;

    @FindBy(id = "validateDefaultWithMessageForViolatingAndForm:command")
    private WebElement validateDefaultWithMessageForViolatingAndFormCommand;

    @FindBy(id = "validateConstrainedBean:number1")
    private WebElement validateConstrainedBeanNumber1;

    @FindBy(id = "validateConstrainedBean:number2")
    private WebElement validateConstrainedBeanNumber2;

    @FindBy(id = "validateConstrainedBean:command")
    private WebElement validateConstrainedBeanCommand;

    @FindBy(id = "validateConstrainedBeanRequired:number2")
    private WebElement validateConstrainedBeanRequiredNumber2;

    @FindBy(id = "validateConstrainedBeanRequired:command")
    private WebElement validateConstrainedBeanRequiredCommand;

    @FindBy(id = "validateConstrainedBeanNested:number1")
    private WebElement validateConstrainedBeanNestedNumber1;

    @FindBy(id = "validateConstrainedBeanNested:number2")
    private WebElement validateConstrainedBeanNestedNumber2;

    @FindBy(id = "validateConstrainedBeanNested:command")
    private WebElement validateConstrainedBeanNestedCommand;

    @FindBy(id = "validateConstrainedBeanTwice:number1")
    private WebElement validateConstrainedBeanTwiceNumber1;

    @FindBy(id = "validateConstrainedBeanTwice:number2")
    private WebElement validateConstrainedBeanTwiceNumber2;

    @FindBy(id = "validateConstrainedBeanTwice:command")
    private WebElement validateConstrainedBeanTwiceCommand;

    @FindBy(id = "validateConstrainedBeanTwiceFailing:number1")
    private WebElement validateConstrainedBeanTwiceFailingNumber1;

    @FindBy(id = "validateConstrainedBeanTwiceFailing:number2")
    private WebElement validateConstrainedBeanTwiceFailingNumber2;

    @FindBy(id = "validateConstrainedBeanTwiceFailing:command")
    private WebElement validateConstrainedBeanTwiceFailingCommand;

    @FindBy(id = "validateInterceptedBeanNested:number1")
    private WebElement validateInterceptedBeanNestedNumber1;

    @FindBy(id = "validateInterceptedBeanNested:number2")
    private WebElement validateInterceptedBeanNestedNumber2;

    @FindBy(id = "validateInterceptedBeanNested:command")
    private WebElement validateInterceptedBeanNestedCommand;

    @FindBy(id = "validateInterceptedBeanState:number")
    private WebElement validateInterceptedBeanStateNumber;

    @FindBy(id = "validateInterceptedBeanState:command")
    private WebElement validateInterceptedBeanStateCommand;

    @FindBy(id = "validateInterceptedBeanStateActual:number")
    private WebElement validateInterceptedBeanStateActualNumber;

    @FindBy(id = "validateInterceptedBeanStateActual:command")
    private WebElement validateInterceptedBeanStateActualCommand;

    @FindBy(id = "validateClassLevelDefault:number1")
    private WebElement validateClassLevelDefaultNumber1;

    @FindBy(id = "validateClassLevelDefault:number2")
    private WebElement validateClassLevelDefaultNumber2;

    @FindBy(id = "validateClassLevelDefault:command")
    private WebElement validateClassLevelDefaultCommand;

    @FindBy(id = "validateClassLevelActual:number1")
    private WebElement validateClassLevelActualNumber1;

    @FindBy(id = "validateClassLevelActual:number2")
    private WebElement validateClassLevelActualNumber2;

    @FindBy(id = "validateClassLevelActual:command")
    private WebElement validateClassLevelActualCommand;

    @FindBy(id = "validateClassLevelByCopier:number1")
    private WebElement validateClassLevelByCopierNumber1;

    @FindBy(id = "validateClassLevelByCopier:number2")
    private WebElement validateClassLevelByCopierNumber2;

    @FindBy(id = "validateClassLevelByCopier:command")
    private WebElement validateClassLevelByCopierCommand;

    @FindBy(id = "validateClassLevelWithMessageFormat:number1")
    private WebElement validateClassLevelWithMessageFormatNumber1;

    @FindBy(id = "validateClassLevelWithMessageFormat:number2")
    private WebElement validateClassLevelWithMessageFormatNumber2;

    @FindBy(id = "validateClassLevelWithMessageFormat:globalMessage")
    private WebElement validateClassLevelWithMessageFormatMessage;

    @FindBy(id = "validateClassLevelWithMessageFormat:command")
    private WebElement validateClassLevelWithMessageFormatCommand;

    @FindBy(id = "validateClassLevelWithMessageForForm:number1")
    private WebElement validateClassLevelWithMessageForFormNumber1;

    @FindBy(id = "validateClassLevelWithMessageForForm:number2")
    private WebElement validateClassLevelWithMessageForFormNumber2;

    @FindBy(id = "validateClassLevelWithMessageForForm:formMessage")
    private WebElement validateClassLevelWithMessageForFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForForm:command")
    private WebElement validateClassLevelWithMessageForFormCommand;

    @FindBy(id = "validateClassLevelWithBlankMessageFor:number1")
    private WebElement validateClassLevelWithBlankMessageForNumber1;

    @FindBy(id = "validateClassLevelWithBlankMessageFor:number2")
    private WebElement validateClassLevelWithBlankMessageForNumber2;

    @FindBy(id = "validateClassLevelWithBlankMessageFor:formMessage")
    private WebElement validateClassLevelWithBlankMessageForFormMessage;

    @FindBy(id = "validateClassLevelWithBlankMessageFor:command")
    private WebElement validateClassLevelWithBlankMessageForCommand;

    @FindBy(id = "validateClassLevelWithMessageForAll:number1")
    private WebElement validateClassLevelWithMessageForAllNumber1;

    @FindBy(id = "validateClassLevelWithMessageForAll:number1Message")
    private WebElement validateClassLevelWithMessageForAllNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForAll:number2")
    private WebElement validateClassLevelWithMessageForAllNumber2;

    @FindBy(id = "validateClassLevelWithMessageForAll:number2Message")
    private WebElement validateClassLevelWithMessageForAllNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForAll:command")
    private WebElement validateClassLevelWithMessageForAllCommand;

    @FindBy(id = "validateClassLevelWithMessageForGlobal:number1")
    private WebElement validateClassLevelWithMessageForGlobalNumber1;

    @FindBy(id = "validateClassLevelWithMessageForGlobal:number2")
    private WebElement validateClassLevelWithMessageForGlobalNumber2;

    @FindBy(id = "validateClassLevelWithMessageForGlobal:globalMessage")
    private WebElement validateClassLevelWithMessageForGlobalMessage;

    @FindBy(id = "validateClassLevelWithMessageForGlobal:command")
    private WebElement validateClassLevelWithMessageForGlobalCommand;

    @FindBy(id = "validateClassLevelWithMessageForViolating:number1")
    private WebElement validateClassLevelWithMessageForViolatingNumber1;

    @FindBy(id = "validateClassLevelWithMessageForViolating:number1Message")
    private WebElement validateClassLevelWithMessageForViolatingNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForViolating:number2")
    private WebElement validateClassLevelWithMessageForViolatingNumber2;

    @FindBy(id = "validateClassLevelWithMessageForViolating:number2Message")
    private WebElement validateClassLevelWithMessageForViolatingNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForViolating:formMessage")
    private WebElement validateClassLevelWithMessageForViolatingFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForViolating:command")
    private WebElement validateClassLevelWithMessageForViolatingCommand;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:number1")
    private WebElement validateClassLevelActualWithMessageForViolatingNumber1;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:number1Message")
    private WebElement validateClassLevelActualWithMessageForViolatingNumber1Message;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:number2")
    private WebElement validateClassLevelActualWithMessageForViolatingNumber2;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:number2Message")
    private WebElement validateClassLevelActualWithMessageForViolatingNumber2Message;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:formMessage")
    private WebElement validateClassLevelActualWithMessageForViolatingFormMessage;

    @FindBy(id = "validateClassLevelActualWithMessageForViolating:command")
    private WebElement validateClassLevelActualWithMessageForViolatingCommand;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:number1")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalNumber1;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:number1Message")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:number2")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalNumber2;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:number2Message")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:formMessage")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:globalMessage")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalMessage;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndGlobal:command")
    private WebElement validateClassLevelWithMessageForViolatingAndGlobalCommand;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:number1")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsNumber1;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:number1Message")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:number2")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsNumber2;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:number2Message")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:formMessage")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:globalMessage")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsGlobalMessage;

    @FindBy(id = "validateClassLevelWithMessageForTooManyKeywords:command")
    private WebElement validateClassLevelWithMessageForTooManyKeywordsCommand;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:number1")
    private WebElement validateClassLevelWithMessageForInvalidCombinationNumber1;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:number1Message")
    private WebElement validateClassLevelWithMessageForInvalidCombinationNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:number2")
    private WebElement validateClassLevelWithMessageForInvalidCombinationNumber2;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:number2Message")
    private WebElement validateClassLevelWithMessageForInvalidCombinationNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:formMessage")
    private WebElement validateClassLevelWithMessageForInvalidCombinationFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:globalMessage")
    private WebElement validateClassLevelWithMessageForInvalidCombinationGlobalMessage;

    @FindBy(id = "validateClassLevelWithMessageForInvalidCombination:command")
    private WebElement validateClassLevelWithMessageForInvalidCombinationCommand;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:number1")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingNumber1;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:number1Message")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:number2")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingNumber2;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:number2Message")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:formMessage")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingFormMessage;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolating:command")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingCommand;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:number1")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber1;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:number1Message")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:number2")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber2;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:number2Message")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:globalMessage")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalMessage;

    @FindBy(id = "validateClassLevelWithMessageForDuplicateViolatingAndGlobal:command")
    private WebElement validateClassLevelWithMessageForDuplicateViolatingAndGlobalCommand;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndAll:number1")
    private WebElement validateClassLevelWithMessageForViolatingAndAllNumber1;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndAll:number1Message")
    private WebElement validateClassLevelWithMessageForViolatingAndAllNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndAll:number2")
    private WebElement validateClassLevelWithMessageForViolatingAndAllNumber2;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndAll:number2Message")
    private WebElement validateClassLevelWithMessageForViolatingAndAllNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndAll:command")
    private WebElement validateClassLevelWithMessageForViolatingAndAllCommand;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndClientId:number1")
    private WebElement validateClassLevelWithMessageForViolatingAndClientIdNumber1;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndClientId:number1Message")
    private WebElement validateClassLevelWithMessageForViolatingAndClientIdNumber1Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndClientId:number2")
    private WebElement validateClassLevelWithMessageForViolatingAndClientIdNumber2;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndClientId:number2Message")
    private WebElement validateClassLevelWithMessageForViolatingAndClientIdNumber2Message;

    @FindBy(id = "validateClassLevelWithMessageForViolatingAndClientId:command")
    private WebElement validateClassLevelWithMessageForViolatingAndClientIdCommand;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:number1")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalNumber1;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:number1Message")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalNumber1Message;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:number2")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalNumber2;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:number2Message")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalNumber2Message;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:globalMessage")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalMessage;

    @FindBy(id = "validateClassLevelActualWithMessageForViolatingAndGlobal:command")
    private WebElement validateClassLevelActualWithMessageForViolatingAndGlobalCommand;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:number1")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalNumber1;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:number1Message")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalNumber1Message;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:number2")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:number2Message")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2Message;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:formMessage")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalFormMessage;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:globalMessage")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalMessage;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolatingAndGlobal:command")
    private WebElement validateNestedClassLevelWithMessageForViolatingAndGlobalCommand;

    @FindBy(id = "validateConvertedEntityActualWithMessageForViolating:input")
    private WebElement validateConvertedEntityActualWithMessageForViolatingInput;

    @FindBy(id = "validateConvertedEntityActualWithMessageForViolating:inputMessage")
    private WebElement validateConvertedEntityActualWithMessageForViolatingInputMessage;

    @FindBy(id = "validateConvertedEntityActualWithMessageForViolating:formMessage")
    private WebElement validateConvertedEntityActualWithMessageForViolatingFormMessage;

    @FindBy(id = "validateConvertedEntityActualWithMessageForViolating:command")
    private WebElement validateConvertedEntityActualWithMessageForViolatingCommand;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:number1")
    private WebElement validateNestedClassLevelWithMessageForViolatingNumber1;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:number1Message")
    private WebElement validateNestedClassLevelWithMessageForViolatingNumber1Message;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:number2")
    private WebElement validateNestedClassLevelWithMessageForViolatingNumber2;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:number2Message")
    private WebElement validateNestedClassLevelWithMessageForViolatingNumber2Message;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:formMessage")
    private WebElement validateNestedClassLevelWithMessageForViolatingFormMessage;

    @FindBy(id = "validateNestedClassLevelWithMessageForViolating:command")
    private WebElement validateNestedClassLevelWithMessageForViolatingCommand;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:number1")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingNumber1;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:number1Message")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingNumber1Message;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:number2")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingNumber2;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:number2Message")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingNumber2Message;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:formMessage")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingFormMessage;

    @FindBy(id = "validateNestedClassLevelActualWithMessageForViolating:command")
    private WebElement validateNestedClassLevelActualWithMessageForViolatingCommand;

    @FindBy(id = "validateDeepNestedClassLevel:number1")
    private WebElement validateDeepNestedClassLevelNumber1;

    @FindBy(id = "validateDeepNestedClassLevel:number2")
    private WebElement validateDeepNestedClassLevelNumber2;

    @FindBy(id = "validateDeepNestedClassLevel:formMessage")
    private WebElement validateDeepNestedClassLevelFormMessage;

    @FindBy(id = "validateDeepNestedClassLevel:command")
    private WebElement validateDeepNestedClassLevelCommand;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:0:number1")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList0Number1;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:0:number1Message")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList0Number1Message;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:0:number2")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList0Number2;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:0:number2Message")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList0Number2Message;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:1:number1")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList1Number1;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:1:number1Message")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList1Number1Message;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:1:number2")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList1Number2;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:list:1:number2Message")
    private WebElement validateNestedListClassLevelWithMessageForViolatingList1Number2Message;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:formMessage")
    private WebElement validateNestedListClassLevelWithMessageForViolatingFormMessage;

    @FindBy(id = "validateNestedListClassLevelWithMessageForViolating:command")
    private WebElement validateNestedListClassLevelWithMessageForViolatingCommand;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:0:number1")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList0Number1;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:0:number1Message")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList0Number1Message;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:0:number2")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList0Number2;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:0:number2Message")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:1:number1")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList1Number1;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:1:number1Message")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList1Number1Message;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:1:number2")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList1Number2;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:list:1:number2Message")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingList1Number2Message;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:formMessage")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingFormMessage;

    @FindBy(id = "validateNestedListClassLevelActualWithMessageForViolating:command")
    private WebElement validateNestedListClassLevelActualWithMessageForViolatingCommand;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:0:number1")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:0:number1Message")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1Message;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:0:number2")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:0:number2Message")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:1:number1")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:1:number1Message")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1Message;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:1:number2")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:nested:0:list:1:number2Message")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2Message;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:formMessage")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingFormMessage;

    @FindBy(id = "validateDoubleNestedListClassLevelWithMessageForViolating:command")
    private WebElement validateDoubleNestedListClassLevelWithMessageForViolatingCommand;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:0:number1")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:0:number1Message")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1Message;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:0:number2")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:0:number2Message")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:1:number1")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:1:number1Message")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1Message;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:1:number2")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:nested:0:list:1:number2Message")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2Message;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:formMessage")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingFormMessage;

    @FindBy(id = "validateDoubleNestedListClassLevelActualWithMessageForViolating:command")
    private WebElement validateDoubleNestedListClassLevelActualWithMessageForViolatingCommand;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:composite:number1")
    private WebElement validateClassLevelWithInputEntityCompositeNumber1;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:composite:number1Message")
    private WebElement validateClassLevelWithInputEntityCompositeNumber1Message;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:composite:number2")
    private WebElement validateClassLevelWithInputEntityCompositeNumber2;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:composite:number2Message")
    private WebElement validateClassLevelWithInputEntityCompositeNumber2Message;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:formMessage")
    private WebElement validateClassLevelWithInputEntityCompositeFormMessage;

    @FindBy(id = "validateClassLevelWithInputEntityComposite:command")
    private WebElement validateClassLevelWithInputEntityCompositeCommand;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:number1")
    private WebElement validateClassLevelWithFormEntityCompositeNumber1;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:number1Message")
    private WebElement validateClassLevelWithFormEntityCompositeNumber1Message;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:number2")
    private WebElement validateClassLevelWithFormEntityCompositeNumber2;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:number2Message")
    private WebElement validateClassLevelWithFormEntityCompositeNumber2Message;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:formMessage")
    private WebElement validateClassLevelWithFormEntityCompositeFormMessage;

    @FindBy(id = "validateClassLevelWithFormEntityComposite:form:command")
    private WebElement validateClassLevelWithFormEntityCompositeCommand;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:flightNumbers:0:input")
    private WebElement validateBeanWithCustomTypeAsPropertyFlightNumber1;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:flightNumbers:0:message")
    private WebElement validateBeanWithCustomTypeAsPropertyFlightNumber1Message;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:flightNumbers:1:input")
    private WebElement validateBeanWithCustomTypeAsPropertyFlightNumber2;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:flightNumbers:1:message")
    private WebElement validateBeanWithCustomTypeAsPropertyFlightNumber2Message;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:command")
    private WebElement validateBeanWithCustomTypeAsPropertyCommand;

    @FindBy(id = "validateBeanWithCustomTypeAsProperty:messages")
    private WebElement validateBeanWithCustomTypeAsPropertyMessages;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(ValidateBeanIT.class)
            .withFacesConfig(withMessageBundle)
            .createDeployment();
    }

    @Test
    void validateByCommand() {
        input.sendKeys("x");
        guardAjax(validateDefaultByCommand::click);
        assertEquals("inputLabel: default", getMessagesText());

        input.clear();
        input.sendKeys("xx");
        guardAjax(validateDefaultByCommand::click);
        assertEquals("actionSuccess", getMessagesText());

        input.clear();
        input.sendKeys("x");
        guardAjax(validateGroupByCommand::click);
        assertEquals("inputLabel: group", getMessagesText());

        input.clear();
        input.sendKeys("xx");
        guardAjax(validateGroupByCommand::click);
        assertEquals("actionSuccess", getMessagesText());

        input.clear();
        input.sendKeys("x");
        guardAjax(validateDefaultAndGroupByCommand::click);
        var message = getMessagesText();

        if (!isMyFacesUsed()) { // Bugs in MyFaces. It validates only one group.
            assertTrue(message.contains("inputLabel: default") && message.contains("inputLabel: group"), message + " contains default and group");
        }

        input.clear();
        input.sendKeys("xx");
        guardAjax(validateDefaultAndGroupByCommand::click);
        assertEquals("actionSuccess", getMessagesText());

        input.clear();
        input.sendKeys("x");
        guardAjax(validateDisabledByCommand::click);
        assertEquals("actionSuccess", getMessagesText());

        input.clear();
        input.sendKeys("xx");
        guardAjax(validateDisabledByCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateByInput() {
        validateDefaultByInput.sendKeys("x");
        guardAjax(() -> validateDefaultByInput.sendKeys(TAB));
        assertEquals("validateDefaultByInputLabel: default", getMessagesText());

        validateDefaultByInput.clear();
        validateDefaultByInput.sendKeys("xx");
        guardAjax(() -> validateDefaultByInput.sendKeys(TAB));
        assertEquals("actionSuccess", getMessagesText());

        validateGroupByInput.sendKeys("x");
        guardAjax(() -> validateDefaultByInput.sendKeys(TAB));
        assertEquals("validateGroupByInputLabel: group", getMessagesText());

        validateGroupByInput.clear();
        validateGroupByInput.sendKeys("xx");
        guardAjax(() -> validateDefaultByInput.sendKeys(TAB));
        assertEquals("actionSuccess", getMessagesText());

        validateDefaultAndGroupByInput.clear();
        validateDefaultAndGroupByInput.sendKeys("x");
        guardAjax(() -> validateDefaultByInput.sendKeys(TAB));
        var message = getMessagesText();

        if (!isMyFacesUsed()) { // Bugs in MyFaces. It validates only one group.
            assertTrue(
                message.contains("validateDefaultAndGroupByInputLabel: default") && message.contains("validateDefaultAndGroupByInputLabel: group"),
                message + " contains default and group"
            );
        }

        validateDefaultAndGroupByInput.clear();
        validateDefaultAndGroupByInput.sendKeys("xx");
        guardAjax(() -> validateDefaultAndGroupByInput.sendKeys(TAB));
        assertEquals("actionSuccess", getMessagesText());

        validateDisabledByInput.sendKeys("x");
        guardAjax(() -> validateDisabledByInput.sendKeys(TAB));
        assertEquals("actionSuccess", getMessagesText());

        validateDisabledByInput.clear();
        validateDisabledByInput.sendKeys("xx");
        guardAjax(() -> validateDisabledByInput.sendKeys(TAB));
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    @DisabledIfSystemProperty(
        named = "profile.id", matches = "quarkus-.*", disabledReason = "jakarta.validation.ValidationException: HV000250: Uninitialized locale: en. Please register your locale as a locale to initialize when initializing your ValidatorFactory."
    ) // Unclear why. Adding ValidationMessages_en.properties didn't help.
    void validateDefaultWithMessageForViolating() {
        validateDefaultWithMessageForViolatingInput.sendKeys("x");
        guardAjax(validateDefaultWithMessageForViolatingCommand::click);
        assertEquals("inputLabel: default", validateDefaultWithMessageForViolatingInputMessage.getText());
        assertEquals("inputLabel: default", validateDefaultWithMessageForViolatingInputMessages.getText());
        assertEquals("", validateDefaultWithMessageForViolatingFormMessage.getText()); // Should NOT equal "unused" coming from @NotNull unused.

        validateDefaultWithMessageForViolatingInput.clear();
        validateDefaultWithMessageForViolatingInput.sendKeys("xx");
        guardAjax(validateDefaultWithMessageForViolatingCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * A violation without a matching input fails validation and is shown for the fallback after <code>@violating</code>.
     */
    @Test
    void validateDefaultWithMessageForViolatingAndForm() {
        validateDefaultWithMessageForViolatingAndFormInput.sendKeys("x");
        guardAjax(validateDefaultWithMessageForViolatingAndFormCommand::click);
        assertEquals("inputLabel: default", validateDefaultWithMessageForViolatingAndFormInputMessage.getText());
        assertEquals("unused", validateDefaultWithMessageForViolatingAndFormFormMessage.getText());

        validateDefaultWithMessageForViolatingAndFormInput.sendKeys("x"); // So it becomes xx
        guardAjax(validateDefaultWithMessageForViolatingAndFormCommand::click);
        assertEquals("", validateDefaultWithMessageForViolatingAndFormInputMessage.getText());
        assertEquals("unused", validateDefaultWithMessageForViolatingAndFormFormMessage.getText());
        assertEquals("", getMessagesText());
    }

    /**
     * The class level constraint of a CDI managed bean is validated with the submitted values.
     */
    @Test
    void validateConstrainedBean() {
        validateConstrainedBeanNumber1.sendKeys("2");
        validateConstrainedBeanNumber2.sendKeys("1");
        guardAjax(validateConstrainedBeanCommand::click);
        assertEquals("number1Label, number2Label: invalidBean", getMessagesText());

        validateConstrainedBeanNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateConstrainedBeanCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * An input which fails on required shows only the required message, not the violation of the model value.
     */
    @Test
    void validateConstrainedBeanRequired() {
        validateConstrainedBeanRequiredNumber2.sendKeys("1");
        guardAjax(validateConstrainedBeanRequiredCommand::click);
        assertEquals("required", getMessagesText());
    }

    /**
     * The nested properties of a CDI managed bean with a class level constraint are validated with the submitted values, and an invalid input of a nested
     * property shows only the message of its own validation.
     */
    @Test
    void validateConstrainedBeanNested() {
        validateConstrainedBeanNestedNumber1.sendKeys("2");
        validateConstrainedBeanNestedNumber2.sendKeys("1");
        guardAjax(validateConstrainedBeanNestedCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", getMessagesText());

        validateConstrainedBeanNestedNumber1.clear();
        validateConstrainedBeanNestedNumber1.sendKeys("-1");
        guardAjax(validateConstrainedBeanNestedCommand::click);
        assertEquals("number1Label: negative", getMessagesText());

        validateConstrainedBeanNestedNumber1.clear();
        validateConstrainedBeanNestedNumber1.sendKeys("0");
        guardAjax(validateConstrainedBeanNestedCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * Inputs invalidated by the first <code>o:validateBean</code> do not hide the violations of the second one.
     */
    @Test
    void validateConstrainedBeanTwice() {
        validateConstrainedBeanTwiceNumber1.sendKeys("30");
        validateConstrainedBeanTwiceNumber2.sendKeys("20");
        guardAjax(validateConstrainedBeanTwiceCommand::click);
        assertTrue(getMessagesText().contains("number1Label, number2Label: invalidBean"));
        assertTrue(getMessagesText().contains("number1Label, number2Label: group"));
    }

    /**
     * The form can be corrected and submitted again after the constraint validator of the first <code>o:validateBean</code> has thrown an exception.
     */
    @Test
    void validateConstrainedBeanTwiceFailing() {
        validateConstrainedBeanTwiceFailingNumber1.sendKeys("1");
        guardAjax(validateConstrainedBeanTwiceFailingCommand::click);
        assertTrue(getMessagesText().contains("ValidationException"));

        validateConstrainedBeanTwiceFailingNumber2.sendKeys("2");
        guardAjax(validateConstrainedBeanTwiceFailingCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * The nested properties of an intercepted CDI managed bean are validated with the submitted values.
     */
    @Test
    void validateInterceptedBeanNested() {
        validateInterceptedBeanNestedNumber1.sendKeys("2");
        validateInterceptedBeanNestedNumber2.sendKeys("1");
        guardAjax(validateInterceptedBeanNestedCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", getMessagesText());

        validateInterceptedBeanNestedNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateInterceptedBeanNestedCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * The copy of an intercepted CDI managed bean has the state of the bean, also when it is only set in post construct.
     */
    @Test
    void validateInterceptedBeanState() {
        validateInterceptedBeanStateNumber.sendKeys("11");
        guardAjax(validateInterceptedBeanStateCommand::click);
        assertEquals("numberLabel: limit", getMessagesText());

        validateInterceptedBeanStateNumber.clear();
        validateInterceptedBeanStateNumber.sendKeys("10");
        guardAjax(validateInterceptedBeanStateCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * The field constraints of an intercepted CDI managed bean are validated against the state of the bean.
     */
    @Test
    void validateInterceptedBeanStateActual() {
        validateInterceptedBeanStateActualNumber.sendKeys("11");
        guardAjax(validateInterceptedBeanStateActualCommand::click);
        assertEquals("limit actionValidationFailed", getMessagesText());

        validateInterceptedBeanStateActualNumber.clear();
        validateInterceptedBeanStateActualNumber.sendKeys("10");
        guardAjax(validateInterceptedBeanStateActualCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelDefault() {
        validateClassLevelDefaultNumber1.sendKeys("2");
        validateClassLevelDefaultNumber2.sendKeys("1");
        guardAjax(validateClassLevelDefaultCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", getMessagesText());

        validateClassLevelDefaultNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelDefaultCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelActual() {
        validateClassLevelActualNumber1.sendKeys("2");
        validateClassLevelActualNumber2.sendKeys("1");
        guardAjax(validateClassLevelActualCommand::click);
        assertEquals("invalidEntity actionValidationFailed", getMessagesText());

        validateClassLevelActualNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelActualCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelByCopier() {
        validateClassLevelByCopierNumber1.sendKeys("2");
        validateClassLevelByCopierNumber2.sendKeys("1");
        guardAjax(validateClassLevelByCopierCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", getMessagesText());

        validateClassLevelByCopierNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelByCopierCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelWithMessageFormat() {
        validateClassLevelWithMessageFormatNumber1.sendKeys("2");
        validateClassLevelWithMessageFormatNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageFormatCommand::click);
        assertEquals("Numbers: invalidEntity", getMessagesText());

        validateClassLevelWithMessageFormatNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageFormatCommand::click);
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelWithMessageForForm() {
        validateClassLevelWithMessageForFormNumber1.sendKeys("2");
        validateClassLevelWithMessageForFormNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForFormCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForFormMessage.getText());

        validateClassLevelWithMessageForFormNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForFormCommand::click);
        assertEquals("", validateClassLevelWithMessageForFormMessage.getText());
    }

    /**
     * A blank <code>showMessageFor</code> defaults to <code>@form</code>.
     */
    @Test
    void validateClassLevelWithBlankMessageFor() {
        validateClassLevelWithBlankMessageForNumber1.sendKeys("2");
        validateClassLevelWithBlankMessageForNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithBlankMessageForCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithBlankMessageForFormMessage.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithBlankMessageForNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithBlankMessageForCommand::click);
        assertEquals("", validateClassLevelWithBlankMessageForFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelWithMessageForAll() {
        validateClassLevelWithMessageForAllNumber1.sendKeys("2");
        validateClassLevelWithMessageForAllNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForAllCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForAllNumber1Message.getText());
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForAllNumber2Message.getText());

        validateClassLevelWithMessageForAllNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForAllCommand::click);
        assertEquals("", validateClassLevelWithMessageForAllNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForAllNumber2Message.getText());
    }

    @Test
    void validateClassLevelWithMessageForGlobal() {
        validateClassLevelWithMessageForGlobalNumber1.sendKeys("2");
        validateClassLevelWithMessageForGlobalNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForGlobalCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForGlobalMessage.getText());

        validateClassLevelWithMessageForGlobalNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForGlobalCommand::click);
        assertEquals("actionSuccess", validateClassLevelWithMessageForGlobalMessage.getText());
    }

    @Test
    void validateClassLevelWithMessageForViolating() {
        validateClassLevelWithMessageForViolatingNumber1.sendKeys("2");
        validateClassLevelWithMessageForViolatingNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithMessageForViolatingNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelActualWithMessageForViolating() {
        validateClassLevelActualWithMessageForViolatingNumber1.sendKeys("2");
        validateClassLevelActualWithMessageForViolatingNumber2.sendKeys("1");
        guardAjax(validateClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelActualWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateClassLevelActualWithMessageForViolatingNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateClassLevelActualWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * Without a fallback after <code>@violating</code>, a class level constraint violation is shown for all inputs bound to the validated bean.
     */
    @Test
    void validateClassLevelWithMessageForViolatingFansOutToAllInputs() {
        validateClassLevelWithMessageForViolatingNumber1.sendKeys("3");
        validateClassLevelWithMessageForViolatingNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithMessageForViolatingNumber1Message.getText());
        assertEquals("number2Label: invalidEntity", validateClassLevelWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());
    }

    /**
     * With a fallback after <code>@violating</code>, a class level constraint violation is shown for the fallback only, while a violation on a property node is
     * still shown for the matching input.
     */
    @Test
    void validateClassLevelWithMessageForViolatingAndGlobal() {
        validateClassLevelWithMessageForViolatingAndGlobalNumber1.sendKeys("3");
        validateClassLevelWithMessageForViolatingAndGlobalNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalFormMessage.getText());
        assertEquals("invalidEntity", validateClassLevelWithMessageForViolatingAndGlobalMessage.getText());

        validateClassLevelWithMessageForViolatingAndGlobalNumber1.clear();
        validateClassLevelWithMessageForViolatingAndGlobalNumber1.sendKeys("2");
        guardAjax(validateClassLevelWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalFormMessage.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalMessage.getText());

        validateClassLevelWithMessageForViolatingAndGlobalNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndGlobalFormMessage.getText());
        assertEquals("actionSuccess", validateClassLevelWithMessageForViolatingAndGlobalMessage.getText());
    }

    /**
     * With more than two keywords, <code>@violating</code> keeps only its first fallback.
     */
    @Test
    void validateClassLevelWithMessageForTooManyKeywords() {
        validateClassLevelWithMessageForTooManyKeywordsNumber1.sendKeys("3");
        validateClassLevelWithMessageForTooManyKeywordsNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForTooManyKeywordsCommand::click);
        assertEquals("", validateClassLevelWithMessageForTooManyKeywordsNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForTooManyKeywordsNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForTooManyKeywordsFormMessage.getText());
        assertEquals("invalidEntity", validateClassLevelWithMessageForTooManyKeywordsGlobalMessage.getText());
    }

    /**
     * With an invalid combination of two keywords, only the first keyword is used.
     */
    @Test
    void validateClassLevelWithMessageForInvalidCombination() {
        validateClassLevelWithMessageForInvalidCombinationNumber1.sendKeys("3");
        validateClassLevelWithMessageForInvalidCombinationNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForInvalidCombinationCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForInvalidCombinationNumber1Message.getText());
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForInvalidCombinationNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForInvalidCombinationFormMessage.getText());
        assertEquals("", validateClassLevelWithMessageForInvalidCombinationGlobalMessage.getText());
    }

    /**
     * A duplicate <code>@violating</code> without other fallback is treated as plain <code>@violating</code>.
     */
    @Test
    void validateClassLevelWithMessageForDuplicateViolating() {
        validateClassLevelWithMessageForDuplicateViolatingNumber1.sendKeys("3");
        validateClassLevelWithMessageForDuplicateViolatingNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForDuplicateViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithMessageForDuplicateViolatingNumber1Message.getText());
        assertEquals("number2Label: invalidEntity", validateClassLevelWithMessageForDuplicateViolatingNumber2Message.getText());
        assertEquals("", validateClassLevelWithMessageForDuplicateViolatingFormMessage.getText());
        assertEquals("", getMessagesText());
    }

    /**
     * A duplicate <code>@violating</code> in the fallback is ignored.
     */
    @Test
    void validateClassLevelWithMessageForDuplicateViolatingAndGlobal() {
        validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber1.sendKeys("3");
        validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForDuplicateViolatingAndGlobalCommand::click);
        assertEquals("", validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForDuplicateViolatingAndGlobalNumber2Message.getText());
        assertEquals("invalidEntity", validateClassLevelWithMessageForDuplicateViolatingAndGlobalMessage.getText());
    }

    /**
     * <code>@all</code> as fallback after <code>@violating</code> invalidates all validated inputs and shows the class level constraint violation for each of
     * them, labeled with all of them.
     */
    @Test
    void validateClassLevelWithMessageForViolatingAndAll() {
        validateClassLevelWithMessageForViolatingAndAllNumber1.sendKeys("3");
        validateClassLevelWithMessageForViolatingAndAllNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForViolatingAndAllCommand::click);
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForViolatingAndAllNumber1Message.getText());
        assertEquals("number1Label, number2Label: invalidEntity", validateClassLevelWithMessageForViolatingAndAllNumber2Message.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithMessageForViolatingAndAllNumber1.clear();
        validateClassLevelWithMessageForViolatingAndAllNumber1.sendKeys("2");
        guardAjax(validateClassLevelWithMessageForViolatingAndAllCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithMessageForViolatingAndAllNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndAllNumber2Message.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithMessageForViolatingAndAllNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForViolatingAndAllCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingAndAllNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndAllNumber2Message.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * A client ID as fallback after <code>@violating</code>, followed by whitespace, invalidates that input and shows the class level constraint violation for
     * it, labeled with it.
     */
    @Test
    void validateClassLevelWithMessageForViolatingAndClientId() {
        validateClassLevelWithMessageForViolatingAndClientIdNumber1.sendKeys("3");
        validateClassLevelWithMessageForViolatingAndClientIdNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithMessageForViolatingAndClientIdCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingAndClientIdNumber1Message.getText());
        assertEquals("number2Label: invalidEntity", validateClassLevelWithMessageForViolatingAndClientIdNumber2Message.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithMessageForViolatingAndClientIdNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithMessageForViolatingAndClientIdCommand::click);
        assertEquals("", validateClassLevelWithMessageForViolatingAndClientIdNumber1Message.getText());
        assertEquals("", validateClassLevelWithMessageForViolatingAndClientIdNumber2Message.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * With <code>method="validateActual"</code>, a fallback after <code>@violating</code> fails validation and shows the class level constraint violation for
     * the fallback.
     */
    @Test
    void validateClassLevelActualWithMessageForViolatingAndGlobal() {
        validateClassLevelActualWithMessageForViolatingAndGlobalNumber1.sendKeys("3");
        validateClassLevelActualWithMessageForViolatingAndGlobalNumber2.sendKeys("1");
        guardAjax(validateClassLevelActualWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateClassLevelActualWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("invalidEntity actionValidationFailed", getMessagesText(validateClassLevelActualWithMessageForViolatingAndGlobalMessage));

        validateClassLevelActualWithMessageForViolatingAndGlobalNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelActualWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateClassLevelActualWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateClassLevelActualWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("actionSuccess", validateClassLevelActualWithMessageForViolatingAndGlobalMessage.getText());
    }

    /**
     * With a fallback after <code>@violating</code>, a class level constraint violation on a nested bean is shown for the fallback only.
     */
    @Test
    void validateNestedClassLevelWithMessageForViolatingAndGlobal() {
        validateNestedClassLevelWithMessageForViolatingAndGlobalNumber1.sendKeys("3");
        validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2.sendKeys("1");
        guardAjax(validateNestedClassLevelWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalFormMessage.getText());
        assertEquals("invalidEntity", validateNestedClassLevelWithMessageForViolatingAndGlobalMessage.getText());

        validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedClassLevelWithMessageForViolatingAndGlobalCommand::click);
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalNumber1Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalNumber2Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingAndGlobalFormMessage.getText());
        assertEquals("actionSuccess", validateNestedClassLevelWithMessageForViolatingAndGlobalMessage.getText());
    }

    @Test
    public void validateConvertedEntityActualWithMessageForViolating() {
        guardAjax(validateConvertedEntityActualWithMessageForViolatingCommand::click);
        assertEquals("inputLabel: please fill out", validateConvertedEntityActualWithMessageForViolatingInputMessage.getText());
        assertEquals("", validateConvertedEntityActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateConvertedEntityActualWithMessageForViolatingInput.sendKeys("value");
        guardAjax(validateConvertedEntityActualWithMessageForViolatingCommand::click);
        assertEquals("", validateConvertedEntityActualWithMessageForViolatingInputMessage.getText());
        assertEquals("", validateConvertedEntityActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedClassLevelWithMessageForViolating() {
        validateNestedClassLevelWithMessageForViolatingNumber1.sendKeys("2");
        validateNestedClassLevelWithMessageForViolatingNumber2.sendKeys("1");
        guardAjax(validateNestedClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedClassLevelWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateNestedClassLevelWithMessageForViolatingNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedClassLevelWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateNestedClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedClassLevelActualWithMessageForViolating() {
        validateNestedClassLevelActualWithMessageForViolatingNumber1.sendKeys("2");
        validateNestedClassLevelActualWithMessageForViolatingNumber2.sendKeys("1");
        guardAjax(validateNestedClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedClassLevelActualWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateNestedClassLevelActualWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateNestedClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateNestedClassLevelActualWithMessageForViolatingNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedClassLevelActualWithMessageForViolatingNumber1Message.getText());
        assertEquals("", validateNestedClassLevelActualWithMessageForViolatingNumber2Message.getText());
        assertEquals("", validateNestedClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    /**
     * Inputs bound beyond a non-{@code @Valid} nested property are collected into the copied bean when the containing property is {@code @Valid}, so that a
     * class-level {@code @AssertTrue} on the intermediate can validate the values inside the non-cascaded entity.
     */
    @Test
    void validateDeepNestedClassLevel() {
        validateDeepNestedClassLevelNumber1.sendKeys("2");
        validateDeepNestedClassLevelNumber2.sendKeys("3");
        guardAjax(validateDeepNestedClassLevelCommand::click);
        assertEquals("number1Label, number2Label: invalidSum", validateDeepNestedClassLevelFormMessage.getText());

        validateDeepNestedClassLevelNumber2.clear();
        validateDeepNestedClassLevelNumber2.sendKeys("8"); // So it becomes 38.
        guardAjax(validateDeepNestedClassLevelCommand::click);
        assertEquals("", validateDeepNestedClassLevelFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedListClassLevelWithMessageForViolating() {
        validateNestedListClassLevelWithMessageForViolatingList0Number1.sendKeys("2");
        validateNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("1");
        validateNestedListClassLevelWithMessageForViolatingList1Number1.sendKeys("2");
        validateNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedListClassLevelWithMessagesForViolating() {
        // The rows deliberately hold distinct values, as an iterating component reuses one and the same input for all of its rows and a mixup between them
        // would go unnoticed when they all hold the same value.
        validateNestedListClassLevelWithMessageForViolatingList0Number1.sendKeys("1"); // So custom property path is not set in ValidateBeanITEntityValidator.
        validateNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("1");
        validateNestedListClassLevelWithMessageForViolatingList1Number1.sendKeys("3"); // So custom property path is not set in ValidateBeanITEntityValidator.
        validateNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("3");
        guardAjax(validateNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        // Fixing only the first row must clear only its messages, which is what proves that each row is collected with its own value.
        validateNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 30
        guardAjax(validateNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedListClassLevelActualWithMessageForViolating() {
        validateNestedListClassLevelActualWithMessageForViolatingList0Number1.sendKeys("2");
        validateNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("1");
        validateNestedListClassLevelActualWithMessageForViolatingList1Number1.sendKeys("2");
        validateNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateNestedListClassLevelActualWithMessagesForViolating() {
        validateNestedListClassLevelActualWithMessageForViolatingList0Number1.sendKeys("1"); // So custom property path is not set in
                                                                                             // ValidateBeanITEntityValidator.
        validateNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("1");
        validateNestedListClassLevelActualWithMessageForViolatingList1Number1.sendKeys("1"); // So custom property path is not set in
                                                                                             // ValidateBeanITEntityValidator.
        validateNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateDoubleNestedListClassLevelWithMessageForViolating() {
        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1.sendKeys("2");
        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("1");
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1.sendKeys("2");
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateDoubleNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateDoubleNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateDoubleNestedListClassLevelWithMessagesForViolating() {
        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1.sendKeys("1"); // So custom property path is not set in
                                                                                             // ValidateBeanITEntityValidator.
        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("1");
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1.sendKeys("1"); // So custom property path is not set in
                                                                                             // ValidateBeanITEntityValidator.
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateDoubleNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("", getMessagesText());

        validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateDoubleNestedListClassLevelWithMessageForViolatingCommand::click);
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateDoubleNestedListClassLevelActualWithMessageForViolating() {
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1.sendKeys("2");
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("1");
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1.sendKeys("2");
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateDoubleNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateDoubleNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateDoubleNestedListClassLevelActualWithMessagesForViolating() {
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1.sendKeys("1"); // So custom property path is not set in
                                                                                                   // ValidateBeanITEntityValidator.
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("1");
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1.sendKeys("1"); // So custom property path is not set in
                                                                                                   // ValidateBeanITEntityValidator.
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("1");
        guardAjax(validateDoubleNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("number1Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("number2Label: invalidEntity", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionValidationFailed", getMessagesText());

        validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2.sendKeys("0"); // So it becomes 10
        validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2.sendKeys("0"); // So it becomes 10
        guardAjax(validateDoubleNestedListClassLevelActualWithMessageForViolatingCommand::click);
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList0Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number1Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingList1Number2Message.getText());
        assertEquals("", validateDoubleNestedListClassLevelActualWithMessageForViolatingFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelWithInputEntityComposite() {
        validateClassLevelWithInputEntityCompositeNumber1.sendKeys("2");
        validateClassLevelWithInputEntityCompositeNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithInputEntityCompositeCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithInputEntityCompositeNumber1Message.getText());
        assertEquals("", validateClassLevelWithInputEntityCompositeNumber2Message.getText());
        assertEquals("", validateClassLevelWithInputEntityCompositeFormMessage.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithInputEntityCompositeNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithInputEntityCompositeCommand::click);
        assertEquals("", validateClassLevelWithInputEntityCompositeNumber1Message.getText());
        assertEquals("", validateClassLevelWithInputEntityCompositeNumber2Message.getText());
        assertEquals("", validateClassLevelWithInputEntityCompositeFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    @Test
    void validateClassLevelWithFormEntityComposite() {
        validateClassLevelWithFormEntityCompositeNumber1.sendKeys("2");
        validateClassLevelWithFormEntityCompositeNumber2.sendKeys("1");
        guardAjax(validateClassLevelWithFormEntityCompositeCommand::click);
        assertEquals("number1Label: invalidEntity", validateClassLevelWithFormEntityCompositeNumber1Message.getText());
        assertEquals("", validateClassLevelWithFormEntityCompositeNumber2Message.getText());
        assertEquals("", validateClassLevelWithFormEntityCompositeFormMessage.getText());
        assertEquals("", getMessagesText());

        validateClassLevelWithFormEntityCompositeNumber2.sendKeys("0"); // So it becomes 10
        guardAjax(validateClassLevelWithFormEntityCompositeCommand::click);
        assertEquals("", validateClassLevelWithFormEntityCompositeNumber1Message.getText());
        assertEquals("", validateClassLevelWithFormEntityCompositeNumber2Message.getText());
        assertEquals("", validateClassLevelWithFormEntityCompositeFormMessage.getText());
        assertEquals("actionSuccess", getMessagesText());
    }

    private String getMessagesText() {
        return getMessagesText(messages);
    }

    private static String getMessagesText(WebElement messages) {
        return messages.getText().replaceAll("\\s+", " ");
    }

    @Test
    void validateBeanWithCustomTypeAsProperty() {
        open("ValidateBeanITWithCustomTypeAsProperty.xhtml");
        validateBeanWithCustomTypeAsPropertyFlightNumber2.sendKeys("AA11");
        guardAjax(validateBeanWithCustomTypeAsPropertyCommand::click);
        assertEquals("", validateBeanWithCustomTypeAsPropertyFlightNumber1Message.getText());
        assertEquals("flightNumberLabel: Invalid flight number", validateBeanWithCustomTypeAsPropertyFlightNumber2Message.getText());
        assertEquals("", validateBeanWithCustomTypeAsPropertyMessages.getText());

        validateBeanWithCustomTypeAsPropertyFlightNumber1.clear();
        validateBeanWithCustomTypeAsPropertyFlightNumber1.sendKeys("AA11");
        guardAjax(validateBeanWithCustomTypeAsPropertyCommand::click);
        assertEquals("flightNumberLabel: Invalid flight number", validateBeanWithCustomTypeAsPropertyFlightNumber1Message.getText());
        assertEquals("flightNumberLabel: Invalid flight number", validateBeanWithCustomTypeAsPropertyFlightNumber2Message.getText());
        assertEquals("", validateBeanWithCustomTypeAsPropertyMessages.getText());

        validateBeanWithCustomTypeAsPropertyFlightNumber2.clear();
        validateBeanWithCustomTypeAsPropertyFlightNumber2.sendKeys("AA22");
        guardAjax(validateBeanWithCustomTypeAsPropertyCommand::click);
        assertEquals("flightNumberLabel: Invalid flight number", validateBeanWithCustomTypeAsPropertyFlightNumber1Message.getText());
        assertEquals("", validateBeanWithCustomTypeAsPropertyFlightNumber2Message.getText());
        assertEquals("", validateBeanWithCustomTypeAsPropertyMessages.getText());

        validateBeanWithCustomTypeAsPropertyFlightNumber1.clear();
        validateBeanWithCustomTypeAsPropertyFlightNumber1.sendKeys("AA33");
        guardAjax(validateBeanWithCustomTypeAsPropertyCommand::click);
        assertEquals("", validateBeanWithCustomTypeAsPropertyFlightNumber1Message.getText());
        assertEquals("", validateBeanWithCustomTypeAsPropertyFlightNumber2Message.getText());
        assertEquals("actionSuccess", validateBeanWithCustomTypeAsPropertyMessages.getText());
    }

}
