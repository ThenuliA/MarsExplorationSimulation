package edu.curtin.oose.assignment2.observer_pattern;

import edu.curtin.oose.assignment2.Probe;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Drone implements ProbeObserver {
    private static final double MAX_MOVEMENT_PER_SOL = 0.018;
    private static final Logger LOGGER = Logger.getLogger(Drone.class.getName());
    private final Probe probe;
    private final List<String> commandHistory;

    public Drone(Probe probe) {  // turns probe into a drone
        this.probe = probe;
        this.commandHistory = new ArrayList<>();
    }

    @Override
    public void onProbeEvent(String event, String probeName, String... params) {
        // Only handle events for this probe
        if (!probeName.equals(getProbeName())) {
            return;
        }

        switch (event) {  // handles moving and measuring in here
            case "MOVE":
                if (params.length >= 2) {
                    handleMove(params[0], params[1]);
                }
                break;
            case "MEASURE":
                if (params.length >= 2) {
                    handleMeasure(params[0], params[1]);
                }
                break;
            default:
                LOGGER.warning(() -> "Unknown event type: " + event);  // not move or measure
                break;
        }
    }

    private void handleMove(String latStr, String longStr) {
        try {
            double lat = Double.parseDouble(latStr);
            double lon = Double.parseDouble(longStr);
            String command = String.format("MOVE %+.6f %+.6f", lat, lon);
            commandHistory.add(command);
        } catch (NumberFormatException e) {
            LOGGER.warning(() -> "Invalid move coordinates: " + e.getMessage());
        }
    }

    private void handleMeasure(String measurement, String solsStr) {
        try {
            int sols = Integer.parseInt(solsStr);
            String command = String.format("MEASURE %s %d", measurement, sols);
            commandHistory.add(command);
        } catch (NumberFormatException e) { // cant be turned into an int
            LOGGER.warning(() -> "Invalid measurement sols: " + e.getMessage());
        }
    }

    @Override
    public String getProbeName() {
        return probe.getProbeName();
    }

    @Override
    public double getMaxMovementPerSol() { // Uses polymorphism
        return MAX_MOVEMENT_PER_SOL;
    }

    @Override
    public boolean executeMove(double targetLatitude, double targetLongitude) {
        double latChange = targetLatitude - probe.getLatitude();
        double longChange = targetLongitude - probe.getLongitude();
        double distance = Math.sqrt(latChange * latChange + longChange * longChange); // Pythagoras
        if (distance == 0) {  // already in destination
            return true;
        }

        if (distance <= MAX_MOVEMENT_PER_SOL) {  // can reach destination in one sol
            probe.setLatitude(targetLatitude);
            probe.setLongitude(targetLongitude);
        } else { // calculate the maximum distance it can move
            double ratio = MAX_MOVEMENT_PER_SOL / distance;
            probe.setLatitude(probe.getLatitude() + latChange * ratio);
            probe.setLongitude(probe.getLongitude() + longChange * ratio);
        }

        probe.getProbeMode().setState(probe.getProbeMode().getStateFactory().getState("DRIVING"));
        probe.setTargetCoordinates(targetLatitude, targetLongitude);
        return true;
    }

    @Override
    public String getStatus() {
        String state = probe.getProbeMode().getCurState().getStateName();
        if (state.equals("MEASURING")) {
            StringBuilder status = new StringBuilder();
            status.append(String.format("TO EARTH: %s at %+.6f %+.6f, ",
                probe.getProbeName().toUpperCase(),
                probe.getLatitude(),
                probe.getLongitude()));

            // Add current measurements if any
            probe.getMeasurementValues().forEach((measurement, value) ->
                status.append(String.format("%s=%.4f ", measurement, value)));

            status.append(state);
            return status.toString();
        } else {
            return String.format("TO EARTH: %s at %+.6f %+.6f, %s",
                probe.getProbeName().toUpperCase(),
                probe.getLatitude(),
                probe.getLongitude(),
                state);
        }
    }

    @Override
    public String getHistory() {
        StringBuilder history = new StringBuilder();
        history.append(String.format("TO EARTH: %s ACTIVITIES:%n", probe.getProbeName().toUpperCase()));

        List<String> activities = probe.getHistory();
        if (activities.isEmpty()) {
            history.append("Probe did not move or take any measurements.");
        } else {
            activities.forEach(activity -> history.append(" ").append(activity).append("\n"));
        }

        return history.toString().trim();
    }

    public Probe getProbe() {
        return probe;
    }

}