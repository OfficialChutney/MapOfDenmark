package com.mapofdenmark.Model.Graph.GraphADT;

import java.io.Serial;
import java.io.Serializable;

public class RoadTagInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = -3208082617017808789L;

    private boolean car, bike, walk, forward, backward;
    private int maxSpeed;

    public RoadTagInfo(boolean car, boolean bike, boolean walk, boolean forward, boolean backward, int maxSpeed) {
        this.car = car;
        this.bike = bike;
        this.walk = walk;
        this.forward = forward;
        this.backward = backward;
        this.maxSpeed = maxSpeed;
    }

    public RoadTagInfo(RoadTagInfo roadTagInfo, double length) {
        this.car = roadTagInfo.isCar();
        this.bike = roadTagInfo.isBike();
        this.walk = roadTagInfo.isWalk();
        this.forward = roadTagInfo.isForward();
        this.backward = roadTagInfo.isBackward();
        this.maxSpeed = roadTagInfo.getMaxSpeed();
    }

    public boolean isCar() {
        return car;
    }

    public boolean isBike() {
        return bike;
    }

    public boolean isWalk() {
        return walk;
    }

    public boolean isForward() {
        return forward;
    }

    public boolean isBackward() {
        return backward;
    }

    public int getMaxSpeed() {
        return maxSpeed;
    }
}
