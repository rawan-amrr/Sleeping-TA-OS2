
package simulation;

import core.OfficeMonitor;

public class SimulationStatistics {

    private final OfficeMonitor monitor;
    private final int totalStudents;

    public SimulationStatistics(
            OfficeMonitor monitor,
            int totalStudents
    ) {
        if (monitor == null) {
            throw new IllegalArgumentException(
                    "Monitor cannot be null."
            );
        }

        if (totalStudents < 0) {
            throw new IllegalArgumentException(
                    "Total students cannot be negative."
            );
        }

        this.monitor = monitor;
        this.totalStudents = totalStudents;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public int getTotalHelped() {
        return monitor.getTotalHelped();
    }

    public int getTotalTurnedAwayAttempts() {
        return monitor.getTotalTurnedAway();
    }

        public long getTotalWaitingTimeMillis() {
        return monitor.getTotalWaitingTimeMillis();
    }

    public double getAverageWaitingTimeMillis() {
        int helped = getTotalHelped();

        if (helped == 0) {
            return 0.0;
        }

        return getTotalWaitingTimeMillis() / (double) helped;
    }

    
    public double getSuccessRate() {
        if (totalStudents == 0) {
            return 0.0;
        }

        return getTotalHelped() * 100.0 / totalStudents;
    }

    public String getResults() {
        return "Total Students: " + getTotalStudents()
                + "\nStudents Helped: " + getTotalHelped()
                + "\nTurned-Away Attempts: "
                + getTotalTurnedAwayAttempts()
                + "\nSuccess Rate: "
                 + String.format("%.2f%%", getSuccessRate())
                + "\nAverage Waiting Time: "
                + String.format("%.0f ms", getAverageWaitingTimeMillis());
    }

    public void displayResults() {
        System.out.println("===== Simulation Results =====");
        System.out.println(getResults());
        System.out.println("==============================");
    }
}
