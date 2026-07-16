package edu.curtin.oose.assignment2;

import edu.curtin.oose.assignment2.state_pattern.ProbeMode;
import edu.curtin.oose.assignment2.state_pattern.StateFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class Probe {
    private String probeName;
    private String probeType;
    private ProbeMode probeMode;
    private double latitude;
    private double longitude;
    private double targetLatitude;
    private double targetLongitude;
    private final List<String> measurements;
    private int remainingSolsMesurement;
    private final List<String> history;
    private int curSol;
    private final Map<String, Double> measurementValues;
    private final Map<Integer, Map<String, Double>> measurementsBySol; // tracks measurements by sol
    private StateFactory stateFactory; // Add this field

    public Probe(String probeName, String probeType, double latitude, double longitude, StateFactory stateFactory)
    {
        this.probeName = probeName;
        this.probeType = probeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.targetLatitude = latitude;
        this.targetLongitude = longitude;
        this.measurements = new ArrayList<>();
        this.history = new ArrayList<>();
        this.measurementValues = new HashMap<>();
        this.measurementsBySol = new HashMap<>();
        this.stateFactory = stateFactory; // Store stateFactory instead of creating ProbeMode
    }

    // Add a getter for probeMode that initializes it lazily
    public ProbeMode getProbeMode() {
        if (probeMode == null) {
            probeMode = new ProbeMode(this, stateFactory);
        }
        return probeMode;
    }

   // public abstract double getMaxMovementPerSol();

    public String getProbeName()
    {
        return this.probeName;
    }

    public String getProbeType()
    {
        return this.probeType;
    }


    public double getLatitude()
    {
        return this.latitude;
    }

    public double getLongitude()
    {
        return this.longitude;
    }



    public void setTargetCoordinates(double targetLatitude, double targetLongitude)
    {
        this.targetLatitude = targetLatitude;
        this.targetLongitude = targetLongitude;
        // movements should stop when measurement starts
        this.measurements.clear();
        this.remainingSolsMesurement = 0;
    }

    public double getTargetLatitude()
    {
        return this.targetLatitude;
    }

    public double getTargetLongitude()
    {
        return this.targetLongitude;
    }

    public void setLatitude(double latitude)
    {
        this.latitude = latitude;
    }

    public void setLongitude(double longitude)
    {
        this.longitude = longitude;
    }

    public List<String> getMeasurements()
    {
        return this.measurements;
    }

    public void clearMeasurements()
    {
        this.measurements.clear();
    }


    public List<String> getHistory()
    {
        return this.history;
    }

    public void addHistory(String entry)
    {
        this.history.add(entry);
    }

    public int getCurSol()
    {
        return this.curSol;
    }

    public void setCurSol(int sol)
    {
        this.curSol = sol;
    }


    public void addMeasurement(String measurement) {
        if (!this.measurements.contains(measurement)) {
            this.measurements.add(measurement);
        }
    }

    public void setRemainingSolsMeasurement(int sols) {
        this.remainingSolsMesurement = sols;
    }

    public int getRemainingSolsMeasurement() {
        return this.remainingSolsMesurement;
    }

    public void setMeasurements(String measurement, int noOfSols) {
        addMeasurement(measurement);
        setRemainingSolsMeasurement(noOfSols);
    }

    public void trackHistory(String entry) {
        String solPrefix = String.format("SOL %d:", getCurSol());
        if (!history.isEmpty()) {
            String last = history.get(history.size() - 1);
            if (last.startsWith(solPrefix)) {
                // merge into last entry (avoid duplicate SOL entries per spec)
                String merged = last + " " + entry;
                history.set(history.size() - 1, merged);
                return;
            }
        }
        addHistory(String.format("SOL %d: %s", getCurSol(), entry));
    }

    public void decreaseSol() {
        if (remainingSolsMesurement > 0) {
            remainingSolsMesurement--;
            if (remainingSolsMesurement == 0) {
                clearMeasurements();
                clearMeasurementValues();
            }
        }
    }

    public void setMeasurementValue(String measurement, double value) {
        // Get or create the measurements map for current sol
        Map<String, Double> solMeasurements = measurementsBySol.computeIfAbsent(curSol, k -> new HashMap<>());

        // Only record if we haven't already recorded this type this sol
        if (!solMeasurements.containsKey(measurement.toUpperCase())) {
            measurementValues.put(measurement.toUpperCase(), value);
            solMeasurements.put(measurement.toUpperCase(), value);
            trackHistory(String.format("%s=%.4f", measurement.toUpperCase(), value));
        }
    }

    public Map<String, Double> getMeasurementValues() {
        return measurementValues;
    }

    public void clearMeasurementValues() {
        measurementValues.clear();
        measurementsBySol.clear();
    }
}
