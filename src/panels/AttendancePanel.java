package panels;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class AttendancePanel extends JPanel implements ActionListener {
    private ArrayList<String> list = new ArrayList<>();
    private ArrayList<Boolean> tracker = new ArrayList<>();
    private ArrayList<JRadioButton> isTrue = new ArrayList<>();
    private ArrayList<JRadioButton> isFalse = new ArrayList<>();
    private ArrayList<JButton> confirmButton = new ArrayList<>();
    private ArrayList<Boolean> confirmed = new ArrayList<>();
    private JButton saveButton;

    public AttendancePanel(ArrayList<String> list, int width, int height) {
        setPreferredSize(new Dimension(width, height));
        setLayout(new BorderLayout());
        this.list = list;

        JPanel listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));

        if (list != null && !list.isEmpty()) {
            for (int i = 0; i < list.size(); i++) {
                tracker.add(null);
                confirmed.add(false);
            }

            list.forEach(name -> {
                JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
                JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
                rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

                JLabel nameLabel = new JLabel(name);
                JRadioButton newTrueButton = new JRadioButton("True");
                JRadioButton newFalseButton = new JRadioButton("False");
                JButton confirm = new JButton("Confirm");

                ButtonGroup group = new ButtonGroup();
                group.add(newTrueButton);
                group.add(newFalseButton);

                confirm.addActionListener(this);

                rightPanel.add(newTrueButton);
                rightPanel.add(newFalseButton);
                rightPanel.add(confirm);

                rowPanel.add(nameLabel, BorderLayout.WEST);
                rowPanel.add(rightPanel, BorderLayout.EAST);
                listContainer.add(rowPanel);

                isTrue.add(newTrueButton);
                isFalse.add(newFalseButton);
                confirmButton.add(confirm);
            });
        }

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        add(scrollPane, BorderLayout.CENTER);

        saveButton = new JButton("Save Attendance");
        saveButton.addActionListener(e -> showUnconfirmedMessage());
        add(saveButton, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int index = confirmButton.indexOf(e.getSource());
        if (index != -1) {
            String name = list.get(index);
            boolean selectedTrue = isTrue.get(index).isSelected();
            boolean selectedFalse = isFalse.get(index).isSelected();

            if (!selectedTrue && !selectedFalse) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please select True or False for " + name,
                    "Missing Selection",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            tracker.set(index, selectedTrue);
            confirmed.set(index, true);
        }
    }

    public boolean isAllConfirmed() {
        for (int i = 0; i < confirmed.size(); i++) {
            if (!confirmed.get(i)) {
                return false;
            }
        }
        return true;
    }

    public void showUnconfirmedMessage() {
        for (int i = 0; i < confirmed.size(); i++) {
            if (!confirmed.get(i)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Must confirm at index: " + i + " (" + list.get(i) + ")",
                    "Unconfirmed Attendance",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "All attendance rows confirmed.",
            "Attendance Saved",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public ArrayList<Boolean> getTracker() {
        return tracker;
    }
}