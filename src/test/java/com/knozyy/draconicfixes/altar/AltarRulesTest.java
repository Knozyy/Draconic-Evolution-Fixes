package com.knozyy.draconicfixes.altar;

import org.junit.jupiter.api.Test;

import static com.knozyy.draconicfixes.altar.AltarRules.Result.*;
import static com.knozyy.draconicfixes.altar.AltarRules.evaluate;
import static com.knozyy.draconicfixes.altar.AltarRules.isGeneratedIsland;
import static com.knozyy.draconicfixes.altar.AltarRules.payFromOffHand;
import static com.knozyy.draconicfixes.altar.AltarRules.withinIsland;
import static org.junit.jupiter.api.Assertions.*;

class AltarRulesTest {

    @Test
    void happyPath() {
        assertEquals(OK, evaluate(true, true, false, false, true, false, 4, 4));
    }

    @Test
    void disabledWinsOverEverything() {
        assertEquals(DISABLED, evaluate(false, false, true, false, false, false, 0, 4));
    }

    @Test
    void notIslandBeforeFight() {
        assertEquals(NOT_ISLAND, evaluate(true, false, true, false, true, false, 4, 4));
    }

    @Test
    void fightActiveRefusesBeforeCost() {
        assertEquals(ALREADY_AWAKE, evaluate(true, true, true, false, true, false, 64, 4));
    }

    @Test
    void existingCrystalRefusesBeforeCost() {
        // The old crystal must be broken for its shards first; nothing is taken, not even in creative.
        assertEquals(CRYSTAL_PRESENT, evaluate(true, true, false, true, true, false, 64, 4));
        assertEquals(CRYSTAL_PRESENT, evaluate(true, true, false, true, false, true, 0, 4));
    }

    @Test
    void runningFightIsReportedBeforeTheCrystal() {
        assertEquals(ALREADY_AWAKE, evaluate(true, true, true, true, true, false, 64, 4));
    }

    @Test
    void misconfiguredCostRefuses() {
        assertEquals(MISCONFIGURED, evaluate(true, true, false, false, false, false, 64, 4));
        assertEquals(MISCONFIGURED, evaluate(true, true, false, false, false, true, 0, 4));
    }

    @Test
    void notEnoughItems() {
        assertEquals(MISSING_COST, evaluate(true, true, false, false, true, false, 3, 4));
    }

    @Test
    void creativeSkipsCost() {
        assertEquals(OK, evaluate(true, true, false, false, true, true, 0, 4));
    }

    @Test
    void radiusEdgeIsInside() {
        assertTrue(withinIsland(0, 0, 400, 0, 80));
        assertFalse(withinIsland(0, 0, 401, 0, 80));
        assertFalse(withinIsland(10000, 10000, 10283, 10283, 80)); // diagonal ~400.2 > 400
    }

    @Test
    void mainHandPaysWhenItHasEnough() {
        assertFalse(payFromOffHand(4, 64, 4));
        assertFalse(payFromOffHand(64, 0, 4));
    }

    @Test
    void offHandPaysWhenMainHandIsShort() {
        assertTrue(payFromOffHand(0, 4, 4));
        assertTrue(payFromOffHand(3, 16, 4));
    }

    @Test
    void neitherHandHasEnoughStaysOnMainHand() {
        // Stacks are not combined across hands: 2 + 3 is still "missing cost".
        assertFalse(payFromOffHand(2, 3, 4));
    }

    @Test
    void originChunkZeroIsNoIsland() {
        assertFalse(isGeneratedIsland(0, 0));
        assertTrue(isGeneratedIsland(625, 0));
    }
}
