package panels;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ReportPanel extends JPanel {
    private JLabel summaryLabel;
    private JPanel rowsPanel;

    public ReportPanel(ArrayList<String> students, ArrayList<Boolean> attendance, int width, int height) {
        setPreferredSize(new Dimension(width, height));
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        summaryLabel = new JLabel("", SwingConstants.CENTER);
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD, 14f));
        add(summaryLabel, BorderLayout.NORTH);

        rowsPanel = new JPanel();
        rowsPanel.setLayout(new BoxLayout(rowsPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(rowsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        add(scrollPane, BorderLayout.CENTER);

        setData(students, attendance);
    }

    public void setData(ArrayList<String> students, ArrayList<Boolean> attendance) {
        rowsPanel.removeAll();

        if (students == null || attendance == null || students.isEmpty()) {
            summaryLabel.setText("No attendance stats available.");
            revalidate();
            repaint();
            return;
        }

        int total = students.size();
        int present = 0;
        int absent = 0;

        for (int i = 0; i < total; i++) {
            String name = students.get(i);
            Boolean isPresent = i < attendance.size() ? attendance.get(i) : null;

            String labelText;
            Color color;

            if (Boolean.TRUE.equals(isPresent)) {
                present++;
                labelText = "Present";
                color = new Color(0, 130, 0);
            } else if (Boolean.FALSE.equals(isPresent)) {
                absent++;
                labelText = "Absent";
                color = new Color(180, 0, 0);
            } else {
                labelText = "Unset";
                color = Color.GRAY;
            }

            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

            JLabel nameLabel = new JLabel(name);
            JLabel statusLabel = new JLabel(labelText);
            statusLabel.setForeground(color);

            row.add(nameLabel, BorderLayout.WEST);
            row.add(statusLabel, BorderLayout.EAST);
            rowsPanel.add(row);
        }

        double presentRate = (present * 100.0) / total;
        double absentRate = (absent * 100.0) / total;

        summaryLabel.setText(String.format(
            "Total: %d   |   Present: %d (%.1f%%)   |   Absent: %d (%.1f%%)",
            total, present, presentRate, absent, absentRate
        ));

        rowsPanel.revalidate();
        rowsPanel.repaint();
    }
}