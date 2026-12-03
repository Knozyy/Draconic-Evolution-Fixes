package com.knozyy.draconicfixes.altar;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GuardianDropsTest {

    @Test
    void parsesFixedCount() {
        GuardianDrops.Entry e = GuardianDrops.parse("draconicevolution:dragon_heart;1;1.0");
        assertNotNull(e);
        assertEquals("draconicevolution:dragon_heart", e.itemId());
        assertEquals(1, e.min());
        assertEquals(1, e.max());
        assertEquals(1.0, e.chance());
    }

    @Test
    void parsesRangeAndSpaces() {
        GuardianDrops.Entry e = GuardianDrops.parse(" draconicevolution:chaos_shard ; 2-5 ; 0.25 ");
        assertNotNull(e);
        assertEquals("draconicevolution:chaos_shard", e.itemId());
        assertEquals(2, e.min());
        assertEquals(5, e.max());
        assertEquals(0.25, e.chance());
    }

    @Test
    void chanceIsOptionalAndDefaultsToAlways() {
        GuardianDrops.Entry e = GuardianDrops.parse("minecraft:nether_star;3");
        assertNotNull(e);
        assertEquals(1.0, e.chance());
    }

    @Test
    void rejectsBrokenEntries() {
        assertNull(GuardianDrops.parse(""));
        assertNull(GuardianDrops.parse("minecraft:nether_star"));          // no count
        assertNull(GuardianDrops.parse("nether star;1;1"));                // not an id
        assertNull(GuardianDrops.parse("minecraft:nether_star;0;1"));      // nothing would drop
        assertNull(GuardianDrops.parse("minecraft:nether_star;5-2;1"));    // min > max
        assertNull(GuardianDrops.parse("minecraft:nether_star;1;1.5"));    // chance above 1
        assertNull(GuardianDrops.parse("minecraft:nether_star;1;-0.1"));   // chance below 0
        assertNull(GuardianDrops.parse("minecraft:nether_star;x;1"));
        assertNull(GuardianDrops.parse("minecraft:nether_star;1;1;extra"));
        assertNull(GuardianDrops.parse(null));
    }

    @Test
    void rollRespectsChanceAndRange() {
        GuardianDrops.Entry always = GuardianDrops.parse("minecraft:diamond;2-4;1");
        GuardianDrops.Entry never = GuardianDrops.parse("minecraft:diamond;2-4;0");
        Random random = new Random(42);
        for (int i = 0; i < 200; i++) {
            int count = GuardianDrops.roll(always, random);
            assertTrue(count >= 2 && count <= 4, "count " + count);
            assertEquals(0, GuardianDrops.roll(never, random));
        }
    }

    @Test
    void halfChanceDropsRoughlyHalfTheTime() {
        GuardianDrops.Entry half = GuardianDrops.parse("minecraft:diamond;1;0.5");
        Random random = new Random(7);
        int drops = 0;
        for (int i = 0; i < 10000; i++) {
            drops += GuardianDrops.roll(half, random);
        }
        assertTrue(drops > 4700 && drops < 5300, "drops " + drops);
    }
}
