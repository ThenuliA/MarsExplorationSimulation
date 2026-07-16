package edu.curtin.oose.assignment2;

import edu.curtin.oose.assignment2.observer_pattern.ProbeObserver;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class DiagnosticFileWriter {
    private static final Logger LOGGER = Logger.getLogger(DiagnosticFileWriter.class.getName());
    private final String fileName;

    public DiagnosticFileWriter() throws ProbeHandlingException {
        this("diagnostic.txt");
    }

    public DiagnosticFileWriter(String fileName) throws ProbeHandlingException {
        this.fileName = fileName;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(this.fileName))) {
            writer.write("Writing Status information for all probes on MarsSciSat\n");
            writer.flush();
        } catch (IOException e) {
            LOGGER.severe(() -> "Error initializing diagnostic file: " + e.getMessage());
            throw new ProbeHandlingException("Could not initialize diagnostic file", e);
        }
    }

    public void writeSolStart(int solNumber) throws ProbeHandlingException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(String.format("\n-- SOL %d --\n", solNumber));
            writer.flush();
        } catch (IOException e) {
            LOGGER.severe(() -> "Error writing sol header: " + e.getMessage());
            throw new ProbeHandlingException("Could not write sol header", e);
        }
    }

    public void writeProbeStatuses(List<ProbeObserver> probes) throws ProbeHandlingException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            for (ProbeObserver probe : probes) {
                String status = probe.getStatus().replace("TO EARTH: ", "");
                writer.write(status + "\n");
            }
            writer.flush();
        } catch (IOException e) {
            LOGGER.severe(() -> "Error writing probe statuses: " + e.getMessage());
            throw new ProbeHandlingException("Could not write probe statuses", e);
        }
    }

}
