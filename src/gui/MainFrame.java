package gui;

import core.StateListener;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements StateListener {

    // Called when START is pressed (after input validation)
    public interface StartHandler {
        void onStart(int tas, int chairs, int students);
    }

    // Inputs
    private JTextField tasField;
    private JTextField chairsField;
    private JTextField studentsField;

    // Buttons
    private JButton startButton;
    private JButton stopButton;

    // Outputs
    private JLabel tasWorkingLabel;
    private JLabel tasSleepingLabel;
    private JLabel studentsWaitingLabel;
    private JLabel studentsLaterLabel;

    // Connection points with the rest of the team
    private StartHandler startHandler;
    private Runnable stopHandler;

    public MainFrame() {
        setTitle("Sleeping TA Simulation");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createInputPanel(), BorderLayout.NORTH);
        add(createOutputPanel(), BorderLayout.CENTER);
        setupButtons();
    }

    // ---------- Connection points for the other members ----------

    public void setOnStart(StartHandler handler) {
        this.startHandler = handler;
    }

    public void setOnStop(Runnable handler) {
        this.stopHandler = handler;
    }

    /** Real-time update. Safe to call from ANY thread. */
    public void updateStats(int tasWorking, int tasSleeping,
                            int studentsWaiting, int studentsLater) {
        SwingUtilities.invokeLater(() -> {
            tasWorkingLabel.setText(String.valueOf(tasWorking));
            tasSleepingLabel.setText(String.valueOf(tasSleeping));
            studentsWaitingLabel.setText(String.valueOf(studentsWaiting));
            studentsLaterLabel.setText(String.valueOf(studentsLater));
        });
    }

    /** Call this when the simulation ends by itself. Safe from any thread. */
    public void simulationFinished() {
        SwingUtilities.invokeLater(() -> setRunningState(false));
    }

    // ---------- StateListener (called by the backend) ----------

    @Override
    public void onUpdate(int working, int sleeping, int waiting, int comeLater) {
        updateStats(working, sleeping, waiting, comeLater);
    }

    @Override
    public void onLog(String message) {
        System.out.println(message);
    }

    // ---------- UI building ----------

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("INPUTS"));

        tasField = new JTextField("2");
        chairsField = new JTextField("3");
        studentsField = new JTextField("20");

        startButton = new JButton("START");
        stopButton = new JButton("STOP");
        stopButton.setEnabled(false);

        panel.add(new JLabel("Number of TAs:"));
        panel.add(tasField);
        panel.add(new JLabel("Number of Chairs:"));
        panel.add(chairsField);
        panel.add(new JLabel("Number of Students:"));
        panel.add(studentsField);
        panel.add(startButton);
        panel.add(stopButton);

        return panel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("OUTPUTS"));

        tasWorkingLabel = new JLabel("0");
        tasSleepingLabel = new JLabel("0");
        studentsWaitingLabel = new JLabel("0");
        studentsLaterLabel = new JLabel("0");

        panel.add(new JLabel("TAs Working:"));
        panel.add(tasWorkingLabel);
        panel.add(new JLabel("TAs Sleeping:"));
        panel.add(tasSleepingLabel);
        panel.add(new JLabel("Students Waiting:"));
        panel.add(studentsWaitingLabel);
        panel.add(new JLabel("Students Coming Later:"));
        panel.add(studentsLaterLabel);

        return panel;
    }

    // ---------- Buttons ----------

    private void setupButtons() {
        startButton.addActionListener(e -> onStartClicked());
        stopButton.addActionListener(e -> onStopClicked());
    }

    private void onStartClicked() {
        try {
            int tas = Integer.parseInt(tasField.getText().trim());
            int chairs = Integer.parseInt(chairsField.getText().trim());
            int students = Integer.parseInt(studentsField.getText().trim());

            if (tas <= 0 || chairs < 0 || students <= 0) {
                JOptionPane.showMessageDialog(this,
                    "TAs and Students must be at least 1, Chairs can't be negative.");
                return;
            }

            updateStats(0, tas, 0, 0);   // reset outputs: all TAs start asleep
            setRunningState(true);

            if (startHandler != null) {
                startHandler.onStart(tas, chairs, students);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid whole numbers.");
        }
    }

    private void onStopClicked() {
        setRunningState(false);
        if (stopHandler != null) {
            stopHandler.run();
        }
    }

    private void setRunningState(boolean running) {
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
        tasField.setEnabled(!running);
        chairsField.setEnabled(!running);
        studentsField.setEnabled(!running);
    }
}