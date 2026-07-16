package edu.curtin.oose.assignment2.state_pattern;

import edu.curtin.oose.assignment2.Probe;

import java.util.List;
import java.util.Random;

public class MeasurementMode implements ProbeState {
    private static final Random RANDOM = new Random();

    @Override
    public void handleState(ProbeMode context) {
        Probe probe = context.getOwner();
        if (probe.getRemainingSolsMeasurement() <= 0) {
            context.setState(context.getStateFactory().getState("LOW_POWER"));
            probe.clearMeasurementValues();
            return;
        }

        List<String> measurements = probe.getMeasurements();
        if (measurements.isEmpty()) {
            return;
        }

        // to show what measurements are being taken
        StringBuilder measureOutput = new StringBuilder();
        measureOutput.append(String.format("TO %s: MEASURE ", probe.getProbeName().toUpperCase()));


        boolean first = true;
        for (String measurement : measurements) {
            double value = RANDOM.nextDouble();
            if (!first) {
                measureOutput.append(" ");
            }
            String formattedMeasurement = String.format("%s=%.4f", measurement.toUpperCase(), value);
            measureOutput.append(formattedMeasurement);

            // setMeasurementValue will only record if we haven't measured this type this sol
            probe.setMeasurementValue(measurement, value);
            first = false;
        }

        // Print combined measurements to console
        System.out.println(measureOutput);
        probe.decreaseSol(); // Decrements count for sols remaining
    }

    @Override
    public String getStateName()
    {
        return "MEASURING";
    }

}
