package fleet;

import vehicles.Vehicle;
import java.util.Comparator;

public class VehicleModelComparator implements Comparator<Vehicle> {
    @Override
    public int compare(Vehicle vehicle1, Vehicle vehicle2) {
        return vehicle1.getModel().compareToIgnoreCase(vehicle2.getModel());
    }
}
