package com.example.rgr_kitpo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import com.example.rgr_kitpo.list.SinglyLinkedList;
import com.example.rgr_kitpo.type.Comparator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Юнит-тесты односвязного списка (порт ЛР1, вариант СД 5). */
public class SinglyLinkedListTest {

    private static final Comparator INT_COMPARATOR =
            (o1, o2) -> Integer.compare((Integer) o1, (Integer) o2);

    @Test
    public void newListIsEmpty() {
        SinglyLinkedList list = new SinglyLinkedList();
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());
    }

    @Test
    public void addToEndKeepsOrder() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(3);
        list.addToEnd(1);
        list.addToEnd(4);
        assertEquals(3, list.size());
        assertEquals("[3, 1, 4]", list.toString());
        assertEquals(3, list.get(0));
        assertEquals(1, list.get(1));
        assertEquals(4, list.get(2));
    }

    @Test
    public void insertAtHeadMiddleAndTail() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd("b");
        list.addToEnd("c");

        list.insert(0, "a");           // в голову
        list.insert(2, "x");           // в середину
        list.insert(list.size(), "z"); // в конец
        assertEquals(5, list.size());
        assertEquals("[a, b, x, c, z]", list.toString());
    }

    @Test
    public void insertOutOfBoundsThrows() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(1);
        assertThrows(IndexOutOfBoundsException.class, () -> list.insert(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.insert(2, 0));
    }

    @Test
    public void removeHeadMiddleTailReturnsValueAndUpdatesTail() {
        SinglyLinkedList list = new SinglyLinkedList();
        for (int i = 1; i <= 4; i++) {
            list.addToEnd(i); // [1, 2, 3, 4]
        }

        assertEquals(1, list.remove(0)); // голова
        assertEquals("[2, 3, 4]", list.toString());
        assertEquals(3, list.remove(1)); // середина
        assertEquals("[2, 4]", list.toString());
        assertEquals(4, list.remove(1)); // хвост
        assertEquals("[2]", list.toString());

        list.addToEnd(5); // tail должен указывать на 2
        assertEquals("[2, 5]", list.toString());
    }

    @Test
    public void removeOnlyElementClearsTail() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd("solo");
        assertEquals("solo", list.remove(0));
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());

        list.addToEnd("next");
        assertEquals("[next]", list.toString());
    }

    @Test
    public void getAndRemoveOutOfBoundsThrow() {
        SinglyLinkedList list = new SinglyLinkedList();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
        list.addToEnd(1);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
    }

    @Test
    public void forEachVisitsAllElementsInOrder() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd("a");
        list.addToEnd("b");
        list.addToEnd("c");
        StringBuilder sb = new StringBuilder();
        list.forEach(obj -> sb.append(obj));
        assertEquals("abc", sb.toString());
    }

    @Test
    public void firstThatReturnsFirstMatchOrNull() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(1);
        list.addToEnd(5);
        list.addToEnd(7);
        assertEquals(5, list.firstThat(obj -> ((Integer) obj) > 3));
        assertNull(list.firstThat(obj -> ((Integer) obj) > 100));
    }

    @Test
    public void sortEmptyAndSingleListIsNoOp() {
        SinglyLinkedList empty = new SinglyLinkedList();
        empty.sort(INT_COMPARATOR);
        assertEquals(0, empty.size());

        SinglyLinkedList single = new SinglyLinkedList();
        single.addToEnd(42);
        single.sort(INT_COMPARATOR);
        assertEquals("[42]", single.toString());
    }

    @Test
    public void sortOrdersElementsAndKeepsTailConsistent() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(3);
        list.addToEnd(1);
        list.addToEnd(4);
        list.addToEnd(1);
        list.addToEnd(5);
        list.sort(INT_COMPARATOR);
        assertEquals("[1, 1, 3, 4, 5]", list.toString());
        assertEquals(5, list.size());

        list.addToEnd(0); // после сортировки tail должен быть корректным
        assertEquals("[1, 1, 3, 4, 5, 0]", list.toString());
    }

    @Test
    public void sortMatchesReferenceForRandomData() {
        List<Integer> data = new ArrayList<>();
        Random random = new Random(42);
        for (int i = 0; i < 200; i++) {
            data.add(random.nextInt(1000));
        }
        SinglyLinkedList list = new SinglyLinkedList();
        for (Integer value : data) {
            list.addToEnd(value);
        }
        list.sort(INT_COMPARATOR);

        List<Integer> expected = new ArrayList<>(data);
        Collections.sort(expected);
        assertEquals(expected.toString(), list.toString());
    }

    @Test
    public void clearResetsList() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(1);
        list.addToEnd(2);
        list.clear();
        assertEquals(0, list.size());
        assertEquals("[]", list.toString());

        list.addToEnd(3);
        assertEquals("[3]", list.toString());
    }

    @Test
    public void toArrayListReturnsIndependentCopy() {
        SinglyLinkedList list = new SinglyLinkedList();
        list.addToEnd(1);
        list.addToEnd(2);
        List<Object> copy = list.toArrayList();
        assertEquals(2, copy.size());
        copy.clear();
        assertEquals(2, list.size());
    }
}