
package core;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class OfficeMonitor {

    public enum Result {
        WOKE_TA, SEATED, NO_CHAIR
    }

    public static class Ticket {

        public final int studentId;
        public final Result result;

        private final Semaphore done = new Semaphore(0);

        private final long arrivalTime;
        private long helpStartTime;

        Ticket(int studentId, Result result) {
            this.studentId = studentId;
            this.result = result;
            this.arrivalTime = System.nanoTime();
        }

        public void awaitDone() throws InterruptedException {
            done.acquire();
        }

        public void markHelpStart() {
            helpStartTime = System.nanoTime();
        }

        public long getWaitingTimeMillis() {
            return (helpStartTime - arrivalTime) / 1_000_000;
        }
    }

    private final ReentrantLock mutex = new ReentrantLock();
    private final Semaphore chairs;
    private final Semaphore availableTAs;
    private final Semaphore wake = new Semaphore(0);

    private final Queue<Ticket> directQueue = new LinkedList<>();
    private final Queue<Ticket> chairQueue = new LinkedList<>();

    private final Set<Integer> awayStudents = new HashSet<>();

    private int sleepingTAs;
    private int workingTAs;
    private int waiting;
    private int comeLater;
    private int totalHelped;
    private int totalTurnedAway;

    private long totalWaitingTimeMillis;

    private volatile StateListener listener;

    private final ExecutorService notifier =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "monitor-notifier");
                t.setDaemon(true);
                return t;
            });

    public OfficeMonitor(int numTAs, int numChairs) {

        if (numTAs <= 0 || numChairs < 0) {
            throw new IllegalArgumentException(
                    "Number of TAs must be positive and chairs cannot be negative."
            );
        }

        chairs = new Semaphore(numChairs);
        availableTAs = new Semaphore(numTAs);
        sleepingTAs = numTAs;
    }

    public void setListener(StateListener l) {

        mutex.lock();

        try {
            listener = l;
            notifyListener(null);
        } finally {
            mutex.unlock();
        }
    }

    public Ticket requestHelp(int studentId) {

        mutex.lock();

        try {

            if (availableTAs.tryAcquire()) {

                sleepingTAs--;
                workingTAs++;

                Ticket t = new Ticket(studentId, Result.WOKE_TA);

                directQueue.add(t);
                wake.release();

                notifyListener(
                        "Student " + studentId + " woke up a TA"
                );

                return t;
            }

            if (chairs.tryAcquire()) {

                waiting++;

                Ticket t = new Ticket(studentId, Result.SEATED);

                chairQueue.add(t);

                notifyListener(
                        "Student " + studentId + " is waiting on a chair"
                );

                return t;
            }

            comeLater++;
            totalTurnedAway++;

            awayStudents.add(studentId);

            notifyListener(
                    "Student " + studentId +
                            " found no chair, will come later"
            );

            return new Ticket(studentId, Result.NO_CHAIR);

        } finally {
            mutex.unlock();
        }
    }

    public void studentBackFromLeaving(int studentId) {

        mutex.lock();

        try {

            if (awayStudents.remove(studentId)) {

                comeLater--;

                notifyListener(
                        "Student " + studentId +
                                " is back and tries again"
                );
            }

        } finally {
            mutex.unlock();
        }
    }

    public void cancelTicket(Ticket ticket) {

        if (ticket == null) {
            return;
        }

        mutex.lock();

        try {

            if (chairQueue.remove(ticket)) {

                waiting--;
                chairs.release();

                notifyListener(
                        "Student " + ticket.studentId +
                                " cancelled the request"
                );

            } else if (directQueue.remove(ticket)) {

                workingTAs--;
                sleepingTAs++;
                availableTAs.release();

                notifyListener(
                        "Student " + ticket.studentId +
                                " cancelled the request"
                );
            }

        } finally {
            mutex.unlock();
        }
    }

    public Ticket waitForStudent() throws InterruptedException {

        while (true) {

            wake.acquire();

            mutex.lock();

            try {
                Ticket ticket = directQueue.poll();

                if (ticket != null) {
                    return ticket;
                }

            } finally {
                mutex.unlock();
            }
        }
    }

    public Ticket finishAndGetNext(int taId, Ticket current) {

        if (current == null) {
            throw new IllegalArgumentException(
                    "Current ticket cannot be null."
            );
        }

        mutex.lock();

        try {

            totalHelped++;

            totalWaitingTimeMillis += current.getWaitingTimeMillis();

            Ticket next = chairQueue.poll();

            if (next != null) {

                chairs.release();
                waiting--;

                notifyListener(
                        "TA " + taId +
                                " takes student " + next.studentId +
                                " from a chair"
                );

            } else {

                workingTAs--;
                sleepingTAs++;
                availableTAs.release();

                notifyListener("TA " + taId + " goes to sleep");
            }

            current.done.release();

            return next;

        } finally {
            mutex.unlock();
        }
    }

    public int getTotalHelped() {

        mutex.lock();

        try {
            return totalHelped;
        } finally {
            mutex.unlock();
        }
    }

    public int getTotalTurnedAway() {

        mutex.lock();

        try {
            return totalTurnedAway;
        } finally {
            mutex.unlock();
        }
    }

    public long getTotalWaitingTimeMillis() {

        mutex.lock();

        try {
            return totalWaitingTimeMillis;
        } finally {
            mutex.unlock();
        }
    }

    private void notifyListener(String logMessage) {

        final StateListener l = listener;

        if (l == null) {
            return;
        }

        final int w = workingTAs;
        final int s = sleepingTAs;
        final int wt = waiting;
        final int c = comeLater;

        notifier.execute(() -> {

            l.onUpdate(w, s, wt, c);

            if (logMessage != null) {
                l.onLog(logMessage);
            }
        });
    }

    public void shutdown() {
        notifier.shutdown();
    }
}
