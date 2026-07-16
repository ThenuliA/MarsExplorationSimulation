package edu.curtin.oose.assignment2.state_pattern;

public class LowPowerMode implements ProbeState{
    @Override
    public void handleState(ProbeMode context)
    {
        // context.setState(ProbeMode.DRIVING_MODE);
    }

    @Override
    public String getStateName()
    {
        return "LOW_POWER_MODE";
    }
}
