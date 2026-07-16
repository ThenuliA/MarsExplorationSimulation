package edu.curtin.oose.assignment2.state_pattern;


public class StateFactory { // uses factory pattern
    private static final ProbeState DRIVING_MODE = new DrivingMode();
    private static final ProbeState MEASUREMENT_MODE = new MeasurementMode();
    private static final ProbeState LOW_POWER_MODE = new LowPowerMode();

    public ProbeState getState(String stateType) {
        return switch (stateType.toUpperCase()) {
            case "DRIVING" -> DRIVING_MODE;
            case "MEASURING" -> MEASUREMENT_MODE;
            case "LOW_POWER" -> LOW_POWER_MODE;
            default -> throw new IllegalArgumentException("Unknown state type: " + stateType);
        };
    }
}
