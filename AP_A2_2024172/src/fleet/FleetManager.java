package fleet;

import exceptions.InvalidOperationException;
import interfaces.*;
import vehicles.*;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;


public class FleetManager {
    // Justification: We use ArrayList as the primary collection because it is a dynamic,resizable list that is highly efficient for our main operations: iterating over the entire fleet (for reports, journeys, etc.) and allowing sorting.
    private final List<Vehicle> fleet = new ArrayList<>();
    // Justification: We use HashSet to store and track unique model names.A Set automatically handles duplicates and HashSet provides O(1) performance for adding models and getting the distinct count.
    private final Set<String> distinctmodel = new HashSet<>();

    public void refuelAll(double amount) throws InvalidOperationException {
        if (amount <= 0) {
            throw new InvalidOperationException("The Amount refueled must be positive");
        }
        System.out.printf("%n Refueling compatible vehicles with %.1f L %n", amount);
        int count = 0;
        // Using Iterator to iterate over fleet.
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (v instanceof FuelConsumable) {
                try {
                    ((FuelConsumable) v).refuel(amount);
                    count++;
                } catch (InvalidOperationException e) {
                    System.err.printf("Can not refuel %s: %s%n", v.getId(), e.getMessage());
                }
            }
        }
        System.out.printf("%d The vehicles are now refueled.%n", count);
    }

    public List<Vehicle> searchByType(Class<?> type) {
        List<Vehicle> Searchlist = new ArrayList<>();
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (type.isInstance(v)) {
                Searchlist.add(v);
            }
        }
        return Searchlist;
    }

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle vehicle = iterator.next();
            if (vehicle.getId().equalsIgnoreCase(v.getId())) {
                throw new InvalidOperationException("Vehicle with ID " + v.getId() + " already exists");
            }
        }

        fleet.add(v);
        distinctmodel.add(v.getModel());
        System.out.println("Vehicle " + v.getId() + " added to the fleet.");
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        boolean removed = false;
        Iterator<Vehicle> iterator = fleet.iterator();

        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (v.getId().equalsIgnoreCase(id)) {
                iterator.remove();
                removed = true;
                break;
            }
        }
        if (!removed) {
            throw new InvalidOperationException("Vehicle with ID " + id + " not found");
        }

        System.out.println("Vehicle " + id + " removed.");
        rebuilddistinctmodel();
    }

    // rebuilds hashset(used when adding and removing)
    private void rebuilddistinctmodel() {
        distinctmodel.clear();
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            distinctmodel.add(v.getModel());
        }
    }
    // sorting fleet by efficiency (already done in vehicle class)
    public void sortFleetByEfficiency() {
        Collections.sort(fleet);
    }
    // sorting fleet by max speed using comparator class
    public void sortFleetBySpeed() {
        fleet.sort(new VehicleSpeedComparator());
    }
    // sorting fleet by model name using comparator class
    public void sortFleetByModel() {
        fleet.sort(new VehicleModelComparator());
    }

    public void startAllJourneys(double distance) {
        System.out.printf("\nStarting all journeys of %.1f km :\n", distance);

        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            try {
                v.move(distance);
            } catch (Exception e) {
                System.err.printf("Could not start journey for %s: %s%n", v.getId(), e.getMessage());
            }
        }
    }

    public void maintainAll() {
        System.out.println("\nPerforming maintenance:");
        int count = 0;

        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();

            if (v instanceof Maintainable) {
                Maintainable m = (Maintainable) v;
                if (m.needsMaintenance()) {
                    m.performMaintenance();
                    count++;
                }
            }
        }

        if (count == 0) {
            System.out.println("No vehicles required maintenance.");
        }
    }

    public List<Vehicle> getVehiclesNeedingMaintenance() {
        List<Vehicle> needsMaintenanceList = new ArrayList<>();
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (v instanceof Maintainable && ((Maintainable) v).needsMaintenance()) {
                needsMaintenanceList.add(v);
            }
        }
        return needsMaintenanceList;
    }

    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("------------Fleet Report----------\n");

        if (fleet.isEmpty()) {
            report.append("The fleet is empty.\n");
            return report.toString();
        }
        int landVehicleCount = 0;
        int airVehicleCount = 0;
        int waterVehicleCount = 0;
        double totalMileage = 0.0;
        double totalEfficiency = 0.0;

        Vehicle fastestVehicle = Collections.min(fleet, new VehicleSpeedComparator());
        Vehicle slowestVehicle = Collections.max(fleet, new VehicleSpeedComparator());

        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (v instanceof LandVehicle) landVehicleCount++;
            else if (v instanceof AirVehicle) airVehicleCount++;
            else if (v instanceof WaterVehicle) waterVehicleCount++;
            totalMileage += v.getCurrentMileage();
            totalEfficiency += v.calculateFuelEfficiency();
        }

        double averageEfficiency = (fleet.isEmpty()) ? 0.0 : totalEfficiency / fleet.size();

        report.append("Fleet Summary:\n");
        report.append("Total Vehicles: ").append(fleet.size()).append("\n");
        report.append("Land Vehicles: ").append(landVehicleCount).append("\n");
        report.append("Air Vehicles: ").append(airVehicleCount).append("\n");
        report.append("Water Vehicles: ").append(waterVehicleCount).append("\n");
        report.append("\n");
        //distinst model by just taking out size of hash set
        report.append("Total Distinct Models: ").append(distinctmodel.size()).append("\n");
        // using collections.min/max to find out fastest/slowest vehicle in fleet
        report.append("Fastest Vehicle: ").append(fastestVehicle.getModel()).append(" (").append(fastestVehicle.getMaxSpeed()).append(" km/h)\n");
        report.append("Slowest Vehicle: ").append(slowestVehicle.getModel()).append(" (").append(slowestVehicle.getMaxSpeed()).append(" km/h)\n");
        report.append(String.format("Average Fleet Efficiency: %.2f km/L%n", averageEfficiency));
        report.append(String.format("Total Fleet Mileage: %.2f km%n", totalMileage));

        report.append("\nCurrent Fleet Details:\n");
        iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            report.append(String.format("ID: %s, Model: %s, Type: %s, Mileage: %.1f km, Efficiency: %.2f km/L%n",
                    v.getId(), v.getModel(), v.getClass().getSimpleName(), v.getCurrentMileage(), v.calculateFuelEfficiency()));
        }
        return report.toString();
    }

    public void saveToFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            Iterator<Vehicle> iterator = fleet.iterator();
            while (iterator.hasNext()) {
                Vehicle v = iterator.next();
                //saving data vehicle by vehicle to csv
                writer.println(v.toCsvString());
            }
        }
        System.out.println("Fleet data saved to " + filename);
    }

    public void loadFromFile(String filename) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String i;
            fleet.clear();
            distinctmodel.clear();
            while ((i = reader.readLine()) != null) {
                try {
                    // creating vehicle
                    String[] data = i.split(",");
                    Vehicle v = createVehicle(data);
                    fleet.add(v);
                    distinctmodel.add(v.getModel());
                } catch (InvalidOperationException e) {
                    System.err.println("Error loading vehicle: " + e.getMessage());
                }
            }
        }
        System.out.println("Fleet loaded");
    }

    private Vehicle createVehicle(String[] data) throws InvalidOperationException {
        String type = data[0];
        try {
            String id = data[1];
            String model = data[2];
            double maxSpeed = Double.parseDouble(data[3]);
            switch (type) {
                case "Car":
                    double carMileage = Double.parseDouble(data[4]);
                    double carFuel = Double.parseDouble(data[5]);
                    int carPassengers = Integer.parseInt(data[6]);
                    return new Car(id, model, maxSpeed, carMileage, carFuel, carPassengers);
                case "Truck":
                    double truckMileage = Double.parseDouble(data[4]);
                    double truckFuel = Double.parseDouble(data[5]);
                    double truckCargo = Double.parseDouble(data[6]);
                    return new Truck(id, model, maxSpeed, truckMileage, truckFuel, truckCargo);
                case "Bus":
                    double busMileage = Double.parseDouble(data[4]);
                    double busFuel = Double.parseDouble(data[5]);
                    int busPassengers = Integer.parseInt(data[6]);
                    double busCargo = Double.parseDouble(data[7]);
                    return new Bus(id, model, maxSpeed, busMileage, busFuel, busPassengers, busCargo);
                case "Airplane":
                    double maxAltitude = Double.parseDouble(data[4]);
                    double planeMileage = Double.parseDouble(data[5]);
                    double planeFuel = Double.parseDouble(data[6]);
                    int planePassengers = Integer.parseInt(data[7]);
                    double planeCargo = Double.parseDouble(data[8]);
                    return new Airplane(id, model, maxSpeed, maxAltitude, planeMileage, planeFuel, planePassengers, planeCargo);
                case "CargoShip":
                    boolean hasSail = Boolean.parseBoolean(data[4]);
                    double shipMileage = Double.parseDouble(data[5]);
                    double shipFuel = Double.parseDouble(data[6]);
                    double shipCargo = Double.parseDouble(data[7]);
                    return new CargoShip(id, model, maxSpeed, hasSail, shipMileage, shipFuel, shipCargo);
                default:
                    throw new InvalidOperationException("Unknown vehicle type in file: " + type);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new InvalidOperationException("Malformed data in CSV for type " + type + ": " + e.getMessage());
        }
    }
}


