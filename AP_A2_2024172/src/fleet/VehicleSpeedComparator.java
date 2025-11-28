package fleet;


import vehicles.Vehicle;
import java.util.Comparator;

public class VehicleSpeedComparator implements Comparator<Vehicle> {
    @Override
    public int compare(Vehicle vehicle1, Vehicle vehicle2) {
        return Double.compare(vehicle2.getMaxSpeed(),vehicle1.getMaxSpeed());
    }
}