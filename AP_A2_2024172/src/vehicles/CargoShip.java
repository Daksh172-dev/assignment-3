package vehicles;

import exceptions.*;
import interfaces.*;


public class CargoShip extends WaterVehicle implements FuelConsumable, CargoCarrier, Maintainable {
    private double fuelLevel;
    private final double cargoCapacity = 50000.0;
    private double currentCargo;
    private boolean maintenanceNeeded;

    public CargoShip(String id, String model, double maxSpeed, boolean hasSail) throws InvalidOperationException {
        super(id, model, maxSpeed, hasSail);
        this.fuelLevel = 0.0;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    public CargoShip(String id, String model, double maxSpeed, boolean hasSail, double initialMileage) throws InvalidOperationException {
        this(id, model, maxSpeed, hasSail);
        if (initialMileage < 0) {
            throw new InvalidOperationException("Initial mileage cannot be negative.");
        }
        updateMileage(initialMileage);
        if (needsMaintenance()) {
            scheduleMaintenance();
        }
    }

    public CargoShip(String id, String model, double maxSpeed, boolean hasSail, double mileage, double fuel, double cargo) throws InvalidOperationException {
        this(id, model, maxSpeed, hasSail);
        updateMileage(mileage);
        this.fuelLevel = fuel;
        this.currentCargo = cargo;
        if (mileage > 10000) scheduleMaintenance();
    }
    public CargoShip(String id, String model, double maxSpeed, boolean hasSail, double initialMileage, double initialCargo) throws InvalidOperationException, OverloadException {
        this(id, model, maxSpeed, hasSail, initialMileage); // Calls constructor above

        if (initialCargo < 0) {
            throw new InvalidOperationException("Initial cargo cannot be negative.");
        }
        if (initialCargo > 0) {
            loadCargo(initialCargo);
        }
    }

    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        if (!hasSail()) {
            consumeFuel(distance);
        }
        updateMileage(distance);
        System.out.printf("Cargo Ship %s (%s) is sailing with cargo for %.1f km.%n", getId(), getModel(), distance);
        if (needsMaintenance()) System.out.printf("Cargo Ship %s needs maintenance!%n", getId());
    }

    @Override
    public double calculateFuelEfficiency() {
        return hasSail() ? 0 : 4.0;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (hasSail()) {
            throw new InvalidOperationException("Cannot refuel a sailboat.");
        }
        if (amount <= 0) {
            throw new InvalidOperationException("Refuel amount must be positive.");
        }
        this.fuelLevel += amount;
        System.out.printf("Cargo Ship %s refueled. Current fuel: %.1f L.%n", getId(), fuelLevel);
    }

    @Override
    public double getFuelLevel() {
        return hasSail() ? 0 : this.fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (hasSail()) {
            return 0;
        }
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientFuelException("Not enough fuel for the journey.");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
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
        System.out.printf("Maintenance performed on Cargo Ship %s.%n", getId());
    }

    @Override
    public String toCsvString() {
        return String.format("CargoShip,%s,%s,%.1f,%b,%.1f,%.1f,%.1f",
                getId(), getModel(), getMaxSpeed(), hasSail(), getCurrentMileage(), getFuelLevel(), getCurrentCargo());
    }
}
