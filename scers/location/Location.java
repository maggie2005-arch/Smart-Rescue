package scers.location;

import java.util.List;

/** A place in the city, with an address and map coordinates. */
public class Location {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final String address;
    private final double latitude;
    private final double longitude;

    public Location(String address, double latitude, double longitude) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("A location needs an address.");
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordinates are out of range.");
        }
        this.address = address.trim();
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    /** Straight-line distance in kilometres (haversine formula). */
    public double distanceTo(Location other) {
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** The city zones a reporter can choose from; each zone has known coordinates. */
    public static List<Location> cityZones() {
        return List.of(
                new Location("City Centre", 51.7520, -0.2370),
                new Location("North District", 51.7800, -0.2300),
                new Location("South District", 51.7250, -0.2400),
                new Location("East District", 51.7550, -0.2000),
                new Location("West District", 51.7500, -0.2800),
                new Location("Ring Road", 51.7650, -0.2550));
    }

    @Override
    public String toString() {
        return address;
    }
}
