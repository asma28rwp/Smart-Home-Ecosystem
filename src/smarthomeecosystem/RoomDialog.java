import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
public class RoomDialog extends JDialog {   
    private RoomManager roomManager;
    private DeviceManager deviceManager;
    private DefaultTableModel model;
    private JTable table;

    private Color darkBg=new Color(18,28,42);
    private Color cardBg=new Color(35,52,72);
    private Color panelBg=new Color(28,40,58);
    private Color blue=new Color(0, 162, 232);
    private Color textColor=new Color(220,235,255);
    RoomDialog(JFrame parent,RoomManager rm,DeviceManager dm){
        super(parent,"Room Management",true);
        roomManager=rm;
        deviceManager=dm;      
        setSize(580,400);
        setLocationRelativeTo(parent);
        setResizable(false);
        JPanel main=new JPanel(new BorderLayout(5,5));
        main.setBackground(darkBg);
        main.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JLabel title=new JLabel("Room Management",SwingConstants.CENTER);
        title.setForeground(blue);
        title.setFont(new Font("SansSerif",Font.BOLD,16));
        main.add(title,BorderLayout.NORTH);

        String[] cols={"Room Name","No. of Devices","Device List"};
        model=new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){
                return false;
            }
        };   
        table=new JTable(model);
        setupTable(table);
        JScrollPane scroll=new JScrollPane(table);
        scroll.getViewport().setBackground(cardBg);
        scroll.setBorder(BorderFactory.createLineBorder(blue));
        main.add(scroll,BorderLayout.CENTER);

        JPanel btnPanel=new JPanel(new FlowLayout(FlowLayout.CENTER,8,8));
        btnPanel.setBackground(darkBg);
        JButton btnAdd=makeBtn("Add Room",new Color(0,160,80));    // emerald
        JButton btnRemove=makeBtn("Remove Room",new Color(200,40,40));   // deep red
        JButton btnAssign=makeBtn("Assign Device",new Color(0,120,215));   // royal blue
        JButton btnUnassign=makeBtn("Unassign Device",new Color(180,100,0));   // amber
        JButton btnOn=makeBtn("Turn All ON",new Color(34,177,76));   // bright green
        JButton btnOff=makeBtn("Turn All OFF",new Color(180,50,50));   // red
        btnAdd.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                addRoom();
            }
        });
        btnRemove.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                removeRoom(); 
            }
        });
        btnAssign.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                assignDevice(); 
            }
        });       
        btnUnassign.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                unassignDevice();
            }
        });       
        btnOn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                turnAll(true); 
            }
        }); 
        btnOff.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                turnAll(false); 
            }
        });
        btnPanel.add(btnAdd);
        btnPanel.add(btnRemove);
        btnPanel.add(btnAssign);
        btnPanel.add(btnUnassign);
        btnPanel.add(btnOn);
        btnPanel.add(btnOff);     
        main.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(main);
        refreshTable();
    }
    private void refreshTable(){
        model.setRowCount(0);
        ArrayList<Room> rooms=roomManager.getRooms();  
        for(int i=0;i<rooms.size();i++){
            Room r=rooms.get(i);
            ArrayList<Integer> ids=r.getDeviceIDs();
            String namesList="";
            for(int j=0;j<ids.size();j++){
                Device d=deviceManager.findDevice(ids.get(j));
                if(d!=null){
                    if(namesList.length()>0)
                        namesList=namesList + ", ";
                    namesList=namesList+d.getDeviceName();
                }
            }     
            if(namesList.equals(""))
                namesList="None";       
            Object[] row={r.getRoomName(),ids.size()+" device(s)",namesList};
            model.addRow(row);
        }
    }
    private String getSelectedRoomName(){
        int row=table.getSelectedRow();
        if(row<0){
            JOptionPane.showMessageDialog(this,"Please select a room first.","No Selection",JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String)model.getValueAt(row,0);
    }
    private void addRoom(){
        String name=JOptionPane.showInputDialog(this,"Enter room name:");
        if(name==null)
            return;
        name=name.trim();
        if(name.equals(""))
            return;
        if(roomManager.findRoom(name)!=null){
            JOptionPane.showMessageDialog(this,"Room already exists!","Error",JOptionPane.ERROR_MESSAGE);
            return;
        } 
        roomManager.addRoom(new Room(name));
        refreshTable();
    }
    private void removeRoom(){
        String name=getSelectedRoomName();
        if(name==null)
            return;        
        int choice=JOptionPane.showConfirmDialog(this,"Remove room: "+name+"?","Confirm",JOptionPane.YES_NO_OPTION);
        if(choice==JOptionPane.YES_OPTION){
            roomManager.removeRoom(name);
            refreshTable();
        }
    }
    private void assignDevice(){
        String roomName=getSelectedRoomName();
        if(roomName==null)
            return;
        Room room=roomManager.findRoom(roomName);
        ArrayList<Device> devices=deviceManager.getDevices();       
        if(devices.isEmpty()){
            JOptionPane.showMessageDialog(this,"No devices available.","Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] options=new String[devices.size()];
        for(int i=0;i<devices.size();i++){
            options[i]=devices.get(i).getDeviceID()+" - "+devices.get(i).getDeviceName();
        }
        String chosen=(String) JOptionPane.showInputDialog(this,"Choose device to assign:","Assign Device", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);        
        if(chosen!=null){
            String idStr=chosen.split(" - ")[0].trim();
            int id=Integer.parseInt(idStr);
            room.addDevice(id);
            roomManager.saveToFile();
            refreshTable();
        }
    }
    private void unassignDevice(){
        String roomName=getSelectedRoomName();
        if(roomName==null)
            return;   
        Room room=roomManager.findRoom(roomName);
        if(room==null)
            return;
        ArrayList<Integer> ids=room.getDeviceIDs();
        if(ids.isEmpty()){
            JOptionPane.showMessageDialog(this,"No devices in this room.","Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] options=new String[ids.size()];
        for(int i=0;i<ids.size();i++){
            Device d=deviceManager.findDevice(ids.get(i));
            String dname="Unknown";
            if(d!=null)
                dname=d.getDeviceName();
            options[i]=ids.get(i)+" - "+dname;
        }
        String chosen=(String) JOptionPane.showInputDialog(this,"Choose device to remove:","Unassign", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);       
        if(chosen!=null){
            int id=Integer.parseInt(chosen.split(" - ")[0].trim());
            room.removeDevice(id);
            roomManager.saveToFile();
            refreshTable();
        }
    }
    private void turnAll(boolean on){
        String roomName=getSelectedRoomName();
        if(roomName==null)
            return;
        Room room=roomManager.findRoom(roomName);
        if(room==null)
            return;
        ArrayList<Integer> ids=room.getDeviceIDs();
        for(int i=0;i<ids.size();i++){
            Device d=deviceManager.findDevice(ids.get(i));
            if(d!=null){
                if(on)
                    d.turnON();
                else
                    d.turnOFF();
            }
        } 
        deviceManager.saveToFile();  
        String msg;
        if(on)
            msg="All devices in "+roomName+" turned ON.";
        else
            msg="All devices in "+roomName+" turned OFF.";
        JOptionPane.showMessageDialog(this,msg,"Done",JOptionPane.INFORMATION_MESSAGE);
        refreshTable();
    }
    private JButton makeBtn(String text,Color bg){
        JButton btn=new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Times New Roman",Font.BOLD,11));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    private void setupTable(JTable t){
        t.setBackground(cardBg);
        t.setForeground(textColor);
        t.setSelectionBackground(blue);
        t.setSelectionForeground(Color.WHITE);
        t.setGridColor(new Color(50,70,95));
        t.setRowHeight(26);
        t.setFont(new Font("Times New Roman",Font.PLAIN,13));
        t.getTableHeader().setBackground(panelBg);
        t.getTableHeader().setForeground(blue);
        t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));
    }
}
