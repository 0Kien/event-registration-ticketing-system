import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.TitledBorder;
import java.util.ArrayList; 
import java.util.HashMap;
class EventRegistrationFrame extends JFrame{
        private ArrayList<String> list = new ArrayList<>();   
         JTextField FirstName = new JTextField();
         JTextField LastName = new JTextField();
        public EventRegistrationFrame(){
               setTitle("Event Registration System");
               setSize(400, 400);
               setDefaultCloseOperation(EXIT_ON_CLOSE);
                JPanel buttonPanel = new JPanel(new GridLayout(5, 5, 3, 1));
                
                setLayout(new BorderLayout(5, 5));
                JLabel title = new JLabel("Event Registration System");
                JButton CreateEvent = new JButton("Create Event");
                
                JButton Register = new JButton("Register");
                JButton Manage = new JButton("Manage");
                JButton[]buttons = {CreateEvent, Register, Manage};
                Register.setSize(50,50);
                Manage.setSize(50,50);
                CreateEvent.setSize(50,50);

                add(title, BorderLayout.NORTH);
                
                
                for(int i = 0; i < buttons.length; i++){
                  
                  buttonPanel.add(buttons[i]);
                }
                 buttons[0].addActionListener(e -> EventGUI());
               add(buttonPanel, BorderLayout.WEST);
               setVisible(true);
                }
                
                
               
               
            //Creates a new Frame if CreateEvent is Clicked  
         private void EventGUI(){
                JFrame frame = new JFrame("Create Event");
                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                frame.setSize(400, 400);
                frame.setLayout(new BorderLayout(5, 5));
                JPanel textPanel = new JPanel(new GridBagLayout());
                JTextField EventName = new JTextField(20);
                JLabel title = new JLabel("Enter Event Name:");
                JButton confirm = new JButton("Confirm");
                
                confirm.addActionListener(e -> {
                 addEvent(EventName);
                 JOptionPane.showMessageDialog(frame, "Event has been added.");
                 frame.dispose();
                 });
                   
                textPanel.add(title);
                textPanel.add(EventName);
                frame.add(textPanel);
                frame.add(confirm, BorderLayout.SOUTH);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                }
                public void addEvent(JTextField EventName){
                   list.add(String.format("%s", EventName));
                   }
                public static void main(String[] args){
                  new EventRegistrationFrame();
                  }
                  }