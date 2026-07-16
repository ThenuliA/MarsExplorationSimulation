package edu.curtin.oose.assignment2.observer_pattern;


public interface ProbeObserver {

    void onProbeEvent(String event, String probeName, String... params);

    String getProbeName();
    String getStatus();
    String getHistory();
    double getMaxMovementPerSol();
    boolean executeMove(double targetLatitude, double targetLongitude);
}
