package service;

import java.util.ArrayList;

import model.Ride;

public class RideService {
    private ArrayList<Ride> rides = new ArrayList<Ride>();
    private int nextId = 1;

    public String createRideId() {
        return "RM-" + String.format("%03d", nextId++);
    }

    public boolean addRide(Ride ride) {
        if (searchRide(ride.getRideId()) != null) {
            return false;
        }
        rides.add(ride);
        return true;
    }

    public ArrayList<Ride> getAllRides() {
        return new ArrayList<Ride>(rides);
    }

    public Ride searchRide(String id) {
        for (Ride ride : rides) {
            if (ride.getRideId().equalsIgnoreCase(id)) {
                return ride;
            }
        }
        return null;
    }

    public boolean updateRide(String id, String pickup, String destination,
                              String departureTime, int totalSeats, int fare) {
        Ride ride = searchRide(id);
        if (ride == null) return false;

        int booked = ride.getTotalSeats() - ride.getAvailableSeats();
        if (totalSeats < booked) return false;

        ride.setPickup(pickup);
        ride.setDestination(destination);
        ride.setDepartureTime(departureTime);
        ride.setTotalSeats(totalSeats);
        ride.setAvailableSeats(totalSeats - booked);
        ride.setFare(fare);

        if (ride.getAvailableSeats() == 0 && ride.getStatus().equals("Open")) {
            ride.setStatus("Full");
        } else if (ride.getAvailableSeats() > 0 && ride.getStatus().equals("Full")) {
            ride.setStatus("Open");
        }
        return true;
    }

    public boolean updateStatus(String id, String status) {
        Ride ride = searchRide(id);
        if (ride == null) return false;
        if (status.equals("Open") && ride.getAvailableSeats() == 0) return false;
        ride.setStatus(status);
        return true;
    }

    public int joinRide(String id) {
        Ride ride = searchRide(id);
        if (ride == null) return 1;
        if (!ride.getStatus().equals("Open") || ride.getAvailableSeats() == 0) return 2;

        ride.setAvailableSeats(ride.getAvailableSeats() - 1);
        if (ride.getAvailableSeats() == 0) {
            ride.setStatus("Full");
        }
        return 0;
    }

    public boolean deleteRide(String id) {
        Ride ride = searchRide(id);
        if (ride == null) return false;
        rides.remove(ride);
        return true;
    }
}