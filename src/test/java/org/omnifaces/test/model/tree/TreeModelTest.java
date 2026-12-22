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
package org.omnifaces.test.model.tree;

import static java.util.stream.Collectors.toList;
import static java.util.stream.IntStream.range;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.Concurrency.DEFAULT_ITERATIONS;
import static org.omnifaces.test.Concurrency.testThreadSafety;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.omnifaces.model.tree.AbstractTreeModel;
import org.omnifaces.model.tree.ListTreeModel;
import org.omnifaces.model.tree.SortedTreeModel;
import org.omnifaces.model.tree.TreeModel;

class TreeModelTest {

    @Test
    void testTree() {
        TreeModel<String> tree = new ListTreeModel<>();
        TreeModel<String> one = tree.addChild("One");
        TreeModel<String> two = one.addChild("Two");
        TreeModel<String> three = two.getParent().addChild("Three");
        TreeModel<String> four = three.getParent().getParent().addChild("Four");
        TreeModel<String> five = four.addChild("Five");
        assertEquals("[One[Two, Three], Four[Five]]", tree.toString());
        assertEquals(null, one.getPreviousSibling());
        assertEquals(four, one.getNextSibling());
        assertEquals(three, five.getPreviousSibling());
        assertEquals(null, five.getNextSibling());

        three.remove();
        assertEquals("[One[Two], Four[Five]]", tree.toString());

        four.remove();
        assertEquals("[One[Two]]", tree.toString());

        one.addChildNode(three);
        assertEquals("[One[Two, Three]]", tree.toString());

        TreeModel<String> copy = new ListTreeModel<>();
        copy.addChild("One").addChild("Two").getParent().addChild("Three");
        assertEquals("[One[Two, Three]]", copy.toString());
        assertEquals(copy, tree, tree + " equals " + copy);

        TreeModel<String> copyOne = copy.getChildren().iterator().next();
        assertEquals("One[Two, Three]", one.toString());
        assertEquals("One[Two, Three]", copyOne.toString());
        assertEquals(copyOne, one, one + " equals " + copyOne);

        copy.setData("Copy");
        assertEquals("One[Two, Three]", one.toString());
        assertEquals("One[Two, Three]", copyOne.toString());
        assertNotEquals(copyOne, one, one + " equals not " + copyOne);
    }

    @Test
    void testSortedTreeIndexFollowsSortOrder() {
        TreeModel<String> tree = new SortedTreeModel<>();
        TreeModel<String> b = tree.addChild("B");
        TreeModel<String> c = tree.addChild("C");
        TreeModel<String> a = tree.addChild("A");
        TreeModel<String> ab = a.addChild("B");
        TreeModel<String> aa = a.addChild("A");
        assertEquals("[A[A, B], B, C]", tree.toString());

        assertEquals("0", a.getIndex());
        assertEquals("1", b.getIndex());
        assertEquals("2", c.getIndex());
        assertEquals("0_0", aa.getIndex());
        assertEquals("0_1", ab.getIndex());

        assertTrue(a.isFirst());
        assertFalse(b.isFirst());
        assertFalse(a.isLast());
        assertTrue(c.isLast());

        assertSame(b, a.getNextSibling());
        assertSame(c, b.getNextSibling());
        assertNull(c.getNextSibling());
        assertNull(a.getPreviousSibling());
        assertSame(a, b.getPreviousSibling());
        assertSame(b, c.getPreviousSibling());

        a.remove();
        assertEquals("[B, C]", tree.toString());
        assertEquals("0", b.getIndex());
        assertEquals("1", c.getIndex());
    }

    @Test
    void testSortedTreeChildrenFollowReplacedChild() {
        TreeModel<String> tree = new SortedTreeModel<>();
        TreeModel<String> a = tree.addChild("A");
        TreeModel<String> b = tree.addChild("B");
        assertEquals("[A, B]", tree.getChildren().toString());

        b.remove();
        TreeModel<String> c = tree.addChild("C");
        assertEquals("[A, C]", tree.getChildren().toString());
        assertSame(c, a.getNextSibling());
    }

    @Test
    void testSortedTreeReturnsExistingChildForDuplicate() {
        TreeModel<String> tree = new SortedTreeModel<>();
        TreeModel<String> a = tree.addChild("A");
        TreeModel<String> b = tree.addChild("B");
        assertSame(b, tree.addChild("B"));
        assertSame(a, tree.addChildNode(a));

        tree.addChild("A").addChild("X");
        assertEquals("[A[X], B]", tree.toString());

        TreeModel<String> otherTree = new SortedTreeModel<>();
        TreeModel<String> otherB = otherTree.addChild("B");
        assertSame(b, tree.addChildNode(otherB));
        assertSame(otherTree, otherB.getParent());
        assertEquals("[A[X], B]", tree.toString());
    }

    @Test
    void testSortedTreeReturnsExistingChildForDataComparingAsEqual() {
        TreeModel<BigDecimal> tree = new SortedTreeModel<>();
        TreeModel<BigDecimal> one = tree.addChild(new BigDecimal("1.0"));
        assertSame(one, tree.addChild(new BigDecimal("1.00")));
        assertEquals("[1.0]", tree.toString());
    }

    @Test
    void testSortedTreeTreatsNullDataAsEqual() {
        TreeModel<String> tree = new SortedTreeModel<>();
        tree.addChild("A");
        TreeModel<String> empty = tree.addChild(null);
        assertSame(empty, tree.addChild(null));
        assertEquals("[, A]", tree.toString());

        empty.remove();
        assertEquals("[A]", tree.toString());
    }

    @Test
    void testLinkedHashSetTreeReturnsExistingChildForDuplicate() {
        TreeModel<String> tree = new LinkedHashSetTreeModel();
        TreeModel<String> b = tree.addChild("B");
        tree.addChild("A");
        assertSame(b, tree.addChild("B"));
        assertEquals("[B, A]", tree.toString());
    }

    @Test
    void testListTreeAcceptsDuplicate() {
        TreeModel<String> tree = new ListTreeModel<>();
        TreeModel<String> a = tree.addChild("A");
        assertNotSame(a, tree.addChild("A"));
        assertEquals("[A, A]", tree.toString());
    }

    @Test
    void testListTreeIndexFollowsInsertionOrder() {
        TreeModel<String> tree = new ListTreeModel<>();
        TreeModel<String> b = tree.addChild("B");
        TreeModel<String> a = tree.addChild("A");
        assertEquals("0", b.getIndex());
        assertEquals("1", a.getIndex());
        assertTrue(b.isFirst());
        assertTrue(a.isLast());

        b.remove();
        assertEquals("0", a.getIndex());
        assertTrue(a.isFirst());
        assertTrue(a.isLast());
    }

    @Test
    void testOverriddenGetChildrenCanUsePositionOfChild() {
        TreeModel<String> tree = new LastChildOmittingTreeModel();
        tree.addChild("A");
        tree.addChild("B");
        assertEquals("[A]", tree.getChildren().toString());
    }

    @Test
    void testRemoveSiblingsConcurrently() {
        TreeModel<Integer> tree = new ListTreeModel<>();
        List<TreeModel<Integer>> removedChildren = range(0, DEFAULT_ITERATIONS).mapToObj(tree::addChild).collect(toList());
        List<TreeModel<Integer>> remainingChildren = range(0, DEFAULT_ITERATIONS).mapToObj(tree::addChild).collect(toList());

        testThreadSafety(i -> removedChildren.get(i).remove());

        assertEquals(remainingChildren, tree.getChildren());
        range(0, DEFAULT_ITERATIONS).forEach(i -> assertEquals(String.valueOf(i), remainingChildren.get(i).getIndex()));
    }

    public static class LinkedHashSetTreeModel extends AbstractTreeModel<String> {

        private static final long serialVersionUID = 1L;

        @Override
        protected Collection<TreeModel<String>> createChildren() {
            return new LinkedHashSet<>();
        }

    }

    public static class LastChildOmittingTreeModel extends ListTreeModel<String> {

        private static final long serialVersionUID = 1L;

        @Override
        public List<TreeModel<String>> getChildren() {
            return super.getChildren().stream().filter(child -> !child.isLast()).collect(toList());
        }

    }

}
