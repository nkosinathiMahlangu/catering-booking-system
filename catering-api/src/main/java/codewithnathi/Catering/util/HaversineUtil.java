package codewithnathi.Catering.util;

/**
 * Utility for computing the great-circle distance between two geographic
 * coordinates using the Haversine formula.
 * <p>
 * Used to determine how far an event venue is from the caterer's base location
 * so that the transport fee (configured in the business settings) can be calculated.
 * </p>
 */
public final class HaversineUtil {

    /** Mean radius of the Earth in kilometres, used by the Haversine formula. */
    private static final double EARTH_RADIUS_KM = 6371.0;

    private HaversineUtil() {
        // utility class — no instances
    }

    /**
     * Calculates great-circle distance in kilometres between two coordinates
     * using the Haversine formula, rounded to 2 decimal places.
     *
     * @param lat1 latitude of point 1 in decimal degrees
     * @param lon1 longitude of point 1 in decimal degrees
     * @param lat2 latitude of point 2 in decimal degrees
     * @param lon2 longitude of point 2 in decimal degrees
     * @return the distance between the two points in kilometres, rounded to 2 dp
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        // 1. Convert the differences in latitude/longitude from degrees to radians,
        //    because the trigonometric functions operate on radians.
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        // 2. Convert the two latitudes to radians for use in the formula.
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);

        // 3. Haversine 'a' term: the square of half the chord length between the points.
        //    a = sin²(Δlat/2) + cos(lat1)·cos(lat2)·sin²(Δlon/2)
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        // 4. Angular distance in radians: c = 2·atan2(√a, √(1−a)).
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // 5. Multiply by the Earth's radius to get the surface distance in km.
        double distance = EARTH_RADIUS_KM * c;

        // 6. Round to 2 decimal places for display and fee calculation.
        return Math.round(distance * 100.0) / 100.0;
    }
}
