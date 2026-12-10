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
}

