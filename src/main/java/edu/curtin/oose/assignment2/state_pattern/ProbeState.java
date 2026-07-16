package edu.curtin.oose.assignment2.state_pattern;

public interface ProbeState {
    void handleState(ProbeMode context);
    String getStateName();
}
