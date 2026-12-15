
import gui.MainFrame;
import javax.swing.SwingUtilities;
import services.EventManager;
import services.RegistrationManager;
import services.SampleData;

public class Main {
   public static void main(String[] args) {
      EventManager eventManager = new EventManager();
      RegistrationManager regManager = new RegistrationManager(eventManager);
      SampleData.load(eventManager, regManager);  

      MainFrame.applyTheme();  
      SwingUtilities.invokeLater(() -> new MainFrame(eventManager, regManager).setVisible(true));
   }
}
