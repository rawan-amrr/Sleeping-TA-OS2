
package testing;

import core.OfficeMonitor;
import core.Student;
import core.TeachingAssistant;

import java.util.ArrayList;
import java.util.List;

public class SimulationTest {

    public static void main(String[] args) {
        testWithNoWaitingChairs();
        testWithWaitingChairs();

        System.out.println("All simulation tests passed.");
    }

    private static void testWithNoWaitingChairs() {
        runScenario(1, 0, 8);
        System.out.println(
                "Test 1 passed: one TA, no chairs, eight students."
        );
    }

    private static void testWithWaitingChairs() {
        runScenario(2, 3, 20);
        System.out.println(
                "Test 2 passed: two TAs, three chairs, twenty students."
        );
    }

    private static void runScenario(
            int numberOfTAs,
            int numberOfChairs,
            int numberOfStudents
    ) {
        OfficeMonitor monitor =
                new OfficeMonitor(numberOfTAs, numberOfChairs);

        List<TeachingAssistant> tas = new ArrayList<>();
        List<Student> students = new ArrayList<>();

        try {
            for (int i = 1; i <= numberOfTAs; i++) {
                tas.add(
                        new TeachingAssistant(i, monitor, 2)
                );
            }

            for (int i = 1; i <= numberOfStudents; i++) {
                students.add(
                        new Student(i, monitor, 2)
                );
            }

            for (TeachingAssistant ta : tas) {
                ta.start();
            }

            for (Student student : students) {
                student.start();
            }

            for (Student student : students) {
                student.join(15000);

                if (student.isAlive()) {
                    throw new AssertionError(
                            "Student thread did not finish: "
                                    + student.getName()
                    );
                }
            }

            if (monitor.getTotalHelped() != numberOfStudents) {
                throw new AssertionError(
                        "Expected " + numberOfStudents
                                + " helped students, but got "
                                + monitor.getTotalHelped()
                );
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(
                    "Test was interrupted.",
                    e
            );

        } finally {
            for (Student student : students) {
                student.interrupt();
            }

            for (TeachingAssistant ta : tas) {
                ta.interrupt();
            }

            for (TeachingAssistant ta : tas) {
                try {
                    ta.join(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            monitor.shutdown();
        }
    }
}
