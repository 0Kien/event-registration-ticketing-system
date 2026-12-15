package services;

import exceptions.DuplicateRecordException;
import exceptions.EventEaseException;
import exceptions.EventFullException;
import exceptions.InvalidOperationException;
import exceptions.RecordNotFoundException;
import exceptions.ValidationException;
import models.Event;
import models.Participant;
import models.Ticket;
import models.TicketStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Handles registrations (tickets), attendance, and all statistics.
 * Remaining slots are CALCULATED (capacity - active tickets) instead of stored,
 * so cancelling a ticket automatically restores a slot.
 */
public class RegistrationManager {

    private final EventManager eventManager;
    private final ArrayList<Participant> participants = new ArrayList<>();
    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private int ticketCounter = 0;

    public RegistrationManager(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    // ================= REGISTRATION =================

    public Ticket registerParticipant(String eventId, String participantId, String fullName,
                                      String course, int yearLevel, String email)
            throws EventEaseException {
        // 1. Validate everything BEFORE changing any data
        Event event = eventManager.findById(eventId);
        String pid = Validator.requireId(participantId, "Participant ID");
        String name = Validator.requireText(fullName, "Full name");
        String crs = Validator.requireText(course, "Course");
        Validator.checkYearLevel(yearLevel);
        String mail = Validator.requireEmail(email);

        // 2. Business rules
        if (findActiveTicket(event.getEventId(), pid) != null) {
            throw new DuplicateRecordException("Participant " + pid
                + " is already registered for \"" + event.getName() + "\".");
        }
        if (getRemainingSlots(event) <= 0) {
            throw new EventFullException("\"" + event.getName() + "\" is already full.");
        }

        // 3. Reuse the Participant if the ID is known, otherwise create one
        Participant participant = findParticipant(pid);
        if (participant == null) {
            participant = new Participant(pid, name, crs, yearLevel, mail);
            participants.add(participant);
        } else {
            participant.setFullName(name);
            participant.setCourse(crs);
            participant.setYearLevel(yearLevel);
            participant.setEmail(mail);
        }

        // 4. Issue the ticket
        Ticket ticket = new Ticket(generateTicketNumber(), participant, event);
        tickets.add(ticket);
        return ticket;
    }

    /** Edits the participant details tied to a ticket. Cancelled tickets cannot be edited. */
    public void updateRegistration(String ticketNumber, String fullName, String course,
                                   int yearLevel, String email) throws EventEaseException {
        Ticket ticket = findTicket(ticketNumber);
        if (!ticket.isActive()) {
            throw new InvalidOperationException("A cancelled registration cannot be updated.");
        }
        String name = Validator.requireText(fullName, "Full name");
        String crs = Validator.requireText(course, "Course");
        Validator.checkYearLevel(yearLevel);
        String mail = Validator.requireEmail(email);

        Participant p = ticket.getParticipant();
        p.setFullName(name);
        p.setCourse(crs);
        p.setYearLevel(yearLevel);
        p.setEmail(mail);
    }

    public void cancelRegistration(String ticketNumber) throws EventEaseException {
        Ticket ticket = findTicket(ticketNumber);
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new InvalidOperationException("Ticket " + ticket.getTicketNumber() + " is already cancelled.");
        }
        if (ticket.getStatus() == TicketStatus.ATTENDED) {
            throw new InvalidOperationException("An attended ticket cannot be cancelled.");
        }
        ticket.cancel();   // slot is restored automatically (see getRemainingSlots)
    }

    // ================= ATTENDANCE =================

    public Ticket markAttended(String ticketNumber) throws EventEaseException {
        Ticket ticket = findTicket(ticketNumber);
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new InvalidOperationException("Ticket " + ticket.getTicketNumber()
                + " is cancelled and cannot be used for attendance.");
        }
        if (ticket.getStatus() == TicketStatus.ATTENDED) {
            throw new DuplicateRecordException("Attendance for ticket " + ticket.getTicketNumber()
                + " was already recorded.");
        }
        ticket.markAttended();
        return ticket;
    }

    // ================= EVENT RULES THAT NEED REGISTRATION DATA =================

    /** Use this (not EventManager.updateEvent) so capacity can't drop below current registrations. */
    public void updateEvent(String eventId, String name, String category, LocalDate date,
                            LocalTime time, String venue, int maxCapacity) throws EventEaseException {
        int active = countActiveRegistrations(eventId);
        if (maxCapacity < active) {
            throw new ValidationException("Capacity cannot be lower than the " + active
                + " active registration(s).");
        }
        eventManager.updateEvent(eventId, name, category, date, time, venue, maxCapacity);
    }

    /** Use this (not EventManager.removeEvent) so events with active registrations are protected. */
    public void deleteEvent(String eventId) throws EventEaseException {
        Event event = eventManager.findById(eventId);
        int active = countActiveRegistrations(event.getEventId());
        if (active > 0) {
            throw new InvalidOperationException("\"" + event.getName() + "\" has " + active
                + " active registration(s). Cancel them first.");
        }
        // Remove leftover cancelled tickets of this event (loop backwards when removing)
        for (int i = tickets.size() - 1; i >= 0; i--) {
            if (tickets.get(i).getEvent() == event) {
                tickets.remove(i);
            }
        }
        eventManager.removeEvent(event.getEventId());
    }

    // ================= LOOKUPS =================

    public Ticket findTicket(String ticketNumber) throws RecordNotFoundException {
        String key = ticketNumber == null ? "" : ticketNumber.trim();
        for (Ticket t : tickets) {
            if (t.getTicketNumber().equalsIgnoreCase(key)) {
                return t;
            }
        }
        throw new RecordNotFoundException("Ticket \"" + key + "\" was not found.");
    }

    public ArrayList<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    /** Search by ticket number, participant name, participant ID, or event name. */
    public ArrayList<Ticket> searchTickets(String keyword) {
        ArrayList<Ticket> results = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Ticket t : tickets) {
            if (key.isEmpty()
                    || t.getTicketNumber().toLowerCase().contains(key)
                    || t.getParticipant().getFullName().toLowerCase().contains(key)
                    || t.getParticipant().getParticipantId().toLowerCase().contains(key)
                    || t.getEvent().getName().toLowerCase().contains(key)) {
                results.add(t);
            }
        }
        return results;
    }

    public ArrayList<Ticket> getTicketsForEvent(String eventId, boolean includeCancelled) {
        ArrayList<Ticket> results = new ArrayList<>();
        for (Ticket t : tickets) {
            if (t.getEvent().getEventId().equalsIgnoreCase(eventId)
                    && (includeCancelled || t.isActive())) {
                results.add(t);
            }
        }
        return results;
    }

    public ArrayList<Participant> getAllParticipants() {
        return new ArrayList<>(participants);
    }

    // ================= STATISTICS =================

    public int countActiveRegistrations(String eventId) {
        return getTicketsForEvent(eventId, false).size();
    }

    public int countAttended(String eventId) {
        int count = 0;
        for (Ticket t : tickets) {
            if (t.getEvent().getEventId().equalsIgnoreCase(eventId)
                    && t.getStatus() == TicketStatus.ATTENDED) {
                count++;
            }
        }
        return count;
    }

    public int getRemainingSlots(Event event) {
        return event.getMaxCapacity() - countActiveRegistrations(event.getEventId());
    }

    /** Attended / active registrations x 100. Returns 0 if nobody registered. */
    public double getAttendancePercentage(String eventId) {
        int active = countActiveRegistrations(eventId);
        if (active == 0) return 0.0;
        return countAttended(eventId) * 100.0 / active;
    }

    public int getTotalRegistrations() {
        int count = 0;
        for (Ticket t : tickets) {
            if (t.isActive()) count++;
        }
        return count;
    }

    public int getTotalAttended() {
        int count = 0;
        for (Ticket t : tickets) {
            if (t.getStatus() == TicketStatus.ATTENDED) count++;
        }
        return count;
    }

    public int getTotalRemainingSlots() {
        int total = 0;
        for (Event e : eventManager.getAllEvents()) {
            total += getRemainingSlots(e);
        }
        return total;
    }

    public double getOverallAttendancePercentage() {
        int active = getTotalRegistrations();
        if (active == 0) return 0.0;
        return getTotalAttended() * 100.0 / active;
    }

    /** "Past", "Full" or "Open" - used by the GUI for colour-coded status labels. */
    public String getEventStatus(Event event) {
        if (event.getDate().isBefore(LocalDate.now())) return "Past";
        if (getRemainingSlots(event) <= 0) return "Full";
        return "Open";
    }

    // ================= PRIVATE HELPERS =================

    private String generateTicketNumber() {
        ticketCounter++;
        return String.format("TKT-%04d", ticketCounter);
    }

    private Participant findParticipant(String participantId) {
        for (Participant p : participants) {
            if (p.getParticipantId().equalsIgnoreCase(participantId)) {
                return p;
            }
        }
        return null;
    }

    private Ticket findActiveTicket(String eventId, String participantId) {
        for (Ticket t : tickets) {
            if (t.isActive()
                    && t.getEvent().getEventId().equalsIgnoreCase(eventId)
                    && t.getParticipant().getParticipantId().equalsIgnoreCase(participantId)) {
                return t;
            }
        }
        return null;
    }
}
