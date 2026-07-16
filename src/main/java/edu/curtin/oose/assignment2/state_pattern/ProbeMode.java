package edu.curtin.oose.assignment2.state_pattern;

import edu.curtin.oose.assignment2.Probe;

public class ProbeMode {
    private final StateFactory stateFactory;
    private ProbeState curState;
    private final Probe owner;

    public ProbeMode(Probe owner, StateFactory stateFactory)
    { // also uses dependency injection
        this.owner = owner;
        this.stateFactory = stateFactory;
        this.curState = stateFactory.getState("LOW_POWER");  // Initially in LOW_POWER_MODE
        // System.out.println("Probe is in " + curState.getStateName());
    }


    public void trigger()
    {
        this.curState.handleState(this);
    }

    public void setState(ProbeState state) {
        this.curState = state;
    }

    public Probe getOwner()
    {
        return this.owner;
    }

    public ProbeState getCurState()
    {
        return this.curState;
    }

    public StateFactory getStateFactory()
    {
        return this.stateFactory;
    }


}
