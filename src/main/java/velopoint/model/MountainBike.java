package velopoint.model;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

public class MountainBike extends Bicycle {
    private int gearCount;

    public MountainBike(int id, String name, int pricePerHour, boolean available, int gearCount) {
        super(id, name, pricePerHour, available);
        this.gearCount = gearCount;
    }

    public int getGearCount() {
        return gearCount;
    }

    public void setGearCount(int gearCount) {
        this.gearCount = gearCount;
    }

    @Override
    public String getType() {
        return "Горный велосипед";
    }
}
