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
package org.omnifaces.test.component.highlight.primefaces;

import java.io.Serializable;
import java.util.List;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class HighlightPrimeFacesITBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<String> autoComplete = List.of("one");
    private List<String> chips = List.of("one");
    private String editor = "foo";
    private Integer knob = 20;
    private List<String> many = List.of("one");
    private String menu = "one";
    private Double number = 1234.5;
    private String radio = "one";
    private Integer rating = 2;
    private String signature;

    public void submit() {
        // NOOP.
    }

    public List<String> complete(String query) {
        return List.of(query);
    }

    public List<String> getRows() {
        return List.of("one", "two");
    }

    public List<String> getAutoComplete() {
        return autoComplete;
    }

    public void setAutoComplete(List<String> autoComplete) {
        this.autoComplete = autoComplete;
    }

    public List<String> getChips() {
        return chips;
    }

    public void setChips(List<String> chips) {
        this.chips = chips;
    }

    public String getEditor() {
        return editor;
    }

    public void setEditor(String editor) {
        this.editor = editor;
    }

    public Integer getKnob() {
        return knob;
    }

    public void setKnob(Integer knob) {
        this.knob = knob;
    }

    public List<String> getMany() {
        return many;
    }

    public void setMany(List<String> many) {
        this.many = many;
    }

    public String getMenu() {
        return menu;
    }

    public void setMenu(String menu) {
        this.menu = menu;
    }

    public Double getNumber() {
        return number;
    }

    public void setNumber(Double number) {
        this.number = number;
    }

    public String getRadio() {
        return radio;
    }

    public void setRadio(String radio) {
        this.radio = radio;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

}
