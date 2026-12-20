package model;

public class Ride {
    private String rideId;
    private Student host;
    private String pickup;
    private String destination;
    private String departureTime;
    private int totalSeats;
    private int availableSeats;
    private int fare;
    private String status;

    public Ride(String rideId, Student host, String pickup, String destination,
                String departureTime, int totalSeats, int availableSeats,
                int fare, String status) {
        this.rideId = rideId;
        this.host = host;
        this.pickup = pickup;
        this.destination = destination;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.fare = fare;
        this.status = status;
    }

    public String getRideId() { return rideId; }
    public Student getHost() { return host; }
    public String getPickup() { return pickup; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public int getFare() { return fare; }
    public String getStatus() { return status; }

    public void setHost(Student host) { this.host = host; }
    public void setPickup(String pickup) { this.pickup = pickup; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    public void setFare(int fare) { this.fare = fare; }
    public void setStatus(String status) { this.status = status; }
}