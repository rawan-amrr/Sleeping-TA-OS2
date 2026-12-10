package gui;

    import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    // خانات الإدخال (Inputs)
    private JTextField tasField;
    private JTextField chairsField;
    private JTextField studentsField;

    // أزرار
    private JButton startButton;
    private JButton stopButton;

    // كلمات المخرجات (Outputs)
    private JLabel tasWorkingLabel;
    private JLabel tasSleepingLabel;
    private JLabel studentsWaitingLabel;
    private JLabel studentsLaterLabel;

    public MainFrame() {
        setTitle("Sleeping TA Simulation");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createInputPanel(), BorderLayout.NORTH);
        add(createOutputPanel(), BorderLayout.CENTER);
        setupButtons(); 
    }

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

            setRunningState(true);
            System.out.println("START: TAs=" + tas + ", Chairs=" + chairs + ", Students=" + students);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid whole numbers.");
        }
    }

    private void onStopClicked() {
        setRunningState(false);
        System.out.println("STOP");
    }

    private void setRunningState(boolean running) {
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
        tasField.setEnabled(!running);
        chairsField.setEnabled(!running);
        studentsField.setEnabled(!running);
    }


}

