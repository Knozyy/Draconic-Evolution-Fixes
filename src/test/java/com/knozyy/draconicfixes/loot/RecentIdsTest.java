package com.knozyy.draconicfixes.loot;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RecentIdsTest {

    private static UUID id(int n) {
        return new UUID(0, n);
    }

    @Test
    void remembersAnId() {
        RecentIds ids = new RecentIds(4);
        assertFalse(ids.contains(id(1)));
        assertTrue(ids.add(id(1)));
        assertTrue(ids.contains(id(1)));
    }

    @Test
    void addingTwiceKeepsOneEntry() {
        RecentIds ids = new RecentIds(4);
        ids.add(id(1));
        assertFalse(ids.add(id(1)));
        assertEquals(1, ids.size());
    }

    @Test
    void dropsTheOldestWhenFull() {
        RecentIds ids = new RecentIds(2);
        ids.add(id(1));
        ids.add(id(2));
        ids.add(id(3));
        assertEquals(2, ids.size());
        assertFalse(ids.contains(id(1)));
        assertTrue(ids.contains(id(2)));
        assertTrue(ids.contains(id(3)));
    }

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new RecentIds(0));
    }
}
