
package simulation;

import core.OfficeMonitor;
import core.Student;
import core.TeachingAssistant;
import gui.MainFrame;
import utils.SimulationLogger;

import java.util.ArrayList;
import java.util.List;

public class SimulationController {

    private final MainFrame frame;

    private OfficeMonitor monitor;

    private final List<Student> students = new ArrayList<>();
    private final List<TeachingAssistant> teachingAssistants =
            new ArrayList<>();

    private volatile boolean running;
    private volatile boolean stopping;

    private static final long STUDENT_RETRY_DELAY = 1500;
    private static final long TA_HELP_DURATION = 1000;

    public SimulationController(MainFrame frame) {
        if (frame == null) {
            throw new IllegalArgumentException(
                    "MainFrame cannot be null."
            );
        }
        this.frame = frame;
    }

    public synchronized void startSimulation(
            int numberOfTAs,
            int numberOfChairs,
            int numberOfStudents
    ) {
        if (running) {
            throw new IllegalStateException(
                    "A simulation is already running."
            );
        }

        if (numberOfTAs <= 0
                || numberOfChairs < 0
                || numberOfStudents <= 0) {
            throw new IllegalArgumentException(
                    "Invalid simulation inputs."
            );
        }

        running = true;
        stopping = false;

        SimulationLogger.reset();

        students.clear();
        teachingAssistants.clear();

        try {
            monitor = new OfficeMonitor(
                    numberOfTAs,
                    numberOfChairs
            );

            monitor.setListener(frame);

            log("Simulation initialized.");
            log("Number of TAs: " + numberOfTAs);
            log("Number of chairs: " + numberOfChairs);
            log("Number of students: " + numberOfStudents);

            for (int i = 1; i <= numberOfTAs; i++) {
                teachingAssistants.add(
                        new TeachingAssistant(
                                i,
                                monitor,
                                TA_HELP_DURATION
                        )
                );
            }

            for (int i = 1; i <= numberOfStudents; i++) {
                students.add(
                        new Student(
                                i,
                                monitor,
                                STUDENT_RETRY_DELAY
                        )
                );
            }

            for (TeachingAssistant ta : teachingAssistants) {
                ta.start();
            }

            for (Student student : students) {
                student.start();
            }

            log("All student and TA threads started.");

            Thread coordinator = new Thread(
                    this::waitForCompletion,
                    "Simulation-Coordinator"
            );

            coordinator.setDaemon(true);
            coordinator.start();

        } catch (RuntimeException ex) {
            stopping = true;
            interruptAllThreads();
            running = false;

            if (monitor != null) {
                monitor.shutdown();
            }

            throw ex;
        }
    }

    private void waitForCompletion() {
        boolean interrupted = false;

        try {
            for (Student student : students) {
                student.join();
            }

        } catch (InterruptedException ex) {
            stopping = true;
            interrupted = true;
            interruptStudents();
        }

        if (interrupted) {
            for (Student student : students) {
                while (student.isAlive()) {
                    try {
                        student.join();
                    } catch (InterruptedException ex) {
                        interrupted = true;
                        interruptStudents();
                    }
                }
            }
        }

        stopTeachingAssistants();

        for (TeachingAssistant ta : teachingAssistants) {
            while (ta.isAlive()) {
                try {
                    ta.join();
                } catch (InterruptedException ex) {
                    interrupted = true;
                    stopTeachingAssistants();
                }
            }
        }

        SimulationStatistics statistics =
                new SimulationStatistics(
                        monitor,
                        students.size()
                );

        String results = statistics.getResults();

        if (monitor != null) {
            monitor.shutdown();
        }

        running = false;

        if (stopping) {
            log("Simulation stopped.");
        } else {
            log("Simulation completed successfully.");
        }

        frame.simulationFinished(results);

        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public void stopSimulation() {
        if (!running) {
            return;
        }

        stopping = true;
        log("Stopping simulation...");
        interruptStudents();
    }

    private void interruptStudents() {
        for (Student student : students) {
            if (student.isAlive()) {
                student.interrupt();
            }
        }
    }

    private void interruptAllThreads() {
        interruptStudents();
        stopTeachingAssistants();
    }

    private void stopTeachingAssistants() {
        for (TeachingAssistant ta : teachingAssistants) {
            if (ta.isAlive()) {
                ta.interrupt();
            }
        }
    }

    private void log(String message) {
        SimulationLogger.log(message);
        frame.appendLog(message);
    }

    public boolean isRunning() {
        return running;
    }

    public OfficeMonitor getMonitor() {
        return monitor;
    }
}
