package gui;

import core.StateListener;
import simulation.SimulationController;
import utils.SimulationLogger;


import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame implements StateListener {

  
    private static final int MAX_TAS = 20;
    private static final int MAX_CHAIRS = 50;
    private static final int MAX_STUDENTS = 200;

  
    private JTextField tasField;
    private JTextField chairsField;
    private JTextField studentsField;

    
    private JButton startButton;
    private JButton stopButton;

 
    private JLabel tasWorkingLabel;
    private JLabel tasSleepingLabel;
    private JLabel studentsWaitingLabel;
    private JLabel studentsLaterLabel;

    private JTextArea logArea;

    private final SimulationController controller;
    private boolean closeWhenFinished = false;

    public MainFrame() {
        setTitle("Sleeping TA Simulation");
        setSize(550, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        controller = new SimulationController(this);

        add(createInputPanel(), BorderLayout.NORTH);
        add(createOutputPanel(), BorderLayout.CENTER);
        add(createLogPanel(), BorderLayout.SOUTH);

        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());

        stopButton.setEnabled(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (controller.isRunning()) {
                    closeWhenFinished = true;
                    stopSimulation();
                } else {
                    dispose();
                }
            }
        });
    }

  

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("INPUTS"));

        tasField = new JTextField("2");
        chairsField = new JTextField("3");
        studentsField = new JTextField("20");

        startButton = new JButton("START");
        stopButton = new JButton("STOP");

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
        panel.setBorder(
                BorderFactory.createTitledBorder("LIVE OUTPUTS")
        );

        tasWorkingLabel = createValueLabel(new Color(0, 130, 0));
        tasSleepingLabel = createValueLabel(new Color(90, 90, 90));
        studentsWaitingLabel = createValueLabel(new Color(210, 120, 0));
        studentsLaterLabel = createValueLabel(new Color(190, 0, 0));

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
     
    private JLabel createValueLabel(Color color) {
        JLabel label = new JLabel("0");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setForeground(color);
        return label;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(
                BorderFactory.createTitledBorder("SIMULATION EVENTS")
        );

        logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        panel.add(new JScrollPane(logArea), BorderLayout.CENTER);
        return panel;
    }


    private void startSimulation() {
        try {
            int numberOfTAs =
                    Integer.parseInt(tasField.getText().trim());

            int numberOfChairs =
                    Integer.parseInt(chairsField.getText().trim());

            int numberOfStudents =
                    Integer.parseInt(studentsField.getText().trim());

            if (numberOfTAs <= 0) {
                throw new IllegalArgumentException(
                        "Number of TAs must be greater than zero."
                );
            }

            if (numberOfTAs > MAX_TAS) {
                throw new IllegalArgumentException(
                        "Number of TAs cannot exceed " + MAX_TAS + "."
                );
            }

            if (numberOfChairs < 0) {
                throw new IllegalArgumentException(
                        "Number of chairs cannot be negative."
                );
            }

            if (numberOfChairs > MAX_CHAIRS) {
                throw new IllegalArgumentException(
                        "Number of chairs cannot exceed " + MAX_CHAIRS + "."
                );
            }

            if (numberOfStudents <= 0) {
                throw new IllegalArgumentException(
                        "Number of students must be greater than zero."
                );
            }

            if (numberOfStudents > MAX_STUDENTS) {
                throw new IllegalArgumentException(
                        "Number of students cannot exceed " + MAX_STUDENTS + "."
                );
            }

            logArea.setText("");
            setInputsEnabled(false);
            stopButton.setEnabled(true);

            controller.startSimulation(
                    numberOfTAs,
                    numberOfChairs,
                    numberOfStudents
            );

        } catch (NumberFormatException ex) {
            showError("Please enter valid integer numbers.");
            setInputsEnabled(true);

        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            setInputsEnabled(true);
        }
    }

    private void stopSimulation() {
        if (controller.isRunning()) {
            stopButton.setEnabled(false);
            appendLog("Stop requested by user.");
            controller.stopSimulation();
        }
    }

    private void setInputsEnabled(boolean enabled) {
        tasField.setEnabled(enabled);
        chairsField.setEnabled(enabled);
        studentsField.setEnabled(enabled);
        startButton.setEnabled(enabled);
        stopButton.setEnabled(!enabled);
    }

    public void simulationFinished(String results) {
        SwingUtilities.invokeLater(() -> {
            setInputsEnabled(true);
            appendLog("Simulation finished.");

            if (results != null && !results.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        results,
                        "Simulation Results",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            if (closeWhenFinished) {
                dispose();
            }
        });
    }

    @Override
    public void onUpdate(
            int working,
            int sleeping,
            int waiting,
            int comeLater
    ) {
        SwingUtilities.invokeLater(() -> {
            tasWorkingLabel.setText(String.valueOf(working));
            tasSleepingLabel.setText(String.valueOf(sleeping));
            studentsWaitingLabel.setText(String.valueOf(waiting));
            studentsLaterLabel.setText(String.valueOf(comeLater));
        });
    }

    @Override
    public void onLog(String message) {
        SimulationLogger.log(message);
        appendLog(message);
    }

    public void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(
                    logArea.getDocument().getLength()
            );
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
