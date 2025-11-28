import exceptions.InvalidOperationException;
import fleet.FleetManager;
import interfaces.CargoCarrier;
import interfaces.FuelConsumable;
import interfaces.Maintainable;
import interfaces.PassengerCarrier;
import vehicles.*;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final FleetManager manager = new FleetManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("----------------------Welcome to Fleet Management System---------------------");
        runCLI();
        scanner.close();
        System.out.println("Exiting Fleet Management System");
    }


    private static void runCLI() {
        boolean Check = true;
        while (Check) {
            displayMenu();
            int option = readInt("Enter your choice: ");
            scanner.nextLine();

            switch (option) {
                case 1: {
                    System.out.print("Enter vehicle type (Car, Truck, Bus, Airplane, CargoShip): ");
                    String type = scanner.nextLine().trim();
                    try {
                        String id = readString("Enter ID: ");
                        String model = readString("Enter Model: ");
                        double maxSpeed = readDouble("Enter Max Speed (km/h): ");
                        double initialMileage = readDouble("Enter Initial Mileage (km): ");
                        Vehicle vehicle = null;
                        switch (type.toLowerCase()) {
                            case "car":
                                vehicle = new Car(id, model, maxSpeed, initialMileage);break;
                            case "truck":
                                double initialTruckCargo = readDouble("Enter Initial Cargo (kg): ");
                                vehicle = new Truck(id, model, maxSpeed, initialMileage, initialTruckCargo);
                                break;
                            case "bus":
                                double initialBusCargo = readDouble("Enter Initial Cargo (kg): ");
                                vehicle = new Bus(id, model, maxSpeed, initialMileage, initialBusCargo);
                                break;
                            case "airplane":
                                double maxAltitude = readDouble("Enter Max Altitude (m): ");
                                double initialPlaneCargo = readDouble("Enter Initial Cargo (kg): ");
                                vehicle = new Airplane(id, model, maxSpeed, maxAltitude, initialMileage, initialPlaneCargo);
                                break;
                            case "cargoship":
                                System.out.print("Does it have a sail? (true/false): ");
                                String hasSailInput = scanner.nextLine();
                                boolean hasSail = hasSailInput.equalsIgnoreCase("true") || hasSailInput.equalsIgnoreCase("y");
                                double initialShipCargo = readDouble("Enter Initial Cargo (kg): ");
                                vehicle = new CargoShip(id, model, maxSpeed, hasSail, initialMileage, initialShipCargo);
                                break;
                            default:
                                System.out.println("Invalid vehicle type.");
                                continue;
                        }
                        manager.addVehicle(vehicle);
                    } catch (Exception e) {
                        System.err.println("Error adding vehicle: " + e.getMessage());
                    }
                    break;
                }
                case 2: {
                    String id = readString("Enter ID of vehicle to remove: ");
                    try {
                        manager.removeVehicle(id);
                    } catch (InvalidOperationException e) {
                        System.err.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 3: {
                    double distance = readDouble("Enter journey distance (km): ");
                    if (distance > 0) {
                        manager.startAllJourneys(distance);
                    } else {
                        System.out.println("Distance must be positive.");
                    }
                    break;
                }
                case 4: {
                    double amount = readDouble("Enter amount to refuel (L): ");
                    try {
                        manager.refuelAll(amount);
                    } catch (InvalidOperationException e) {
                        System.err.println("Error: " + e.getMessage());
                    }
                    break;
                }
                case 5: {
                    manager.maintainAll();
                    System.out.println("Maintenance check complete.");
                    break;
                }
                case 6: {
                    System.out.println("\n" + manager.generateReport());
                    break;
                }
                case 7: {
                    String filename = readString("Enter filename to save : ");
                    try {
                        manager.saveToFile(filename);
                    } catch (IOException e) {
                        System.err.println("Could not save to file: " + e.getMessage());
                    }
                    break;
                }
                case 8: {
                    String filename = readString("Enter filename to load: ");
                    try {
                        manager.loadFromFile(filename);
                    } catch (IOException e) {
                        System.err.println("Could not load from file: " + e.getMessage());
                    }
                    break;
                }
                case 9: {
                    System.out.println("Search for concrete type or an interface:");
                    String typeStr = readString("Enter type to search for: ");
                    Class<?> type;
                    switch (typeStr.toLowerCase()) {
                        case "car": type = Car.class; break;
                        case "truck": type = Truck.class; break;
                        case "bus": type = Bus.class; break;
                        case "airplane": type = Airplane.class; break;
                        case "cargoship": type = CargoShip.class; break;
                        case "fuelconsumable": type = FuelConsumable.class; break;
                        case "cargocarrier": type = CargoCarrier.class; break;
                        case "passengercarrier": type = PassengerCarrier.class; break;
                        case "maintainable": type = Maintainable.class; break;
                        default: System.out.println("unsupported type"); continue;
                    }
                    List<Vehicle> results = manager.searchByType(type);
                    System.out.printf("Found %d vehicles of type '%s' ---%n", results.size(), type.getSimpleName());
                    if (results.isEmpty()) {
                        System.out.println("No vehicles found matching the typr");
                    } else {
                        results.forEach(Vehicle::displayInfo);
                    }
                    break;
                }
                case 10: {
                    System.out.println("\nVehicles Needing Maintenance:");
                    List<Vehicle> needsMaintenance = manager.getVehiclesNeedingMaintenance();
                    if (needsMaintenance.isEmpty()) {
                        System.out.println("No vehicles currently need maintenance");
                    } else {
                        for (Vehicle v : needsMaintenance) {
                            System.out.printf("ID: %s, Model: %s, Mileage: %.1f km%n", v.getId(), v.getModel(), v.getCurrentMileage());
                        }
                    }
                    break;
                }
                // Sorting option(by model name, by speed ,by effiency)
                case 11: {
                    System.out.println("Sort fleet by:");
                    System.out.println(" 1. Model Name (A-Z)");
                    System.out.println(" 2. Max Speed (Fastest first)");
                    System.out.println(" 3. Fuel Efficiency ");
                    int sortChoice = readInt("Sort choice: ");
                    scanner.nextLine();

                    switch (sortChoice){
                        case 1:
                            manager.sortFleetByModel();
                            System.out.println("Fleet sorted by Model Name");
                            break;
                        case 2:
                            manager.sortFleetBySpeed();
                            System.out.println("Fleet sorted by Max Speed");
                            break;
                        case 3:
                            manager.sortFleetByEfficiency();
                            System.out.println("Fleet sorted by Fuel Efficiency");
                            break;
                        default:
                            System.out.println("Invalid sorting choice");
                            break;
                    }
                    break;
                }
                case 12: {
                    Check = false;
                    break;
                }
                default: {
                    System.out.println("Invalid choice. Please try again.");
                    break;
                }
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\n-----------Fleet Management System Menu---------");
        System.out.println("1. Add Vehicle");
        System.out.println("2. Remove Vehicle");
        System.out.println("3. Start Journey for All Vehicles");
        System.out.println("4. Refuel All Vehicles");
        System.out.println("5. Perform Maintenance for All Vehicles");
        System.out.println("6. Generate Fleet Report");
        System.out.println("7. Save Fleet to File");
        System.out.println("8. Load Fleet from File");
        System.out.println("9. Search Vehicles by Type");
        System.out.println("10. List Vehicles Needing Maintenance");
        System.out.println("11. Sort Fleet");
        System.out.println("12. Exit");
        System.out.println("---------------------------------------------------");
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (true) {
            try {
                int value = scanner.nextInt();
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input. Please enter a whole number: ");
                scanner.nextLine();
            }
        }
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        while (true) {
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input. Please enter a number: ");
                scanner.nextLine();
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}