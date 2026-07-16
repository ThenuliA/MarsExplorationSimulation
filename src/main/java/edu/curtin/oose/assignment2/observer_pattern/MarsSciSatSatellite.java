package edu.curtin.oose.assignment2.observer_pattern;

import edu.curtin.oose.assignment2.ProbeHandlingException;
import java.util.ArrayList;
import java.util.List;


public class MarsSciSatSatellite {
    private final List<ProbeObserver> probeObservers = new ArrayList<>();

    public void addObserver(ProbeObserver observer)
    {
        probeObservers.add(observer);
    }

    public void removeObserver(ProbeObserver observer)
    {
        probeObservers.remove(observer);
    }

    public List<ProbeObserver> getObservers()
    {
        return new ArrayList<>(probeObservers);
    }

    protected void notifyObservers(String event, String probeName, String... params)
    {
        for (ProbeObserver observer : probeObservers) {
            observer.onProbeEvent(event, probeName, params);
        }
    }

    public void requestStatus(String probeName) throws ProbeHandlingException
    {
        notifyObservers("STATUS", probeName);  // notifies all observers
        ProbeObserver targetProbe = findObserverByName(probeName);
        if (targetProbe == null) {
            throw new ProbeHandlingException("Unknown probe: " + probeName);
        }
        System.out.println("TO EARTH: " + targetProbe.getStatus());
    }

    public void requestHistory(String probeName) throws ProbeHandlingException
    {
        notifyObservers("HISTORY", probeName);
        ProbeObserver targetProbe = findObserverByName(probeName);
        if (targetProbe == null) { // Exception handling using custom exceptions
            throw new ProbeHandlingException("Unknown probe: " + probeName);
        }
        System.out.println("TO EARTH: " + targetProbe.getHistory());
    }

    public void handleMove(String probeName, double targetLatitude, double targetLongitude)
            throws ProbeHandlingException
    {
        ProbeObserver targetProbe = findObserverByName(probeName);
        if (targetProbe == null) {
            throw new ProbeHandlingException("Unknown probe: " + probeName);
        }

        try {
            // Notify all observers about the move command
            notifyObservers("MOVE", probeName,
                String.format("%+.6f", targetLatitude),
                String.format("%+.6f", targetLongitude));

            // Check if the specific probe can execute the move
            if (!targetProbe.executeMove(targetLatitude, targetLongitude)) {
                throw new ProbeHandlingException("Movement failed for " + probeName);
            }

            System.out.printf("TO EARTH: %s moved to %+.6f %+.6f%n",
                probeName, targetLatitude, targetLongitude);
        } catch (NumberFormatException e) {
            throw new ProbeHandlingException("Invalid coordinate format", e);
        }
    }

    public void handleMeasure(String probeName, String measurement, int noOfSols)
            throws ProbeHandlingException {
        if (!probeExists(probeName)) {
            throw new ProbeHandlingException("Unknown probe: " + probeName);
        }

        notifyObservers("MEASURE", probeName, measurement, String.valueOf(noOfSols));
    }

    private ProbeObserver findObserverByName(String probeName)
    {
        return probeObservers.stream()
            .filter(observer -> observer.getProbeName().equals(probeName))
            .findFirst()
            .orElse(null);
    }

    private boolean probeExists(String probeName)
    {
        return probeObservers.stream()
            .anyMatch(observer -> observer.getProbeName().equals(probeName));
    }
}
