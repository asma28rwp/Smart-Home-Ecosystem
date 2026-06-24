import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
public class DashboardPanel extends JPanel {   
    private DeviceManager deviceManager;
    private RoomManager roomManager;
    private NotificationService notificationService;
    private JLabel totalLbl;
    private JLabel onLbl;
    private JLabel offLbl;
    private JLabel alertLbl;
    private JLabel roomLbl;
    private JLabel notifLbl;
    DashboardPanel(DeviceManager dm,RoomManager rm,NotificationService ns){
        deviceManager=dm;
        roomManager=rm;
        notificationService=ns;
        setBackground(new Color(18,28,42));
        setLayout(new GridLayout(1,6,8,0));
        setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        totalLbl=addCard("Total Devices","0",new Color(0,100,160));
        onLbl=addCard("Devices ON","0",new Color(30,160,80));
        offLbl=addCard("Devices OFF","0",new Color(180,50,50));
        alertLbl=addCard("Active Alerts","0",new Color(180,120,0));
        roomLbl=addCard("Rooms","0",new Color(80,50,160));
        notifLbl=addCard("Notifications","0",new Color(0,140,120));
        refresh();
    }
    private JLabel addCard(String title,String val,Color bg){
        JPanel card=new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel titleLabel=new JLabel(title,SwingConstants.CENTER);
        titleLabel.setForeground(new Color(200,230,255));
        titleLabel.setFont(new Font("Times New Roman",Font.PLAIN,16));
        JLabel valueLabel=new JLabel(val,SwingConstants.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Times New Roman",Font.BOLD,22));
        card.add(titleLabel,BorderLayout.NORTH);
        card.add(valueLabel,BorderLayout.CENTER);
        final Color original=bg;
        card.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){
                card.setBackground(original.brighter());
            }
            public void mouseExited(MouseEvent e){
                card.setBackground(original);
            }
        });
        add(card);
        return valueLabel;
    }
    public void refresh(){
        int alertCount=0;
        ArrayList<Device> devList=deviceManager.getDevices();
        for(int i=0;i<devList.size();i++){
            Device d=devList.get(i);
            if(d instanceof SecuritySensor)
            {
                SecuritySensor ss=(SecuritySensor)d;
                if(ss.isAlertActive())
                    alertCount++;
            }
        }
        
        totalLbl.setText(String.valueOf(deviceManager.getDevices().size()));
        onLbl.setText(String.valueOf(deviceManager.getOnCount()));
        offLbl.setText(String.valueOf(deviceManager.getOffCount()));
        alertLbl.setText(String.valueOf(alertCount));
        roomLbl.setText(String.valueOf(roomManager.getRooms().size()));
        notifLbl.setText(String.valueOf(notificationService.getNotificationLog().size()));
    }
}
