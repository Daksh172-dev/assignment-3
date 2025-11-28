package vehicles;

import exceptions.*;
import interfaces.*;


public class Bus extends LandVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {
    private double fuelLevel;
    private final int passengerCapacity = 50;
    private int currentPassengers;
    private final double cargoCapacity = 500.0;
    private double currentCargo;
    private boolean maintenanceNeeded;

    public Bus(String id, String model, double maxSpeed) throws InvalidOperationException {
        super(id, model, maxSpeed, 6);
        this.fuelLevel = 0.0;
        this.currentPassengers = 0;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    public Bus(String id, String model, double maxSpeed, double initialMileage) throws InvalidOperationException {
        this(id, model, maxSpeed);
        if (initialMileage < 0) {
            throw new InvalidOperationException("Initial mileage cannot be negative.");
        }
        updateMileage(initialMileage);
        if (needsMaintenance()) {
            scheduleMaintenance();
        }
    }

    public Bus(String id, String model, double maxSpeed, double mileage, double fuel, int passengers, double cargo) throws InvalidOperationException {
        this(id, model, maxSpeed);
        updateMileage(mileage);
        this.fuelLevel = fuel;
        this.currentPassengers = passengers;
        this.currentCargo = cargo;
        if (mileage > 10000) scheduleMaintenance();
    }
    public Bus(String id, String model, double maxSpeed, double initialMileage, double initialCargo) throws InvalidOperationException, OverloadException {
        this(id, model, maxSpeed, initialMileage);
        if (initialCargo < 0) {
            throw new InvalidOperationException("Initial cargo cannot be negative");
        }
        if (initialCargo > 0) {
            loadCargo(initialCargo);
        }
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        consumeFuel(distance);
        updateMileage(distance);
        System.out.printf("Bus %s (%s) is transporting passengers and cargo for %.1f km.%n", getId(), getModel(), distance);
        if (needsMaintenance()) System.out.printf("Bus %s needs maintenance!%n", getId());
    }

    @Override
    public double calculateFuelEfficiency() {
        return 10.0;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        this.fuelLevel += amount;
        System.out.printf("Bus %s refueled. Current fuel: %.1f L.%n", getId(), fuelLevel);
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientFuelException("Not enough fuel for the journey.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException {
        if (currentPassengers + count > passengerCapacity) {
            throw new OverloadException("Passenger capacity exceeded.");
        }
        currentPassengers += count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count > currentPassengers) {
            throw new InvalidOperationException("Cannot disembark more passengers than are on board.");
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
    public void loadCargo(double weight) throws OverloadException {
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cargo capacity exceeded.");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload more cargo than is loaded.");
        }
        currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    @Override
    public double getCurrentCargo() {
        return currentCargo;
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
        System.out.printf("Maintenance performed on Bus %s.%n", getId());
    }

    @Override
    public String toCsvString() {
        return String.format("Bus,%s,%s,%.1f,%.1f,%.1f,%d,%.1f",
                getId(), getModel(), getMaxSpeed(), getCurrentMileage(), getFuelLevel(), getCurrentPassengers(), getCurrentCargo());
    }
}
