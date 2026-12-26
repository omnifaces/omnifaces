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
package org.omnifaces.resourcehandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ResourceIdentifierTest {

    @ParameterizedTest
    @ValueSource(strings = { "site.css?v=1#theme", "site.css#theme?v=1", "site.css;v=1?x#theme" })
    void suffixDoesNotAffectResourceIdentity(String name) {
        assertEquals(new ResourceIdentifier("css", "site.css"), new ResourceIdentifier("css", name));
    }

    @Test
    void encodedDelimitersArePartOfTheName() {
        assertEquals("file%3F%23%3B.js", new ResourceIdentifier("js:file%3F%23%3B.js").getName());
    }

    @Test
    void distinguishesEmptyAndAbsentNames() {
        assertEquals("", new ResourceIdentifier("css", "?v=1").getName());
        assertNull(new ResourceIdentifier("css", null).getName());
    }

}
