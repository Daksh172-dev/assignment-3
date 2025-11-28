1. HOW TO COMPILE AND RUN

You will need a Java Development Kit installed and configured on your system's PATH.

1.Open your terminal or command prompt.

2.Navigate to the project's `src` directory:
   cd path/A1_2024172/src

3.This command compiles `Main.java` and tells the compiler to find and compile all other necessary files through its imports:
   javac Main.java

4.Run the program by specifying the fully qualified name of the main class:
   java Main



2. Collections Use and Justification

This project uses two core Java Collections from the java.util package: ArrayList and HashSet.

2.1. ArrayList<Vehicle>

This is the primary collection that holds all the Vehicle objects in the fleet.

Justification:
We chose ArrayList because it is a dynamic, resizable list that is highly efficient for iteration. Our program's main functions (generating reports, starting journeys, maintaining all, etc.) all require looping through the entire fleet. `ArrayList` provides fast, efficient iteration. It also allows us to use `Collections.sort()` and `List.sort()` with our custom `Comparator` classes to meet the sorting requirements.

Functions Used:

add(Vehicle v)
    What it does:Appends a new Vehicle object to the end of the list.
    Where it's used:
        * addVehicle(): Adds a single user-created vehicle.
        * loadFromFile(): Adds each vehicle as it's created from the CSV file.

iterator()
    What it does: Returns an Iterator object. We use this for all* iteration to demonstrate a foundational understanding of the Collections Framework.
    Where it's used: This is called at the beginning of almost every method that processes the fleet, including `removeVehicle()`, `maintainAll()`, `generateReport()`, `refuelAll()`, `searchByType()`, `saveToFile()`, `rebuildDistinctModels()`, `startAllJourneys()`, and `addVehicle()`.

iterator.hasNext()
    What it does:The boolean condition for our while loops. It checks if the iterator has more elements to process.
    Where it's used: In all methods listed above that use an Iterator.

iterator.next()
    What it does: Retrieves the next Vehicle object from the list so we can work with it.
    Where it's used: Inside the while loop in all iterating methods.

iterator.remove()
    What it does: This is the only safe way to remove an element from a collection while iterating over it. Using `fleet.remove()` inside a loop would cause a `ConcurrentModificationException`.
    Where it's used: In `removeVehicle()`, this is the core logic used to find and delete a vehicle by its ID.

Collections.sort(fleet) and fleet.sort(...)
    What they do: These methods sort the ArrayList in place.
    Where it's used: In `sortFleetByEfficiency()`, `sortFleetBySpeed()`, and `sortFleetByModelName()`.

Collections.max(fleet, ...) and Collections.min(fleet, ...)
    What they do: These are static utility methods that find the greatest and "least" element in the list according to a specific Comparator.
    Where it's used: In `generateReport()` to find the fastest and slowest vehicles using the `VehicleSpeedComparator`.

2.2. HashSet<String>

This is a secondary collection used specifically for data analysis, as required by the assignment.

Justification:
The assignment requires us to report on "distinct vehicle models." A `Set` is the perfect collection for this because its contract guarantees that it **cannot contain duplicates**. We chose `HashSet` specifically because it is the fastest implementation (O(1) average time for adding and checking), and we do not care about the sort order of the model names.

Functions Used:

add(String modelName)
    What it does: Adds a String to the set. If the String is already present, this method does nothing, automatically enforcing uniqueness.
    Where it's used:
        * addVehicle(): Adds the new vehicle's model name.
        * loadFromFile(): Adds each loaded vehicle's model name.
        * rebuildistinctmodel(): Repopulates the set after a vehicle is removed.

clear()
    What it does:Empties the entire `HashSet` of all model names.
    Where it'E's used:
        *loadFromFile(): Clears the set before loading a new file.
        *rebuilddistinctmodel(): Clears the set so it can be accurately rebuilt from the current fleet.

size()`**
    What it does: Returns the count of unique model names currently in the set.
    Where it's used: In `generateReport()` to display Total Distinct Models: [size]


3. Description of File I/O Implementation

Fleet data is persisted to and from a standard CSV text file.

1.)Saving (`saveToFile`):This method iterates through the `ArrayList` of vehicles and calls the polymorphic `toCsvString()` method on each one. It writes each resulting string as a new line in the specified file. The entire operation uses a `PrintWriter` wrapped in a "try-with-resources" block to ensure the file is automatically closed, even if an error occurs.
2.)Loading (`loadFromFile`):This method uses a `BufferedReader` to read the CSV file line-by-line which then used to create fleet which is arraylist and distinct model are saved using hashset.
3.)Graceful Error Handling:** To meet the requirement for "handling malformed files," the file reading loop contains an internal `try-catch` block. If a single line in the CSV is corrupted or has incorrect data, the exception is caught, an error is printed to the console, and the program continues to load the rest of the file without crashing.
4.)Data Parsing:Each valid line is passed to a private `createVehicle()` helper method, which parses the string array and instantiates the correct `Vehicle` subclass.

4. CLI COMMANDS
CLI Menu Options:
  1. Add Vehicle: A wizard that guides you through creating a new vehicle. It asks for the vehicle type first, then prompts for common details (ID, Model, Speed, Mileage) and type-specific details (e.g., Max Altitude for an Airplane).
  2. Remove Vehicle: Prompts for a Vehicle ID and removes the matching vehicle from the fleet.
  3. Start Journey: Asks for a distance in km and simulates the journey for all vehicles, updating their mileage and consuming fuel where applicable.
  4. Refuel All: Asks for a fuel amount in liters and adds it to every vehicle that implements `FuelConsumable`.
  5. Perform Maintenance: Iterates through all vehicles and performs maintenance on any that are flagged as needing it (typically after 10,000 km).
  6. Generate Fleet Report: Displays a comprehensive, real-time summary of the fleet, including total vehicle counts, breakdowns by type (Land, Air, Water), total mileage, and a detailed list of every vehicle sorted by fuel efficiency.
  7. Save Fleet to File: saves the *current state* of the entire fleet to CSV file. This is useful for saving your progress after making changes.
  8. Load Fleet from File: loads data from file but this will completely replace the fleet currently in memory with the data from the specified file.
  9. Search Vehicles by Type: Allows you to find vehicles by either their concrete class or the interfaces they implement .
  10. List Vehicles Needing Maintenance: Provides a quick list of only those vehicles that currently require maintenance.
  11. Sorting the fleet by maxspeed,fuel effeiency,model name
  12. Exit: Shuts down the application.


5. Sample Run

Here is a sample walkthrough demonstrating the program's key features.


------------Welcome to the Fleet Management System -----------------
--------------Fleet Management System Menu ----------------
...
10. List Vehicles Needing Maintenance
11. Sort Fleet
12. Exit
------------------------------------
Enter your choice: 8
Enter filename to load: demo_fleet.csv
demo_fleet.csv successfully loaded.
...
10. List Vehicles Needing Maintenance
11. Sort Fleet
12. Exit
------------------------------------
Enter your choice: **11**

(Sort sub-menu appears)
Sort fleet by:
  1. Model Name (A-Z)
  2. Max Speed (Fastest first)
  3. Fuel Efficiency (Default)
Sort choice: 1
Fleet sorted by Model Name.


(Main menu appears)
Enter your choice: 6

--- Fleet Management Report ---
--- Fleet Summary --- 
Total Vehicles: 7
... (summary is the same) ...

--- Current Fleet Details ---
ID: A-404, Model: Airbus A380, Type: Airplane...
ID: B-303, Model: Mercedes Tourismo, Type: Bus...
ID: C-101, Model: Honda Civic, Type: Car...
ID: CS-505, Model: Maersk Triple E, Type: CargoShip...
ID: CS-606, Model: Sailboat, Type: CargoShip...
ID: C-102, Model: Tesla Model S, Type: Car...
ID: T-202, Model: Volvo VNL, Type: Truck...


(Main menu appears)
Enter your choice: 6
Exiting Fleet Management System


