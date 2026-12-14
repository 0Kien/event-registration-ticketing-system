package models;

public class Participant {

   final String participantId;
   String fullName;
   String course;
   int yearLevel;
   String email;

   public Participant(String participantId, String fullName, String course, int yearLevel, String email) {
      this.participantId = participantId;
      this.fullName = fullName;
      this.course = course;
      this.yearLevel = yearLevel;
      this.email = email;
   }
}