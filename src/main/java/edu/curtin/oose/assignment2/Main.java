package edu.curtin.oose.assignment2;

import edu.curtin.oose.assignment2.observer_pattern.Drone;
import edu.curtin.oose.assignment2.observer_pattern.MarsSciSatSatellite;
import edu.curtin.oose.assignment2.observer_pattern.ProbeObserver;
import edu.curtin.oose.assignment2.observer_pattern.Rover;
import edu.curtin.oose.assignment2.state_pattern.StateFactory;

import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final StateFactory STATE_FACTORY = new StateFactory();

    public static void main(String[] args) {
        Map<String, Probe> probeList = new HashMap<>();
        MarsSciSatSatellite satellite = new MarsSciSatSatellite();
        CommsGenerator inp = new CommsGenerator();
        DiagnosticFileWriter diagnosticWriter;
        try {
            diagnosticWriter = new DiagnosticFileWriter();  // first opens the file in write mode, then append mode
        } catch (ProbeHandlingException e) {
            LOGGER.severe(() -> "Failed to initialize diagnostic file: " + e.getMessage());
            System.out.println("TO EARTH: ERROR Failed to start program: " + e.getMessage());
            return;
        }
        int sol = 1;

        try {
            while(System.in.available() == 0) {
                System.out.println("-- SOL " + sol);
                int curSol = sol;

                try {
                    diagnosticWriter.writeSolStart(curSol); // opening file in write mode
                } catch (ProbeHandlingException e) {
                    LOGGER.warning(() -> "Failed to write sol header: " + e.getMessage());
                }

                sol++; // first sol is initialising the probes
                String msg = inp.nextMessage();

                while(msg != null) {
                    System.out.println("\033[34;1m" + msg + "\033[m");

                    // Exception handling for msgs with an incorrect no of parameters, and not starting with a probeName
                    try {
                        String[] checkMsg = msg.split(" ");
                        if (!(checkMsg.length == 2 || checkMsg.length == 4)) {
                            throw new ProbeHandlingException("Parameters do not match the structure given");
                        }
                        if (!(checkMsg[0].startsWith("rover") || checkMsg[0].startsWith("drone")))
                        {
                            throw new ProbeHandlingException("ProbeName given does not match drone or rover");
                        }
                    }
                    catch (InputMismatchException | ProbeHandlingException e) {
                        System.out.println("TO EARTH: MESSAGE ERROR " + e.getMessage());
                        LOGGER.warning(() -> "Parameters are wrong: " + e);
                        msg = inp.nextMessage();
                        continue;
                    }

                    String[] parts = msg.split(" ", 4);
                    boolean found = probeList.containsKey(parts[0]);

                    if (!found) {
                        addNewProbes(probeList, satellite, parts);
                        msg = inp.nextMessage();
                        continue;
                    }

                        // Update current sol for all probes
                    for(Probe probe: probeList.values()) {
                        probe.setCurSol(curSol);
                    }
                    runCommand(probeList, satellite, parts);

                    msg = inp.nextMessage();
                }

                // Process this sol's movement or measurement for each probe exactly once
                for (Probe probe: probeList.values()) {
                    probe.getProbeMode().trigger();
                }


                 // Reset states if needed
                 for (Probe probe: probeList.values()) {
                     if (probe.getRemainingSolsMeasurement() <= 0) {
                         probe.getProbeMode().setState(STATE_FACTORY.getState("LOW_POWER"));
                     }
                 }

                // Write probe statuses to diagnostic file
                try {
                    List<ProbeObserver> observers = new ArrayList<>(satellite.getObservers());
                    diagnosticWriter.writeProbeStatuses(observers);
                } catch (ProbeHandlingException e) {
                    LOGGER.warning(() -> "Failed to write probe statuses: " + e.getMessage());
                }


                try {
                    System.out.println();
                    Thread.sleep(1000);
                } catch(InterruptedException e) {
                    throw new ProbeHandlingException("Interrupted during simulation", e);
                }
            }
        } catch(IOException e) {
            LOGGER.severe(() -> "Error: " + e.getMessage());
            System.out.println("Error reading user input: " + e.getMessage());
        } catch(ProbeHandlingException error) {
            LOGGER.severe(() -> "Error: " + error.getMessage());
            System.out.println("TO EARTH: MESSAGE ERROR " + error.getMessage());
        }
    }

    private static void addNewProbes(Map<String, Probe> probeList, MarsSciSatSatellite satellite, String[] parts) {
        String probeName = parts[0];  // when prob is initialized at first
        String probeType = probeName.substring(0, probeName.length() - 2);
        double latitude = Double.parseDouble(parts[2]);
        double longitude = Double.parseDouble(parts[3]);

        Probe newProbe = new Probe(probeName, probeType, latitude, longitude, STATE_FACTORY);
        probeList.put(probeName, newProbe);

        // Convert to rover or probe based on name
        ProbeObserver observer;
        if(probeType.equals("rover")) {
            observer = new Rover(newProbe);
        } else {
            observer = new Drone(newProbe);
        }
        satellite.addObserver(observer);
        LOGGER.info(() -> "Added probe " + newProbe.getProbeName() + " Type: " + newProbe.getProbeType() + " long: "+ newProbe.getLongitude());
    }


    private static void runCommand(Map<String, Probe> probeList, MarsSciSatSatellite satellite, String[] parts) throws ProbeHandlingException {
        String command = parts[1];

        switch (command) {  // state pattern is handled here
            case "history":
                satellite.requestHistory(parts[0]);
                break;
            case "status":
                satellite.requestStatus(parts[0]);
                break;
            case "move":
                moveProbe(probeList, satellite, parts);
                break;
            case "measure":
                measureProbe(probeList, satellite, parts);
                break;
            default:
                otherCommands();
                break;
        }
    }

    private static void moveProbe(Map<String, Probe> probeList, MarsSciSatSatellite satellite, String[] parts) throws ProbeHandlingException {
        try { // moves the probe
            String probeName = parts[0];
            double targetLatitude = Double.parseDouble(parts[2]);
            double targetLongitude = Double.parseDouble(parts[3]);

            Probe moveProbe = probeList.get(probeName);
            if (moveProbe == null) {
                throw new ProbeHandlingException("Unknown probe: " + probeName);
            }

            moveProbe.setTargetCoordinates(targetLatitude, targetLongitude);
            moveProbe.getProbeMode().setState(STATE_FACTORY.getState("DRIVING"));
            satellite.handleMove(probeName, targetLatitude, targetLongitude);
        } catch (NumberFormatException e) {
            LOGGER.warning(() -> "Coordinates are not valid: " + e);
            throw new ProbeHandlingException("Coordinates are not valid", e);
        }
    }

    private static void measureProbe(Map<String, Probe> probeList, MarsSciSatSatellite satellite, String[] parts) throws ProbeHandlingException {
        try { // does any measurements given
            String probeName = parts[0];
            String measurement = parts[2];
            int noOfSols = Integer.parseInt(parts[3]);

            Probe measureProbe = probeList.get(probeName);
            if (measureProbe == null) {
                throw new ProbeHandlingException("Unknown probe: " + probeName);
            }

            measureProbe.setMeasurements(measurement, noOfSols);
            measureProbe.getProbeMode().setState(STATE_FACTORY.getState("MEASURING"));
            satellite.handleMeasure(probeName, measurement, noOfSols);
            System.out.printf("%s starting %d-sol measurement of %s%n", probeName, noOfSols, measurement);
        } catch (NumberFormatException e) {
            LOGGER.warning(() -> "Invalid sol count: " + e);
            throw new ProbeHandlingException("Invalid sol count", e);
        }
    }


    private static void otherCommands() { // does exception handling for the others
        try {
            throw new ProbeHandlingException("Does not have the drive, measure, status or history");
        } catch (ProbeHandlingException e) {
            System.out.println("TO EARTH: MESSAGE ERROR " + e.getMessage());
        }
    }
}