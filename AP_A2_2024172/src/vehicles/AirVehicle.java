package vehicles;

import exceptions.InvalidOperationException;

public abstract class AirVehicle extends Vehicle{
    private double maxAltitude;
    public AirVehicle(String id,String model,double maxSpeed,double maxAltitude) throws InvalidOperationException{
        super(id,model,maxSpeed);
        this.maxAltitude=maxAltitude;
    }
    @Override
    public double estimateJourneyTime(double distance){
        return super.estimateJourneyTime(distance)*0.95;
    }
    public double getMaxAltitude() {
        return maxAltitude;
    }
}
