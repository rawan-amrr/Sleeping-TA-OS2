
package core;

import java.util.concurrent.ThreadLocalRandom;

public class Student extends Thread {

    private final int studentId;
    private final OfficeMonitor monitor;
    private final long retryDelay;

    public Student(
            int studentId,
            OfficeMonitor monitor,
            long retryDelay
    ) {
        if (monitor == null) {
            throw new IllegalArgumentException(
                    "Monitor cannot be null."
            );
        }

        if (retryDelay < 0) {
            throw new IllegalArgumentException(
                    "Retry delay cannot be negative."
            );
        }

        this.studentId = studentId;
        this.monitor = monitor;
        this.retryDelay = retryDelay;

        setName("Student-" + studentId);
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            boolean away = false;
            OfficeMonitor.Ticket ticket = null;

            try {
                ticket = monitor.requestHelp(studentId);

                if (ticket.result == OfficeMonitor.Result.NO_CHAIR) {
                    away = true;

                    Thread.sleep(randomRetryDelay());

                    monitor.studentBackFromLeaving(studentId);
                    away = false;

                    continue;
                }

                ticket.awaitDone();
                return;

            } catch (InterruptedException e) {
                if (away) {
                    monitor.studentBackFromLeaving(studentId);
                } else {
                    monitor.cancelTicket(ticket);
                }

                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private long randomRetryDelay() {
        if (retryDelay == 0) {
            return 0;
        }

        long min = retryDelay / 2;
        return min + ThreadLocalRandom.current().nextLong(retryDelay + 1);
    }
}
