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
package org.omnifaces.el.functions;

import static jakarta.faces.component.UIComponent.getCurrentComponent;
import static org.omnifaces.util.FacesLocal.createConverter;
import static org.omnifaces.util.Utils.isEmpty;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.model.DataModel;

import org.omnifaces.config.OmniFaces;
import org.omnifaces.model.IterableDataModel;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Json;
import org.omnifaces.util.Utils;
import org.omnifaces.vdl.FacesFunctions;

/**
 * <p>
 * Collection of EL functions for data conversion: <code>o:iterableToList()</code> (with alternative <code>o:iterableToModel</code>),
 * <code>o:setToList()</code>, <code>o:mapToList()</code>, <code>o:joinArray()</code>, <code>o:joinCollection()</code>, <code>o:joinMap()</code>,
 * <code>o:splitArray()</code>, <code>o:splitList()</code>, and <code>o:toJson()</code>.
 * <p>
 * The <code>o:joinXxx()</code> functions basically joins the elements of the array, collection or map to a string using the given separator. This may be
 * helpful if you want to display the contents of a collection as a commaseparated string without the need for an <code>&lt;ui:repeat&gt;</code>.
 * <p>
 * The <code>o:splitXxx()</code> functions basically splits an array or list into an array of subarrays or list of sublists of the given fragment size. This may
 * be helpful if you want to create a two-dimensional matrix of a fixed width based on a single-dimensional array or list.
 * <p>
 * The <code>o:toJson()</code> function encodes any object to a string in JSON format according the rules of {@link Json#encode(Object)}.
 *
 * @author Bauke Scholtz
 * @author Arjan Tijms
 * @author Radu Creanga {@literal <rdcrng@gmail.com>}
 * @see IterableDataModel
 * @see Json
 */
@FacesFunctions(namespace = OmniFaces.OMNIFACES_NAMESPACE)
public final class Converters {

    // Constants ------------------------------------------------------------------------------------------------------

    private static final String ERROR_NOT_AN_ARRAY = "The given type '%s' is not an array at all.";
    private static final String ERROR_INVALID_FRAGMENT_SIZE = "The given fragment size '%s' must be at least 1.";
    private static final String ERROR_INVALID_CONVERTER_ID = "The given converter ID '%s' is unknown.";

    // Constructors ---------------------------------------------------------------------------------------------------

    private Converters() {
        // Hide constructor.
    }

    // Utility --------------------------------------------------------------------------------------------------------

    /**
     * Converts a <code>Set&lt;E&gt;</code> to a <code>List&lt;E&gt;</code>.
     *
     * @param <E> The generic set element type.
     * @param set The set to be converted to list of its entries.
     * @return The converted list.
     */
    public static <E> List<E> setToList(Set<E> set) {
        if (set == null) {
            return null;
        }

        return new ArrayList<>(set);
    }

    /**
     * Converts a <code>Map&lt;K, V&gt;</code> to a <code>List&lt;Map.Entry&lt;K, V&gt;&gt;</code>. Each of the entries has the usual <code>getKey()</code> and
     * <code>getValue()</code> methods.
     *
     * @param <K> The generic map key type.
     * @param <V> The generic map value type.
     * @param map The map to be converted to list of its entries.
     * @return The converted list.
     */
    public static <K, V> List<Map.Entry<K, V>> mapToList(Map<K, V> map) {
        if (map == null) {
            return null;
        }

        return new ArrayList<>(map.entrySet());
    }

    /**
     * Converts a <code>Iterable&lt;E&gt;</code> to a <code>List&lt;E&gt;</code>.
     * <p>
     * When iterating specifically over a Set using the above mentioned components {@link Converters#setToList(Set)} is an alternative to this.
     *
     * @param <E> The generic iterable element type.
     * @param iterable The Iterable to be converted to a List.
     * @return The converted List.
     *
     * @since 1.5
     */
    public static <E> List<E> iterableToList(Iterable<E> iterable) {
        if (iterable == null) {
            return null;
        }

        return Utils.iterableToList(iterable);
    }

    /**
     * Converts an <code>Iterable&lt;E&gt;</code> to a <code>DataModel&lt;E&gt;</code>.
     * <p>
     * When iterating specifically over a Set using the above mentioned components {@link Converters#setToList(Set)} is an alternative to this. Use this for
     * more general cases or when the exact collection type is unknown.
     * <p>
     * For those same components {@link Converters#iterableToList(Iterable)} is another alternative. Use this when a DataModel is specifically needed.
     *
     * @param <E> The generic iterable element type.
     * @param iterable The Iterable to be converted to a DataModel.
     * @return The converted DataModel.
     *
     * @since 1.5
     */
    public static <E> DataModel<E> iterableToModel(Iterable<E> iterable) {
        if (iterable == null) {
            return null;
        }

        return new IterableDataModel<>(iterable);
    }

    /**
     * Joins all elements of the given array to a single string, separated by the given separator.
     *
     * @param array The array to be joined.
     * @param separator The separator to be used. If null, then it defaults to empty string.
     * @return All elements of the given array as a single string, separated by the given separator.
     * @throws IllegalArgumentException When the given array is not an array at all.
     * @since 1.3
     */
    public static String joinArray(Object array, String separator) {
        if (array == null) {
            return null;
        }

        if (!array.getClass().isArray()) {
            throw new IllegalArgumentException(ERROR_NOT_AN_ARRAY.formatted(array.getClass()));
        }

        var builder = new StringBuilder();

        for (var i = 0; i < Array.getLength(array); i++) {
            if (i > 0 && separator != null) {
                builder.append(separator);
            }

            builder.append(Array.get(array, i));
        }

        return builder.toString();
    }

    /**
     * Joins all elements of the given collection to a single string, separated by the given separator.
     *
     * @param <E> The generic collection element type.
     * @param collection The collection to be joined.
     * @param separator The separator to be used. If null, then it defaults to empty string.
     * @return All elements of the given collection as a single string, separated by the given separator.
     * @since 1.3
     */
    public static <E> String joinCollection(Collection<E> collection, String separator) {
        if (collection == null) {
            return null;
        }

        var builder = new StringBuilder();
        var i = 0;

        for (E element : collection) {
            if (i++ > 0 && separator != null) {
                builder.append(separator);
            }

            builder.append(element);
        }

        return builder.toString();
    }

    /**
     * Joins all elements of the given map to a single string, separated by the given key-value pair separator and entry separator.
     *
     * @param <K> The generic map key type.
     * @param <V> The generic map value type.
     * @param map The map to be joined.
     * @param pairSeparator The key-value pair separator to be used. If null, then it defaults to empty string.
     * @param entrySeparator The entry separator to be used. If null, then it defaults to empty string.
     * @return All elements of the given map as a single string, separated by the given separators.
     * @since 1.3
     */
    public static <K, V> String joinMap(Map<K, V> map, String pairSeparator, String entrySeparator) {
        if (map == null) {
            return null;
        }

        var builder = new StringBuilder();
        var i = 0;

        for (var entry : map.entrySet()) {
            if (i++ > 0 && entrySeparator != null) {
                builder.append(entrySeparator);
            }

            builder.append(entry.getKey());

            if (pairSeparator != null) {
                builder.append(pairSeparator);
            }

            builder.append(entry.getValue());
        }

        return builder.toString();
    }

    /**
     * Splits the given array into an array of subarrays of the given fragment size. This is useful for creating nested <code>&lt;ui:repeat&gt;</code>
     * structures, for example, when positioning a list of items into a grid based layout system such as Twitter Bootstrap.
     *
     * @param array The array to be split.
     * @param fragmentSize The size of each subarray.
     * @return A new array consisting of subarrays of the given array.
     * @throws IllegalArgumentException When the fragment size is less than 1.
     * @since 1.6
     */
    public static Object[][] splitArray(Object array, int fragmentSize) {
        if (isEmpty(array)) {
            return new Object[0][];
        }

        if (!array.getClass().isArray()) {
            throw new IllegalArgumentException(ERROR_NOT_AN_ARRAY.formatted(array.getClass()));
        }

        if (fragmentSize < 1) {
            throw new IllegalArgumentException(ERROR_INVALID_FRAGMENT_SIZE.formatted(fragmentSize));
        }

        var sourceSize = Array.getLength(array);
        var arrays = new Object[(sourceSize + fragmentSize - 1) / fragmentSize][];

        for (int i = 0, j = 0; i < sourceSize; i += fragmentSize, j++) {
            var fragment = new Object[Math.min(fragmentSize, sourceSize - i)];

            for (int k = 0; k < fragment.length; k++) {
                fragment[k] = Array.get(array, i + k);
            }

            arrays[j] = fragment;
        }

        return arrays;
    }

    /**
     * Splits the given list into a list of sublists of the given fragment size. This is useful for creating nested <code>&lt;ui:repeat&gt;</code> structures,
     * for example, when positioning a list of items into a grid based layout system such as Twitter Bootstrap.
     *
     * @param <E> The generic list element type.
     * @param list The list to be split.
     * @param fragmentSize The size of each sublist.
     * @return A new list consisting of sublists of the given list.
     * @throws IllegalArgumentException When the fragment size is less than 1.
     * @since 1.6
     */
    public static <E> List<List<E>> splitList(List<E> list, int fragmentSize) {
        if (isEmpty(list)) {
            return Collections.emptyList();
        }

        if (fragmentSize < 1) {
            throw new IllegalArgumentException(ERROR_INVALID_FRAGMENT_SIZE.formatted(fragmentSize));
        }

        var sourceSize = list.size();
        List<List<E>> lists = new ArrayList<>((sourceSize + fragmentSize - 1) / fragmentSize);

        for (var i = 0; i < sourceSize; i += fragmentSize) {
            lists.add(list.subList(i, Math.min(i + fragmentSize, sourceSize)));
        }

        return lists;
    }

    /**
     * Encode given object as JSON. Currently, this delegates directly to {@link Json#encode(Object)}.
     *
     * @param object Object to be encoded as JSON.
     * @return The encoded JSON string.
     * @see Json#encode(Object)
     * @since 1.5
     */
    public static String toJson(Object object) {
        return Json.encode(object);
    }

    /**
     * Print the stack trace of the given exception.
     *
     * @param exception The exception to print the stack trace for.
     * @return The printed stack trace.
     */
    public static String printStackTrace(Throwable exception) {
        if (exception == null) {
            return null;
        }

        var stringWriter = new StringWriter();
        exception.printStackTrace(new PrintWriter(stringWriter, true));
        return stringWriter.toString();
    }

    /**
     * Convert given object to string using {@link Converter#getAsString(FacesContext, UIComponent, Object)} of the converter identified by the given converter
     * ID, invoked with {@link FacesContext#getCurrentInstance()}, {@link UIComponent#getCurrentComponent(FacesContext)} and given object as arguments.
     *
     * @param converterId The converter ID of the desired converter instance.
     * @param object The object to be converted to {@link String} by the converter identified by given converter ID.
     * @return The result of {@link Converter#getAsString(FacesContext, UIComponent, Object)} of the converter identified by the given converter ID, invoked
     * with {@link FacesContext#getCurrentInstance()}, {@link UIComponent#getCurrentComponent(FacesContext)} and given object as arguments.
     * @throws IllegalArgumentException When no converter instance can be associated with the given converter ID.
     * @since 3.10
     */
    public static String convert(String converterId, Object object) {
        var context = Faces.getContext();
        Converter<Object> converter = createConverter(context, converterId);

        if (converter == null) {
            throw new IllegalArgumentException(ERROR_INVALID_CONVERTER_ID.formatted(converterId));
        }

        return converter.getAsString(context, getCurrentComponent(context), object);
    }

}
