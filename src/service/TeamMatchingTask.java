package service;

import model.RescueIncident;
import model.RescueTeam;

import java.util.ArrayList;

/**
 * Searches the suitable teams for one pending incident in its own thread.
 * After the thread has finished, the result can be read with getSuitableTeams().
 */
public class TeamMatchingTask implements Runnable {

    private TeamMatcher matcher;
    private RescueIncident incident;
    private ArrayList<RescueTeam> teams;
    private ArrayList<RescueTeam> suitableTeams = new ArrayList<>();

    public TeamMatchingTask(TeamMatcher matcher, RescueIncident incident, ArrayList<RescueTeam> teams) {
        this.matcher = matcher;
        this.incident = incident;
        this.teams = teams;
    }

    @Override
    public void run() {
        suitableTeams = matcher.findSuitableTeams(incident, teams);
    }

    public RescueIncident getIncident() {
        return incident;
    }

    public ArrayList<RescueTeam> getSuitableTeams() {
        return suitableTeams;
    }
}