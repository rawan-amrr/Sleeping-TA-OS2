
package testing;

import core.OfficeMonitor;
import core.Student;
import core.TeachingAssistant;
import core.StateListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class SimulationTest {

    public static void main(String[] args) {
        testWithNoWaitingChairs();
        testWithWaitingChairs();
        testManyTAsFewChairs();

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

    private static void testManyTAsFewChairs() {
        runScenario(3, 1, 15);
        System.out.println(
                "Test 3 passed: three TAs, one chair, fifteen students."
        );
    }

    private static void runScenario(
            int numberOfTAs,
            int numberOfChairs,
            int numberOfStudents
    ) {
        OfficeMonitor monitor =
                new OfficeMonitor(numberOfTAs, numberOfChairs);

        AtomicReference<String> violation = new AtomicReference<>();
        AtomicInteger[] last = new AtomicInteger[4];

        for (int i = 0; i < last.length; i++) {
            last[i] = new AtomicInteger();
        }

        monitor.setListener(new StateListener() {
            @Override
            public void onUpdate(
                    int working,
                    int sleeping,
                    int waiting,
                    int comeLater
            ) {
                if (working + sleeping != numberOfTAs
                        || working < 0
                        || sleeping < 0
                        || waiting < 0
                        || waiting > numberOfChairs
                        || comeLater < 0) {
                    violation.compareAndSet(
                            null,
                            "working=" + working
                                    + ", sleeping=" + sleeping
                                    + ", waiting=" + waiting
                                    + ", comeLater=" + comeLater
                    );
                }

                last[0].set(working);
                last[1].set(sleeping);
                last[2].set(waiting);
                last[3].set(comeLater);
            }

            @Override
            public void onLog(String message) {
            }
        });

        List<TeachingAssistant> tas = new ArrayList<>();
        List<Student> students = new ArrayList<>();

        try {
            for (int i = 1; i <= numberOfTAs; i++) {
                tas.add(new TeachingAssistant(i, monitor, 2));
            }

            for (int i = 1; i <= numberOfStudents; i++) {
                students.add(new Student(i, monitor, 2));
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

            long deadline = System.nanoTime()
                    + 3_000_000_000L;

            while (System.nanoTime() < deadline) {
                if (last[0].get() == 0
                        && last[1].get() == numberOfTAs
                        && last[2].get() == 0
                        && last[3].get() == 0) {
                    break;
                }

                Thread.sleep(10);
            }

            if (violation.get() != null) {
                throw new AssertionError(
                        "Counter invariant violated: " + violation.get()
                );
            }

            if (last[0].get() != 0
                    || last[1].get() != numberOfTAs
                    || last[2].get() != 0
                    || last[3].get() != 0) {
                throw new AssertionError(
                        "Unexpected final state: working=" + last[0].get()
                                + ", sleeping=" + last[1].get()
                                + ", waiting=" + last[2].get()
                                + ", comeLater=" + last[3].get()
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

            for (Student student : students) {
                try {
                    student.join(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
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
