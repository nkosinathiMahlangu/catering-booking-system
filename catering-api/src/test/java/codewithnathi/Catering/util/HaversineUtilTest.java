package codewithnathi.Catering.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pure JUnit 5 unit tests for {@link HaversineUtil}, which powers the
 * distance part of the transport-fee calculation.
 */
class HaversineUtilTest {

    @Test
    @DisplayName("Distance between identical coordinates is zero")
    void samePointIsZero() {
        double d = HaversineUtil.distanceKm(-26.2041, 28.0473, -26.2041, 28.0473);
        assertEquals(0.0, d, 0.0001);
    }

    @Test
    @DisplayName("Distance Johannesburg → Pretoria is roughly 50 km (straight-line)")
    void knownDistanceIsApproximatelyCorrect() {
        // Johannesburg (-26.2041, 28.0473) to Pretoria (-25.7479, 28.2293).
        // Straight-line distance is ~50 km; allow a tolerance since Haversine is
        // great-circle, not road distance.
        double d = HaversineUtil.distanceKm(-26.2041, 28.0473, -25.7479, 28.2293);
        assertTrue(d > 45 && d < 55, "Expected ~50km but was " + d);
    }

    @Test
    @DisplayName("Result is rounded to two decimal places")
    void resultIsRoundedToTwoDecimals() {
        double d = HaversineUtil.distanceKm(-26.2041, 28.0473, -25.7479, 28.2293);
        // Multiplying by 100 should yield a whole number if rounded to 2 dp.
        assertEquals(Math.round(d * 100.0), d * 100.0, 0.0001);
    }
}
