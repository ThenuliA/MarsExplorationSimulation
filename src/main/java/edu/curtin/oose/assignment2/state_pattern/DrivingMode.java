package edu.curtin.oose.assignment2.state_pattern;

import edu.curtin.oose.assignment2.Probe;

public class DrivingMode implements ProbeState {

    private static final double MAX_DIST_ROVER = 0.004;
    private static final double MAX_DIST_DRONE = 0.018;

    @Override
    public void handleState(ProbeMode context)
    {
        Probe probe = context.getOwner(); // Used factory pattern here to get the probe
        // ProbeObserver observer = probe.getObserver();

        double curLatitude = probe.getLatitude();
        double curLongitude = probe.getLongitude();

        double targetLatitude = probe.getTargetLatitude();
        double targetLongitude = probe.getTargetLongitude();


        double deltaX = targetLatitude - curLatitude;
        double deltaY = targetLongitude - curLongitude;

        double hypotenuse = Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));

        probe.clearMeasurements(); // A probe can't measure and drive at the same time


        // max movement - depending on whether its a rover or drone
        double maxMovePerSol;
        if (probe.getProbeType().equals("rover"))
        {
            maxMovePerSol = MAX_DIST_ROVER;
        }
        else
        {
            maxMovePerSol = MAX_DIST_DRONE;
        }


         // double maxMovePerSol = probe.getMaxMovementPerSol();

        // get the max
        if (hypotenuse < 0.000001)
        {
            // probe.setTargetCoordinates(targetLatitude, targetLongitude);
            probe.setLatitude(targetLatitude);
            probe.setLongitude(targetLongitude);
            context.setState(context.getStateFactory().getState("LOW_POWER"));
            System.out.printf("%s arrived at target %+.6f %+.6f%n", probe.getProbeName().toUpperCase(), probe.getTargetLatitude(), probe.getTargetLongitude());
            probe.trackHistory(String.format("Arrived at target %+.6f %+.6f%n", probe.getLatitude(), probe.getLongitude()));
            return;

        }


        double moveDistance = Math.min(hypotenuse, maxMovePerSol); // moves the max distance allowed to or the remaining distance
        double ratio = moveDistance / hypotenuse;
        double curLatitudeMove = deltaX * ratio;
        double curLongitudeMove = deltaY * ratio;
        probe.setLatitude((curLatitude + curLatitudeMove));
        probe.setLongitude(curLongitude + curLongitudeMove);

        System.out.printf("TO %s: MOVE BY %+.6f %+.6f%n", probe.getProbeName().toUpperCase() , curLatitudeMove , curLongitudeMove);
        probe.trackHistory(String.format("%+.6f %+.6f",curLatitudeMove , curLongitudeMove));


    }

    @Override
    public String getStateName()
    {
        return "DRIVING";
    }
}
