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
package org.omnifaces.test.el.functions;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.omnifaces.el.functions.Converters;

public class TestConverters {

    @Test
    public void testSplitArray() {
        Object[][] fragments = Converters.splitArray(new String[] { "a", "b", "c", "d", "e" }, 2);
        assertArrayEquals(new Object[][] { { "a", "b" }, { "c", "d" }, { "e" } }, fragments);

        assertEquals(0, Converters.splitArray(new String[0], 2).length);
        assertEquals(0, Converters.splitArray(null, 2).length);
        assertThrows(IllegalArgumentException.class, () -> Converters.splitArray(new String[] { "a" }, 0));
        assertThrows(IllegalArgumentException.class, () -> Converters.splitArray("a", 1));
    }

    @Test
    public void testSplitPrimitiveArray() {
        Object[][] fragments = Converters.splitArray(new int[] { 1, 2, 3, 4, 5 }, 2);
        assertArrayEquals(new Object[][] { { 1, 2 }, { 3, 4 }, { 5 } }, fragments);

        assertArrayEquals(new Object[][] { { 'a', 'b', 'c' } }, Converters.splitArray("abc".toCharArray(), 3));
        assertEquals(0, Converters.splitArray(new int[0], 2).length);
    }

}
