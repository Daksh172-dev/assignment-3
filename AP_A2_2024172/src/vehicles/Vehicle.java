package vehicles;

import exceptions.InvalidOperationException;
import exceptions.InsufficientFuelException;

import java.util.Objects;
//Vehicle class implements Comparable to provide sort order for collection based on fuel efficiency (highest to lowest).
public abstract class Vehicle implements Comparable<Vehicle> {
    private String id;
    private String model;
    private double maxSpeed;
    private double currentMileage;

    public Vehicle(String id, String model, double maxSpeed) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidOperationException("Vehicle ID cannot be empty");
        }
        if (model == null || model.trim().isEmpty()) {
            throw new InvalidOperationException("Vehicle model cannot be null or empty");
        }
        this.id = id;
        this.model = model;
        this.maxSpeed = maxSpeed;
        this.currentMileage = 0.0;
    }

    public abstract void move(double distance) throws InvalidOperationException, InsufficientFuelException;
    public abstract double calculateFuelEfficiency();
    public abstract String toCsvString();

    public double estimateJourneyTime(double distance){
        if (maxSpeed <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        return distance / maxSpeed;
    }
    public void displayInfo() {
        System.out.printf("ID: %s, Model: %s, Max Speed: %.1f km/h, Mileage: %.1f km%n",id,model,maxSpeed,currentMileage);
    }
    protected void updateMileage(double distance){
        this.currentMileage+=distance;
    }

    public double getCurrentMileage(){
        return currentMileage;
    }

    public String getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    @Override
    public int compareTo(Vehicle other){
        return Double.compare(other.calculateFuelEfficiency(),this.calculateFuelEfficiency());
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return id.equalsIgnoreCase(vehicle.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toLowerCase());
    }
}

