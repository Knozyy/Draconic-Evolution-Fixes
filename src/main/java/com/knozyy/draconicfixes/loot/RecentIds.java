package com.knozyy.draconicfixes.loot;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.UUID;

/**
 * Remembers the last {@code capacity} ids with constant-time lookup; the oldest id is dropped when it is full.
 * Not thread safe: only used from the server thread. No Minecraft classes, so it can be unit tested.
 */
public final class RecentIds {

    private final int capacity;
    private final LinkedHashSet<UUID> ids = new LinkedHashSet<>();

    public RecentIds(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be at least 1");
        this.capacity = capacity;
    }

    public boolean contains(UUID id) {
        return ids.contains(id);
    }

    /** @return true if the id was not remembered yet. */
    public boolean add(UUID id) {
        if (!ids.add(id)) {
            return false;
        }
        if (ids.size() > capacity) {
            Iterator<UUID> oldest = ids.iterator();
            oldest.next();
            oldest.remove();
        }
        return true;
    }

    public int size() {
        return ids.size();
    }
}
