package org.example;

import org.example.data_structures.LinkedList;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
    Tests for the custom LinkedList.
*/

public class LinkedListTest {

    @Test
    public void addIncreasesSize(){
        LinkedList<String> list = new LinkedList<>();
        assertTrue(list.isEmpty());

        list.add("a");
        list.add("b");

        assertEquals(2, list.size());
        assertFalse(list.isEmpty());
    }

    @Test
    public void getReturnsItemsInTheOrderAdded(){
        LinkedList<String> list = new LinkedList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }

    @Test
    public void getOutsideTheListThrows(){
        LinkedList<String> list = new LinkedList<>();
        list.add("a");

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }

    @Test
    public void removeWorksForHeadMiddleAndTail(){
        LinkedList<String> list = new LinkedList<>();
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        assertTrue(list.remove("a"));   // head
        assertTrue(list.remove("c"));   // middle
        assertTrue(list.remove("d"));   // tail

        assertEquals(1, list.size());
        assertEquals("b", list.get(0));

        // Adding after removing the tail must still work
        list.add("e");
        assertEquals("e", list.get(1));
    }

    @Test
    public void iteratingVisitsEveryItemAndHandlesEmptyList(){
        LinkedList<String> list = new LinkedList<>();

        int count = 0;
        for(String item : list) count++;
        assertEquals(0, count);   // an empty list doesn't crash

        list.add("a");
        list.add("b");
        list.add("c");

        StringBuilder visited = new StringBuilder();
        for(String item : list) visited.append(item);
        assertEquals("abc", visited.toString());   // every item, including the last
    }
}
