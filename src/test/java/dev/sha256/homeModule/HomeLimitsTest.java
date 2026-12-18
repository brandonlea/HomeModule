package dev.sha256.homeModule;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeLimitsTest {

    @Test
    void usesTheDefaultWithoutALimitPermission() {
        assertEquals(1, HomeLimits.highest(List.of("homes.use", "warps.use"), 1));
    }

    @Test
    void usesTheHighestLimit() {
        assertEquals(10, HomeLimits.highest(List.of("homes.limit.3", "homes.limit.10", "homes.limit.5"), 1));
    }

    @Test
    void aPermissionCanLowerTheDefault() {
        assertEquals(0, HomeLimits.highest(List.of("homes.limit.0"), 3));
    }

    @Test
    void ignoresLimitsThatAreNotNumbers() {
        assertEquals(2, HomeLimits.highest(List.of("homes.limit.*", "homes.limit.vip", "homes.limit."), 2));
    }
}
