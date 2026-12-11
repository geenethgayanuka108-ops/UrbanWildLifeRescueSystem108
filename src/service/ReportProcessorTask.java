package service;

import exception.RescueSystemException;
import model.RescueIncident;

/**
 * Processes one incoming rescue report in its own thread.
 * The priority is calculated and the incident is stored and saved by IncidentManager.
 */
public class ReportProcessorTask implements Runnable {

    private IncidentManager manager;
    private RescueIncident incident;
    private String errorMessage;      // stays null if everything worked

    public ReportProcessorTask(IncidentManager manager, RescueIncident incident) {
        this.manager = manager;
        this.incident = incident;
    }

    @Override
    public void run() {
        try {
            manager.addIncident(incident);
            System.out.println("  [" + Thread.currentThread().getName() + "] processed "
                    + incident.getIncidentId() + " -> " + incident.getPriorityLevel());
        } catch (RescueSystemException e) {
            errorMessage = incident.getIncidentId() + ": " + e.getMessage();
        }
    }

    public RescueIncident getIncident() {
        return incident;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}