package models;

public class Participant {

   private final String participantId;
   private String fullName;
   private String course;
   private int yearLevel;
   private String email;

   public Participant(String participantId, String fullName, String course, int yearLevel, String email) {
      this.participantId = participantId;
      this.fullName = fullName;
      this.course = course;
      this.yearLevel = yearLevel;
      this.email = email;
   }
   
   public String getParticipantId() { 
      return participantId; 
   }
   
   public String getFullName() { 
      return fullName; 
   }
   
   public String getCourse() { 
      return course; 
   }
   
   public int getYearLevel() { 
      return yearLevel; 
   }
   
   public String getEmail() { 
      return email; 
   }
   
   public void setFullName(String fullName) { 
      this.fullName = fullName; 
   }
   
   public void setCourse(String course) { 
      this.course = course; 
   }
   
   public void setYearLevel(int yearLevel) { 
      this.yearLevel = yearLevel; 
   }
   
   public void setEmail(String email) { 
      this.email = email; 
   }
}