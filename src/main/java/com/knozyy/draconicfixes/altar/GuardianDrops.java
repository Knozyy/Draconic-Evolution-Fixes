package com.knozyy.draconicfixes.altar;

import org.jetbrains.annotations.Nullable;

import java.util.Random;
import java.util.regex.Pattern;

/**
 * Pure parsing and rolling for the configurable Chaos Guardian drops (no Minecraft classes, so they can be unit tested).
 * Config format per entry: {@code item;count;chance}, count is {@code N} or {@code min-max}, chance is 0..1 (optional, 1).
 */
public final class GuardianDrops {

    public record Entry(String itemId, int min, int max, double chance) {}

    private static final Pattern ITEM_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    private GuardianDrops() {}

    /** @return the entry, or null if the text is not a valid drop entry. */
    @Nullable
    public static Entry parse(@Nullable String text) {
        if (text == null) return null;
        String[] parts = text.split(";", -1);
        if (parts.length < 2 || parts.length > 3) return null;

        String id = parts[0].trim();
        if (!ITEM_ID.matcher(id).matches()) return null;

        int min;
        int max;
        try {
            String count = parts[1].trim();
            int dash = count.indexOf('-');
            if (dash > 0) {
                min = Integer.parseInt(count.substring(0, dash).trim());
                max = Integer.parseInt(count.substring(dash + 1).trim());
            } else {
                min = max = Integer.parseInt(count);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        if (min < 1 || max < min) return null;

        double chance = 1.0;
        if (parts.length == 3) {
            try {
                chance = Double.parseDouble(parts[2].trim());
            } catch (NumberFormatException e) {
                return null;
            }
            if (!(chance >= 0.0 && chance <= 1.0)) return null;
        }
        return new Entry(id, min, max, chance);
    }

    /** @return how many of the entry's item drop this time: 0 if the chance roll fails, otherwise min..max. */
    public static int roll(Entry entry, Random random) {
        if (entry.chance() < 1.0 && random.nextDouble() >= entry.chance()) {
            return 0;
        }
        return entry.min() + random.nextInt(entry.max() - entry.min() + 1);
    }
}
