package vehicles;

import exceptions.*;
import interfaces.*;


public class Truck extends LandVehicle implements FuelConsumable, CargoCarrier, Maintainable {
    private double fuelLevel;
    private final double cargoCapacity = 5000.0; // kg
    private double currentCargo;
    private boolean maintenanceNeeded;

    public Truck(String id, String model, double maxSpeed) throws InvalidOperationException {
        super(id, model, maxSpeed, 6);
        this.fuelLevel = 0.0;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    public Truck(String id, String model, double maxSpeed, double initialMileage) throws InvalidOperationException {
        this(id, model, maxSpeed);
        if (initialMileage < 0) {
            throw new InvalidOperationException("initial mileage cannot be negative.");
        }
        updateMileage(initialMileage);
        if (needsMaintenance()) {
            scheduleMaintenance();
        }
    }

    public Truck(String id, String model, double maxSpeed, double mileage, double fuel, double cargo) throws InvalidOperationException {
        this(id, model, maxSpeed);
        updateMileage(mileage);
        this.fuelLevel = fuel;
        this.currentCargo = cargo;
        if (mileage > 10000) scheduleMaintenance();
    }
    public Truck(String id, String model, double maxSpeed, double initialMileage, double initialCargo) throws InvalidOperationException, OverloadException {
        this(id, model, maxSpeed, initialMileage);
        if (initialCargo < 0) {
            throw new InvalidOperationException("Initial cargo cannot be negative.");
        }
        if (initialCargo > 0) {
            loadCargo(initialCargo);
        }
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("distance cannot be negative");
        consumeFuel(distance);
        updateMileage(distance);
        System.out.printf("truck %s (%s) is hauling cargo for %.1f km.%n", getId(), getModel(), distance);
        if(needsMaintenance()) System.out.printf("truck %s needs maintenance%n", getId());
    }

    @Override
    public double calculateFuelEfficiency() {
        double baseEfficiency = 8.0;
        if (currentCargo > cargoCapacity * 0.5) {
            return baseEfficiency * 0.9;
        }
        return baseEfficiency;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        this.fuelLevel += amount;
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
    public void loadCargo(double weight) throws OverloadException {
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cargo capacity exceeded");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload more cargo than is currently loaded");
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
        System.out.printf("Maintenance performed on Truck %s.%n", getId());
    }

    @Override
    public String toCsvString() {
        return String.format("Truck,%s,%s,%.1f,%.1f,%.1f,%.1f",
                getId(), getModel(), getMaxSpeed(), getCurrentMileage(), getFuelLevel(), getCurrentCargo());
    }
}
