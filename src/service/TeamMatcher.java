package service;

import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;

/**
 * Finds the rescue teams that are suitable for an incident.
 */
public class TeamMatcher {

    /** Returns the suitable teams, with the team that has the lowest workload first. */
    public ArrayList<RescueTeam> findSuitableTeams(RescueIncident incident, ArrayList<RescueTeam> teams) {
        ArrayList<RescueTeam> suitable = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isSuitable(team, incident)) {
                suitable.add(team);
            }
        }
        // lowest current workload first
        suitable.sort((a, b) -> a.getCurrentWorkload() - b.getCurrentWorkload());
        return suitable;
    }

    /** Checks animal type, rescue skill, equipment, availability and workload. */
    public boolean isSuitable(RescueTeam team, RescueIncident incident) {
        return team.canHandle(incident.getAnimal().getCategory())
                && team.hasSkill(incident.getRequiredSkill())
                && team.hasEquipment(incident.getRequiredEquipment())
                && team.hasCapacity();
    }
}