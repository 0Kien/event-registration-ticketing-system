package services;

import exceptions.EventEaseException;
import models.Ticket;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/** Loads fictional events and participants so the app has data to demonstrate. */
public class SampleData {

    private SampleData() { }

    public static void load(EventManager eventManager, RegistrationManager registrationManager) {
        try {
            LocalDate today = LocalDate.now();

            // Dates are relative to today so "upcoming events" always has data.
            eventManager.addEvent("EVT-001", "Computer Science Orientation", "Orientation",
                    today.plusDays(7), LocalTime.of(9, 0), "Main Auditorium", 100);
            eventManager.addEvent("EVT-002", "Java Programming Workshop", "Workshop",
                    today.plusDays(10), LocalTime.of(13, 0), "Computer Laboratory 2", 6);   // small: easy to fill
            eventManager.addEvent("EVT-003", "Technology and Innovation Seminar", "Seminar",
                    today.plusDays(14), LocalTime.of(10, 0), "Function Hall", 80);
            eventManager.addEvent("EVT-004", "University Acquaintance Party", "Social",
                    today.plusDays(21), LocalTime.of(18, 0), "School Gymnasium", 150);
            eventManager.addEvent("EVT-005", "Cybersecurity Awareness Seminar", "Seminar",
                    today.minusDays(10), LocalTime.of(14, 0), "Room 301", 40);             // past: has attendance

            String[][] p = {
                {"2026-0001", "Maria Santos",       "BSCS", "1", "maria.santos@student.example.edu"},
                {"2026-0002", "Juan Dela Cruz",     "BSIT", "2", "juan.delacruz@student.example.edu"},
                {"2026-0003", "Angela Reyes",       "BSCS", "3", "angela.reyes@student.example.edu"},
                {"2026-0004", "Mark Villanueva",    "BSIS", "1", "mark.villanueva@student.example.edu"},
                {"2026-0005", "Kristine Flores",    "BSCS", "2", "kristine.flores@student.example.edu"},
                {"2026-0006", "Paolo Mendoza",      "BSIT", "4", "paolo.mendoza@student.example.edu"},
                {"2026-0007", "Bianca Torres",      "BSCS", "1", "bianca.torres@student.example.edu"},
                {"2026-0008", "Rafael Navarro",     "BSIT", "3", "rafael.navarro@student.example.edu"},
                {"2026-0009", "Camille Ramos",      "BSIS", "2", "camille.ramos@student.example.edu"},
                {"2026-0010", "Joshua Bautista",    "BSCS", "4", "joshua.bautista@student.example.edu"},
                {"2026-0011", "Denise Aquino",      "BSIT", "1", "denise.aquino@student.example.edu"},
                {"2026-0012", "Miguel Garcia",      "BSCS", "2", "miguel.garcia@student.example.edu"},
                {"2026-0013", "Trisha Domingo",     "BSIS", "3", "trisha.domingo@student.example.edu"},
                {"2026-0014", "Carlo Lim",          "BSIT", "2", "carlo.lim@student.example.edu"}
            };

            register(registrationManager, "EVT-001", p, 0, 8);
            register(registrationManager, "EVT-002", p, 2, 8);    // 6 of 6: EVT-002 is FULL
            register(registrationManager, "EVT-003", p, 5, 10);
            register(registrationManager, "EVT-004", p, 9, 12);
            register(registrationManager, "EVT-005", p, 4, 14);   // 10 registrations

            // Past event: 7 attended, 1 cancelled, 2 no-shows
            ArrayList<Ticket> past = registrationManager.getTicketsForEvent("EVT-005", true);
            for (int i = 0; i < 7; i++) {
                registrationManager.markAttended(past.get(i).getTicketNumber());
            }
            registrationManager.cancelRegistration(past.get(9).getTicketNumber());

        } catch (EventEaseException e) {
            System.out.println("Sample data could not be loaded: " + e.getMessage());
        }
    }

    private static void register(RegistrationManager rm, String eventId, String[][] p,
                                 int from, int to) throws EventEaseException {
        for (int i = from; i < to; i++) {
            rm.registerParticipant(eventId, p[i][0], p[i][1], p[i][2],
                    Integer.parseInt(p[i][3]), p[i][4]);
        }
    }
}
