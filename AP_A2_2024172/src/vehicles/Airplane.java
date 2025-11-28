package vehicles;

import exceptions.*;
import interfaces.*;


public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {
    private double fuelLevel;
    private final int passengerCapacity = 200;
    private int currentPassengers;
    private final double cargoCapacity = 10000.0;
    private double currentCargo;
    private boolean maintenanceNeeded;

    public Airplane(String id,String model,double maxSpeed,double maxAltitude) throws InvalidOperationException{
        super(id,model,maxSpeed,maxAltitude);
        this.fuelLevel=0.0;
        this.currentPassengers=0;
        this.currentCargo=0.0;
        this.maintenanceNeeded = false;
    }

    public Airplane(String id,String model,double maxSpeed,double maxAltitude,double initialMileage) throws InvalidOperationException{
        this(id,model,maxSpeed,maxAltitude);
        if (initialMileage<0){
            throw new InvalidOperationException("initial mileage cannot be negative");
        }
        updateMileage(initialMileage);
        if (needsMaintenance()) {
            scheduleMaintenance();
        }
    }

    public Airplane(String id, String model, double maxSpeed, double maxAltitude, double mileage, double fuel, int passengers, double cargo) throws InvalidOperationException {
        this(id, model, maxSpeed, maxAltitude);
        updateMileage(mileage);
        this.fuelLevel = fuel;
        this.currentPassengers = passengers;
        this.currentCargo = cargo;
        if (mileage > 10000) scheduleMaintenance();
    }
    public Airplane(String id, String model, double maxSpeed, double maxAltitude, double initialMileage, double initialCargo) throws InvalidOperationException, OverloadException {
        this(id, model, maxSpeed, maxAltitude, initialMileage);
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
        System.out.printf("Airplane %s (%s) is flying at %.1fm for %.1f km.%n", getId(), getModel(), getMaxAltitude(), distance);
        if (needsMaintenance()) System.out.printf("Airplane %s needs maintenance!%n", getId());
    }

    @Override
    public double calculateFuelEfficiency() {
        return 5.0;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) {
            throw new InvalidOperationException("refuel amount must be positive.");
        }
        this.fuelLevel+=amount;
        System.out.printf("Airplane %s refueled. Current fuel: %.1f L.%n", getId(), fuelLevel);
    }

    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        double fuelNeeded=distance/calculateFuelEfficiency();
        if (fuelLevel<fuelNeeded) {
            throw new InsufficientFuelException("Not enough fuel for the journey.");
        }
        fuelLevel-=fuelNeeded;
        return fuelNeeded;
    }

    @Override
    public void boardPassengers(int count) throws OverloadException {
        if (currentPassengers+count>passengerCapacity){
            throw new OverloadException("Passenger capacity exceeded.");
        }
        currentPassengers+=count;
    }

    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count>currentPassengers){
            throw new InvalidOperationException("Cannot disembark more passengers than are on board.");
        }
        currentPassengers-=count;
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
        if (currentCargo+weight>cargoCapacity){
            throw new OverloadException("Cargo capacity exceeded.");
        }
        currentCargo+=weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException{
        if (weight>currentCargo){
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
        this.maintenanceNeeded=true;
    }

    @Override
    public boolean needsMaintenance() {
        return getCurrentMileage()>10000||maintenanceNeeded;
    }

    @Override
    public void performMaintenance()
    {
        this.maintenanceNeeded=false;
        System.out.printf("Maintenance performed on Airplane %s.%n",getId());
    }

    @Override
    public String toCsvString(){
        return String.format("Airplane,%s,%s,%.1f,%.1f,%.1f,%.1f,%d,%.1f", getId(), getModel(), getMaxSpeed(), getMaxAltitude(), getCurrentMileage(), getFuelLevel(), getCurrentPassengers(), getCurrentCargo());
    }
}

