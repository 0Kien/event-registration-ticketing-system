package gui;

import exceptions.EventEaseException;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.Event;
import models.Participant;
import models.Ticket;
import models.TicketStatus;
import services.EventManager;
import services.RegistrationManager;
import services.Validator;

// The main window. It only shows things and calls EventManager / RegistrationManager
// to do the real work (validation, ticket numbers, capacity checks).
public class MainFrame extends JFrame {

   private static final Color NAVY = new Color(0x14213D);
   private static final Color NAVY_LIGHT = new Color(0x243B55);
   private static final Color BG = new Color(0xF5F6F8);
   private static final Color BORDER = new Color(0xD1D5DB);
   private static final Color TEXT = new Color(0x212529);
   private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

   private final EventManager eventManager;
   private final RegistrationManager regManager;

   // ----- Events tab -----
   private JTextField txtEventId = new JTextField();
   private JTextField txtEventName = new JTextField();
   private JComboBox<String> cbCategory = new JComboBox<>(Event.CATEGORIES);
   private JTextField txtVenue = new JTextField();
   private JTextField txtDate = new JTextField();
   private JTextField txtTime = new JTextField();
   private JTextField txtCapacity = new JTextField();
   private JTextField txtEventSearch = new JTextField(14);
   private DefaultTableModel eventModel = new DefaultTableModel(new String[]{"Event ID", "Name", "Category",
         "Date", "Time", "Venue", "Capacity", "Registered", "Remaining", "Status"}, 0);
   private JTable eventTable = new JTable(eventModel);
   private ArrayList<Event> shownEvents = new ArrayList<>();   // events currently shown in the table

   // ----- Registration tab -----
   private JComboBox<Event> cbRegEvent = new JComboBox<>();
   private JTextField txtParticipantId = new JTextField();
   private JTextField txtFullName = new JTextField();
   private JTextField txtCourse = new JTextField();
   private JComboBox<Integer> cbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
   private JTextField txtEmail = new JTextField();
   private JTextField txtRegSearch = new JTextField(14);
   private JCheckBox chkShowCancelled = new JCheckBox("Show cancelled", true);
   private DefaultTableModel ticketModel = new DefaultTableModel(new String[]{"Ticket No", "Event", "Participant ID",
         "Full Name", "Course", "Year", "Email", "Status"}, 0);
   private JTable ticketTable = new JTable(ticketModel);
   private ArrayList<Ticket> shownTickets = new ArrayList<>();

   // ----- Attendance tab -----
   private JTextField txtAttSearch = new JTextField(14);
   private JTextField txtTicketNo = new JTextField(10);
   private DefaultTableModel attModel = new DefaultTableModel(new String[]{"Ticket No", "Event", "Participant ID",
         "Full Name", "Status", "Attended At"}, 0);
   private JTable attTable = new JTable(attModel);
   private ArrayList<Ticket> shownAttendance = new ArrayList<>();

   // ----- Reports tab -----
   private JComboBox<Event> cbReportEvent = new JComboBox<>();
   private JTextArea txtReport = new JTextArea();

   public MainFrame(EventManager eventManager, RegistrationManager regManager) {
      this.eventManager = eventManager;
      this.regManager = regManager;

      setTitle("EventEase - Event Registration and Ticketing System");
      setSize(950, 550);
      setDefaultCloseOperation(EXIT_ON_CLOSE);
      setLocationRelativeTo(null);

      JLabel header = new JLabel("EventEase  |  Event Registration and Ticketing System");
      header.setOpaque(true);
      header.setBackground(NAVY);
      header.setForeground(Color.WHITE);
      header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
      header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

      JTabbedPane tabs = new JTabbedPane();
      tabs.addTab("Events", createEventsPanel());
      tabs.addTab("Registration", createRegistrationPanel());
      tabs.addTab("Attendance", createAttendancePanel());
      tabs.addTab("Reports", createReportsPanel());

      add(header, BorderLayout.NORTH);
      add(tabs, BorderLayout.CENTER);

      // Refresh every list each time the user changes tabs
      tabs.addChangeListener(e -> refreshAll());
      refreshAll();
   }

   public static void applyTheme() {
      try {
         // Metal looks the same on macOS and Windows and respects our colors
         UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
      } catch (Exception e) {
         // if this fails, Java simply keeps the default look and feel
      }
      UIManager.put("Panel.background", BG);
      UIManager.put("CheckBox.background", BG);
      UIManager.put("OptionPane.background", BG);
      UIManager.put("Label.foreground", TEXT);
      UIManager.put("TabbedPane.selected", BG);
      UIManager.put("TabbedPane.contentAreaColor", BG);
   }

   // ==================== BUILDING THE PANELS ====================

   private JPanel createEventsPanel() {
      JPanel form = new JPanel(new GridLayout(4, 4, 8, 6));
      form.add(new JLabel("Event ID:"));
      form.add(txtEventId);
      form.add(new JLabel("Event name:"));
      form.add(txtEventName);
      form.add(new JLabel("Category:"));
      form.add(cbCategory);
      form.add(new JLabel("Venue:"));
      form.add(txtVenue);
      form.add(new JLabel("Date (yyyy-MM-dd):"));
      form.add(txtDate);
      form.add(new JLabel("Time (HH:mm, 24-hour):"));
      form.add(txtTime);
      form.add(new JLabel("Maximum capacity:"));
      form.add(txtCapacity);

      JButton btnAdd = button("Add");
      JButton btnUpdate = button("Update");
      JButton btnDelete = button("Delete");
      JButton btnClear = button("Clear Form");
      JButton btnSearch = button("Search");
      JButton btnShowAll = button("Show All");
      JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
      buttons.add(btnAdd);
      buttons.add(btnUpdate);
      buttons.add(btnDelete);
      buttons.add(btnClear);
      buttons.add(Box.createHorizontalStrut(20));
      buttons.add(new JLabel("Search:"));
      buttons.add(txtEventSearch);
      buttons.add(btnSearch);
      buttons.add(btnShowAll);

      JPanel top = new JPanel(new BorderLayout());
      top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
      top.add(form, BorderLayout.CENTER);
      top.add(buttons, BorderLayout.SOUTH);

      JPanel panel = new JPanel(new BorderLayout());
      panel.add(top, BorderLayout.NORTH);
      panel.add(scrollFor(eventTable, 80, 220, 90, 85, 60, 150, 70, 80, 75, 60), BorderLayout.CENTER);

      btnAdd.addActionListener(e -> addEvent());
      btnUpdate.addActionListener(e -> updateEvent());
      btnDelete.addActionListener(e -> deleteEvent());
      btnClear.addActionListener(e -> clearEventForm());
      btnSearch.addActionListener(e -> {
         refreshEventTable();
         if (shownEvents.isEmpty()) {
            showWarning("No events matched your search.");
         }
      });
      txtEventSearch.addActionListener(e -> refreshEventTable());
      btnShowAll.addActionListener(e -> {
         txtEventSearch.setText("");
         refreshEventTable();
      });
      eventTable.getSelectionModel().addListSelectionListener(e -> fillEventForm());
      return panel;
   }

   private JPanel createRegistrationPanel() {
      JPanel form = new JPanel(new GridLayout(3, 4, 8, 6));
      form.add(new JLabel("Event:"));
      form.add(cbRegEvent);
      form.add(new JLabel("Participant ID:"));
      form.add(txtParticipantId);
      form.add(new JLabel("Full name:"));
      form.add(txtFullName);
      form.add(new JLabel("Email:"));
      form.add(txtEmail);
      form.add(new JLabel("Course (e.g. BSCS):"));
      form.add(txtCourse);
      form.add(new JLabel("Year level:"));
      form.add(cbYear);

      JButton btnRegister = button("Register");
      JButton btnUpdate = button("Update");
      JButton btnCancel = button("Cancel Registration");
      JButton btnClear = button("Clear Form");
      JButton btnSearch = button("Search");
      JButton btnShowAll = button("Show All");
      JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
      buttons.add(btnRegister);
      buttons.add(btnUpdate);
      buttons.add(btnCancel);
      buttons.add(btnClear);
      buttons.add(Box.createHorizontalStrut(10));
      buttons.add(new JLabel("Search:"));
      buttons.add(txtRegSearch);
      buttons.add(btnSearch);
      buttons.add(btnShowAll);
      buttons.add(chkShowCancelled);

      JPanel top = new JPanel(new BorderLayout());
      top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
      top.add(form, BorderLayout.CENTER);
      top.add(buttons, BorderLayout.SOUTH);

      JPanel panel = new JPanel(new BorderLayout());
      panel.add(top, BorderLayout.NORTH);
      panel.add(scrollFor(ticketTable, 75, 190, 95, 130, 60, 40, 200, 75), BorderLayout.CENTER);

      btnRegister.addActionListener(e -> registerParticipant());
      btnUpdate.addActionListener(e -> updateRegistration());
      btnCancel.addActionListener(e -> cancelRegistration());
      btnClear.addActionListener(e -> clearRegForm());
      btnSearch.addActionListener(e -> {
         refreshTicketTable();
         if (shownTickets.isEmpty()) {
            showWarning("No registrations matched your search.");
         }
      });
      txtRegSearch.addActionListener(e -> refreshTicketTable());
      btnShowAll.addActionListener(e -> {
         txtRegSearch.setText("");
         refreshTicketTable();
      });
      chkShowCancelled.addActionListener(e -> refreshTicketTable());
      ticketTable.getSelectionModel().addListSelectionListener(e -> fillRegForm());
      return panel;
   }

   private JPanel createAttendancePanel() {
      JButton btnSearch = button("Search");
      JButton btnShowAll = button("Show All");
      JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
      searchRow.add(new JLabel("Search (ticket no., name, ID or event):"));
      searchRow.add(txtAttSearch);
      searchRow.add(btnSearch);
      searchRow.add(btnShowAll);

      JButton btnMark = button("Mark Attended");
      JPanel markRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
      markRow.add(new JLabel("Ticket number (click a row to fill it):"));
      markRow.add(txtTicketNo);
      markRow.add(btnMark);

      JPanel top = new JPanel(new GridLayout(2, 1));
      top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
      top.add(searchRow);
      top.add(markRow);

      JPanel panel = new JPanel(new BorderLayout());
      panel.add(top, BorderLayout.NORTH);
      panel.add(scrollFor(attTable, 80, 230, 100, 160, 90, 130), BorderLayout.CENTER);

      btnSearch.addActionListener(e -> {
         refreshAttendanceTable();
         if (shownAttendance.isEmpty()) {
            showWarning("No tickets matched your search.");
         }
      });
      txtAttSearch.addActionListener(e -> refreshAttendanceTable());
      btnShowAll.addActionListener(e -> {
         txtAttSearch.setText("");
         refreshAttendanceTable();
      });
      btnMark.addActionListener(e -> markAttended());
      attTable.getSelectionModel().addListSelectionListener(e -> {
         int row = attTable.getSelectedRow();
         if (row >= 0 && row < shownAttendance.size()) {
            txtTicketNo.setText(shownAttendance.get(row).getTicketNumber());
         }
      });
      return panel;
   }

   private JPanel createReportsPanel() {
      JButton btnGenerate = button("Generate Report");
      JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
      top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
      top.add(new JLabel("Event:"));
      top.add(cbReportEvent);
      top.add(btnGenerate);

      txtReport.setEditable(false);
      txtReport.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
      txtReport.setMargin(new Insets(8, 8, 8, 8));
      JScrollPane scroll = new JScrollPane(txtReport);
      scroll.setBorder(BorderFactory.createLineBorder(BORDER));

      JPanel center = new JPanel(new BorderLayout());
      center.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
      center.add(scroll, BorderLayout.CENTER);

      JPanel panel = new JPanel(new BorderLayout());
      panel.add(top, BorderLayout.NORTH);
      panel.add(center, BorderLayout.CENTER);

      btnGenerate.addActionListener(e -> generateReport());
      return panel;
   }

   // ==================== EVENT ACTIONS ====================

   private void addEvent() {
      try {
         eventManager.addEvent(txtEventId.getText(), txtEventName.getText(), (String) cbCategory.getSelectedItem(),
               Validator.parseDate(txtDate.getText()), Validator.parseTime(txtTime.getText()),
               txtVenue.getText(), Validator.parseCapacity(txtCapacity.getText()));
         showInfo("Event added successfully.");
         clearEventForm();
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());
      }
   }

   private void updateEvent() {
      Event selected = getSelectedEvent();
      if (selected == null) {
         return;
      }
      if (!txtEventId.getText().trim().equalsIgnoreCase(selected.getEventId())) {
         showError("Event ID cannot be changed. Clear the form and add a new event instead.");
         return;
      }
      try {
         // RegistrationManager.updateEvent also checks capacity against current registrations
         regManager.updateEvent(selected.getEventId(), txtEventName.getText(), (String) cbCategory.getSelectedItem(),
               Validator.parseDate(txtDate.getText()), Validator.parseTime(txtTime.getText()),
               txtVenue.getText(), Validator.parseCapacity(txtCapacity.getText()));
         showInfo("Event updated.");
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());
      }
   }

   private void deleteEvent() {
      Event selected = getSelectedEvent();
      if (selected == null || !confirm("Delete event \"" + selected.getName() + "\"?")) {
         return;
      }
      try {
         regManager.deleteEvent(selected.getEventId());   // refuses if it still has active registrations
         showInfo("Event deleted.");
         clearEventForm();
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());
      }
   }

   private Event getSelectedEvent() {
      int row = eventTable.getSelectedRow();
      if (row == -1) {
         showWarning("Please select an event in the table first.");
         return null;
      }
      return shownEvents.get(row);
   }

   private void fillEventForm() {
      int row = eventTable.getSelectedRow();
      if (row >= 0 && row < shownEvents.size()) {
         Event e = shownEvents.get(row);
         txtEventId.setText(e.getEventId());
         txtEventName.setText(e.getName());
         cbCategory.setSelectedItem(e.getCategory());
         txtVenue.setText(e.getVenue());
         txtDate.setText(e.getDate().toString());
         txtTime.setText(e.getTime().toString());
         txtCapacity.setText(String.valueOf(e.getMaxCapacity()));
      }
   }

   private void clearEventForm() {
      txtEventId.setText("");
      txtEventName.setText("");
      cbCategory.setSelectedIndex(0);
      txtVenue.setText("");
      txtDate.setText("");
      txtTime.setText("");
      txtCapacity.setText("");
      eventTable.clearSelection();
   }

   // ==================== REGISTRATION ACTIONS ====================

   private void registerParticipant() {
      Event event = (Event) cbRegEvent.getSelectedItem();
      if (event == null) {
         showWarning("Please create an event first.");
         return;
      }
      try {
         Ticket ticket = regManager.registerParticipant(event.getEventId(), txtParticipantId.getText(),
               txtFullName.getText(), txtCourse.getText(), (Integer) cbYear.getSelectedItem(), txtEmail.getText());
         showInfo("Registration successful.\nTicket number: " + ticket.getTicketNumber());
         clearRegForm();
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());   // duplicate, event full, invalid input, ...
      }
   }

   private void updateRegistration() {
      Ticket ticket = getSelectedTicket();
      if (ticket == null) {
         return;
      }
      boolean sameEvent = cbRegEvent.getSelectedItem() == ticket.getEvent();
      boolean sameId = txtParticipantId.getText().trim().equalsIgnoreCase(ticket.getParticipant().getParticipantId());
      if (!sameEvent || !sameId) {
         showError("Event and Participant ID cannot be changed. Cancel this ticket and register again instead.");
         return;
      }
      try {
         regManager.updateRegistration(ticket.getTicketNumber(), txtFullName.getText(), txtCourse.getText(),
               (Integer) cbYear.getSelectedItem(), txtEmail.getText());
         showInfo("Registration updated.");
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());
      }
   }

   private void cancelRegistration() {
      Ticket ticket = getSelectedTicket();
      if (ticket == null || !confirm("Cancel ticket " + ticket.getTicketNumber() + "?")) {
         return;
      }
      try {
         regManager.cancelRegistration(ticket.getTicketNumber());
         showInfo("Ticket " + ticket.getTicketNumber() + " was cancelled. The slot is available again.");
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());
      }
   }

   private Ticket getSelectedTicket() {
      int row = ticketTable.getSelectedRow();
      if (row == -1) {
         showWarning("Please select a registration in the table first.");
         return null;
      }
      return shownTickets.get(row);
   }

   private void fillRegForm() {
      int row = ticketTable.getSelectedRow();
      if (row >= 0 && row < shownTickets.size()) {
         Ticket t = shownTickets.get(row);
         Participant p = t.getParticipant();
         cbRegEvent.setSelectedItem(t.getEvent());
         txtParticipantId.setText(p.getParticipantId());
         txtFullName.setText(p.getFullName());
         txtCourse.setText(p.getCourse());
         cbYear.setSelectedItem(p.getYearLevel());
         txtEmail.setText(p.getEmail());
      }
   }

   private void clearRegForm() {
      txtParticipantId.setText("");
      txtFullName.setText("");
      txtCourse.setText("");
      cbYear.setSelectedIndex(0);
      txtEmail.setText("");
      ticketTable.clearSelection();
   }

   // ==================== ATTENDANCE ACTION ====================

   private void markAttended() {
      try {
         Ticket ticket = regManager.markAttended(txtTicketNo.getText());
         showInfo("Attendance recorded for " + ticket.getParticipant().getFullName()
               + " (" + ticket.getTicketNumber() + ").");
         txtTicketNo.setText("");
         refreshAll();
      } catch (EventEaseException ex) {
         showError(ex.getMessage());   // not found, already attended, cancelled
      }
   }

   // ==================== REPORT ACTION ====================

   private void generateReport() {
      Event event = (Event) cbReportEvent.getSelectedItem();
      if (event == null) {
         showWarning("Please select an event first.");
         return;
      }
      String id = event.getEventId();
      String line = "--------------------------------------------------------------------------\n";

      StringBuilder sb = new StringBuilder();
      sb.append("EVENT REPORT\n").append(line);
      sb.append(reportRow("Event:", id + " - " + event.getName()));
      sb.append(reportRow("Date and time:", event.getDate() + " " + event.getTime()));
      sb.append(reportRow("Venue:", event.getVenue()));
      sb.append(reportRow("Status:", regManager.getEventStatus(event)));
      sb.append(reportRow("Capacity:", event.getMaxCapacity()));
      sb.append(reportRow("Total registrations:", regManager.countActiveRegistrations(id)));
      sb.append(reportRow("Remaining slots:", regManager.getRemainingSlots(event)));
      sb.append(reportRow("Total attended:", regManager.countAttended(id)));
      sb.append(reportRow("Attendance rate:", String.format("%.1f%%", regManager.getAttendancePercentage(id))));

      sb.append("\nPARTICIPANT LIST (includes cancelled tickets)\n").append(line);
      sb.append(String.format("%-10s %-12s %-22s %-7s %-5s %s\n", "Ticket", "ID", "Name", "Course", "Year", "Status"));
      for (Ticket t : regManager.getTicketsForEvent(id, true)) {
         Participant p = t.getParticipant();
         sb.append(String.format("%-10s %-12s %-22s %-7s %-5s %s\n", t.getTicketNumber(), p.getParticipantId(),
               p.getFullName(), p.getCourse(), p.getYearLevel(), t.getStatus()));
      }

      sb.append("\nATTENDANCE LIST\n").append(line);
      int attended = 0;
      for (Ticket t : regManager.getTicketsForEvent(id, false)) {
         if (t.getStatus() == TicketStatus.ATTENDED) {
            attended++;
            sb.append(String.format("%-10s %-22s %s\n", t.getTicketNumber(), t.getParticipant().getFullName(),
                  t.getAttendedAt().format(STAMP)));
         }
      }
      if (attended == 0) {
         sb.append("(no attendance recorded yet)\n");
      }

      sb.append("\nALL EVENTS\n").append(line);
      sb.append(reportRow("Total events:", eventManager.getTotalEvents()));
      sb.append(reportRow("Total registrations:", regManager.getTotalRegistrations()));
      sb.append(reportRow("Total attended:", regManager.getTotalAttended()));
      sb.append(reportRow("Overall attendance:", String.format("%.1f%%", regManager.getOverallAttendancePercentage())));

      txtReport.setText(sb.toString());
      txtReport.setCaretPosition(0);
   }

   private String reportRow(String label, Object value) {
      return String.format("%-22s%s\n", label, value);
   }

   // ==================== REFRESHING THE SCREEN ====================

   private void refreshAll() {
      refreshEventTable();
      fillEventCombo(cbRegEvent);
      fillEventCombo(cbReportEvent);
      refreshTicketTable();
      refreshAttendanceTable();
   }

   private void refreshEventTable() {
      shownEvents = eventManager.searchEvents(txtEventSearch.getText());
      eventModel.setRowCount(0);
      for (Event e : shownEvents) {
         eventModel.addRow(new Object[]{e.getEventId(), e.getName(), e.getCategory(), e.getDate(), e.getTime(),
               e.getVenue(), e.getMaxCapacity(), regManager.countActiveRegistrations(e.getEventId()),
               regManager.getRemainingSlots(e), regManager.getEventStatus(e)});
      }
   }

   private void refreshTicketTable() {
      shownTickets = new ArrayList<>();
      for (Ticket t : regManager.searchTickets(txtRegSearch.getText())) {
         if (chkShowCancelled.isSelected() || t.isActive()) {
            shownTickets.add(t);
         }
      }
      ticketModel.setRowCount(0);
      for (Ticket t : shownTickets) {
         Participant p = t.getParticipant();
         ticketModel.addRow(new Object[]{t.getTicketNumber(), t.getEvent().getName(), p.getParticipantId(),
               p.getFullName(), p.getCourse(), p.getYearLevel(), p.getEmail(), t.getStatus()});
      }
   }

   private void refreshAttendanceTable() {
      shownAttendance = regManager.searchTickets(txtAttSearch.getText());
      attModel.setRowCount(0);
      for (Ticket t : shownAttendance) {
         String attendedAt = t.getAttendedAt() == null ? "-" : t.getAttendedAt().format(STAMP);
         attModel.addRow(new Object[]{t.getTicketNumber(), t.getEvent().getName(), t.getParticipant().getParticipantId(),
               t.getParticipant().getFullName(), t.getStatus(), attendedAt});
      }
   }

   // Reloads a combo box with all events but keeps the current choice
   private void fillEventCombo(JComboBox<Event> combo) {
      Object selected = combo.getSelectedItem();
      combo.removeAllItems();
      for (Event e : eventManager.getAllEvents()) {
         combo.addItem(e);
      }
      if (selected != null) {
         combo.setSelectedItem(selected);
      }
   }

   // ==================== SMALL HELPERS ====================

   private JButton button(String text) {
      JButton b = new JButton(text);
      b.setBackground(NAVY);
      b.setForeground(Color.WHITE);
      b.setFocusPainted(false);
      b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(NAVY_LIGHT),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)));
      return b;
   }

   // Makes a table read-only, applies the colors and returns it inside a scroll pane
   private JPanel scrollFor(JTable table, int... widths) {
      table.setDefaultEditor(Object.class, null);
      table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      table.setRowHeight(22);
      table.setGridColor(BORDER);
      table.setSelectionBackground(NAVY_LIGHT);
      table.setSelectionForeground(Color.WHITE);
      table.getTableHeader().setBackground(NAVY);
      table.getTableHeader().setForeground(Color.WHITE);
      table.getTableHeader().setReorderingAllowed(false);
      for (int i = 0; i < widths.length; i++) {
         table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
      }
      JScrollPane scroll = new JScrollPane(table);
      scroll.getViewport().setBackground(Color.WHITE);
      scroll.setBorder(BorderFactory.createLineBorder(BORDER));

      JPanel wrapper = new JPanel(new BorderLayout());   // adds some spacing around the table
      wrapper.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
      wrapper.add(scroll, BorderLayout.CENTER);
      return wrapper;
   }

   private void showInfo(String message) {
      JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
   }

   private void showWarning(String message) {
      JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
   }

   private void showError(String message) {
      JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
   }

   private boolean confirm(String message) {
      return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
   }
}
