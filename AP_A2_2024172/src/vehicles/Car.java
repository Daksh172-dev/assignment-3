package vehicles;


import exceptions.*;
import interfaces.*;

public class Car extends LandVehicle implements FuelConsumable, PassengerCarrier, Maintainable {
    private double fuelLevel;
    private final int passengerCapacity = 5;
    private int currentPassengers;
    private boolean maintenanceNeeded;

    public Car(String id, String model, double maxSpeed) throws InvalidOperationException {
        super(id, model, maxSpeed, 4);
        this.fuelLevel = 0.0;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
    }

    public Car(String id, String model, double maxSpeed, double initialMileage) throws InvalidOperationException {
        this(id, model, maxSpeed);
        if (initialMileage < 0) {
            throw new InvalidOperationException("Initial mileage cannot be negative.");
        }
        updateMileage(initialMileage);
        if (needsMaintenance()) {
            scheduleMaintenance();
        }
    }

    public Car(String id, String model, double maxSpeed, double mileage, double fuel, int passengers) throws InvalidOperationException {
        this(id, model, maxSpeed);
        updateMileage(mileage);
        this.fuelLevel = fuel;
        this.currentPassengers = passengers;
        if (mileage > 10000) scheduleMaintenance();
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("distance cannot be negative");
        consumeFuel(distance);
        updateMileage(distance);
        System.out.printf("car %s (%s) is driving on the road for %.1f km.%n", getId(), getModel(), distance);
        if(needsMaintenance()) System.out.printf("Car %s needs maintenance!%n", getId());
    }

    @Override
    public double calculateFuelEfficiency() {
        return 15.0; // km/l
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("refuel amount must be positive");
        this.fuelLevel += amount;
        System.out.printf("car %s refueled with %.1f liters. Current fuel: %.1f L.%n", getId(), amount, fuelLevel);
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientFuelException("Not enough fuel for the journey");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException {
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Passenger capacity exceeded");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count > currentPassengers) {
            throw new InvalidOperationException("Cannot disembark more passengers than are currently on board.");
        }
        currentPassengers -= count;
    }

    @Override
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    @Override
    public int getCurrentPassengers() {
        return currentPassengers;
    }

    @Override
    public void scheduleMaintenance() {
        this.maintenanceNeeded = true;
    }

    @Override
    public boolean needsMaintenance() {
        return getCurrentMileage() > 10000 || maintenanceNeeded;
    }

    @Override
    public void performMaintenance() {
        this.maintenanceNeeded = false;
        System.out.printf("Maintenance performed on Car %s.%n", getId());
    }

    @Override
    public String toCsvString() {
        return String.format("Car,%s,%s,%.1f,%.1f,%.1f,%d",
                getId(), getModel(), getMaxSpeed(), getCurrentMileage(), getFuelLevel(), getCurrentPassengers());
    }
}