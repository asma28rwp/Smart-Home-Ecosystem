import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.SimpleDateFormat;
//import java.util.Date;
public class MainWindow extends JFrame {   
    private DeviceManager deviceManager;
    private UserManager userManager;
    private NotificationService notificationService;
    private RoomManager roomManager;
    private User currentUser;
    private DashboardPanel dashboardPanel;
    private JTable deviceTable;
    private DefaultTableModel tableModel;
    private JTextArea logArea;
    private JLabel statusBar;

    private static final Color DARK=new Color(18,28,42);
    private static final Color PANEL=new Color(28,40,58);
    private static final Color CARD=new Color(35,52,72);
    private static final Color BLUE=new Color(0,162,232);
    private static final Color TEXT=new Color(220,235,255);
    private static final Color GREEN=new Color(50,200,100);
    private static final Color RED=new Color(200,60,60);
    MainWindow(DeviceManager dm,UserManager um,NotificationService ns,RoomManager rm,User user){
        deviceManager=dm;
        userManager=um;
        notificationService=ns;
        roomManager=rm;
        currentUser=user;
        setTitle("Smart Home Ecosystem - "+user.getUsername()+" ("+user.getRole()+")");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(900,600)); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(DARK);
        setLayout(new BorderLayout(5,5));
        add(buildTopBar(),BorderLayout.NORTH);
        add(buildCenter(),BorderLayout.CENTER);
        add(buildStatusBar(),BorderLayout.SOUTH);
        refreshTable();
        log("Logged in as "+user.getUsername()+" ("+user.getRole()+")");
    }
    private JPanel buildTopBar(){
        JPanel north=new JPanel(new BorderLayout());
        north.setBackground(PANEL);
        JPanel topRow=new JPanel(new BorderLayout());
        topRow.setBackground(PANEL);
        topRow.setBorder(BorderFactory.createEmptyBorder(10,15,8,15));
        JLabel title=new JLabel("  Smart Home Ecosystem");
        title.setForeground(BLUE);
        title.setFont(new Font("Times New Roman",Font.BOLD,20));
        JLabel userLabel=new JLabel(currentUser.getUsername()+"  |  "+currentUser.getRole());
        userLabel.setForeground(TEXT);
        userLabel.setFont(new Font("Times New Roman",Font.PLAIN,13));
        JButton logoutBtn = makeBtn("Logout",new Color(180,50,50));
        logoutBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                dispose();
                new SmartHomeApp().start();
            }
        });
        JPanel rightSide=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        rightSide.setBackground(PANEL);
        rightSide.add(userLabel);
        rightSide.add(logoutBtn);
        topRow.add(title, BorderLayout.WEST);
        topRow.add(rightSide, BorderLayout.EAST);
        dashboardPanel=new DashboardPanel(deviceManager,roomManager,notificationService);
        north.add(topRow,BorderLayout.NORTH);
        north.add(dashboardPanel,BorderLayout.CENTER);
        return north;
    }
    private JSplitPane buildCenter(){
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,buildLeftPanel(),buildRightPanel());
        split.setResizeWeight(0.72);  
        split.setDividerSize(6);
        split.setOneTouchExpandable(true);
        return split;
    }
    private JPanel buildLeftPanel(){
        JPanel p=new JPanel(new BorderLayout(5,5));
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(8,8,5,4));
        String[] cols={"ID","Name","Type","Status","Details","Room"};
        tableModel=new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){ 
                return false; 
            }
        };
        deviceTable=new JTable(tableModel);
        setupTable(deviceTable);
        JScrollPane scroll=new JScrollPane(deviceTable);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BLUE, 1));
        JPanel btnPanel=buildButtons();
        JScrollPane btnScroll=new JScrollPane(btnPanel,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        btnScroll.setBorder(BorderFactory.createEmptyBorder());
        btnScroll.setBackground(DARK);
        btnScroll.getViewport().setBackground(DARK);
        btnScroll.setPreferredSize(new Dimension(0,90));
        p.add(scroll,BorderLayout.CENTER);
        p.add(btnScroll,BorderLayout.SOUTH);
        return p;
    }
    private JPanel buildButtons(){
        JPanel outer=new JPanel(new BorderLayout());
        outer.setBackground(DARK);
        JPanel row1=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        row1.setBackground(DARK);
        JButton btnOn=makeBtn("Turn ON",new Color(34,177,76));   // bright green
        JButton btnOff=makeBtn("Turn OFF",new Color(200,40,40)); // deep red
        JButton btnControl=makeBtn("Control Device",new Color(130,80,180));
        JButton btnSearch=makeBtn("Search",new Color(0,120,215));   // royal blue
        JButton btnRooms=makeBtn("Rooms",new Color(180,100,0));   // amber
        btnOn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                turnDevice(true); 
            }
        });
        btnOff.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                turnDevice(false);
            }
        });
        btnControl.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                controlDevice(); 
            }
        });
        btnSearch.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){ 
                searchDevice(); }
        });
        btnRooms.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e)               {
                RoomDialog rd = new RoomDialog(MainWindow.this, roomManager, deviceManager);
                rd.setVisible(true);
                refreshTable();
            }
        });
        row1.add(btnOn);
        row1.add(btnOff);
        row1.add(btnControl);
        row1.add(btnSearch);
        row1.add(btnRooms);
        JPanel row2=new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        row2.setBackground(DARK);
        if(currentUser.isAdmin()){
            JButton btnAdd=makeBtn("Add Device",new Color(0,160,80));    // emerald
            JButton btnRemove=makeBtn("Remove Device",new Color(200,80,0));    // orange-red
            JButton btnUsers=makeBtn("Manage Users",new Color(80,60,180));   // indigo
            JButton btnSave=makeBtn("Save All",new Color(0,100,160));   // ocean blue
            btnAdd.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                    addDevice();
                }
            });
            btnRemove.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){ 
                    removeDevice(); 
                }
            });
            btnUsers.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                    manageUsers(); 
                }
            });
            btnSave.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){                    
                    deviceManager.saveToFile();
                    userManager.saveToFile();
                    roomManager.saveToFile();
                    log("Data saved to files");
                }
            });
            JLabel adminLabel=new JLabel("  Admin Controls: ");
            adminLabel.setForeground(new Color(255,200,50));
            adminLabel.setFont(new Font("Times New Roman",Font.BOLD,12));
            row2.add(adminLabel);
            row2.add(btnAdd);
            row2.add(btnRemove);
            row2.add(btnUsers);
            row2.add(btnSave);
        }
        outer.add(row1,BorderLayout.NORTH);
        outer.add(row2,BorderLayout.CENTER);
        return outer;
    }
    private JPanel buildRightPanel(){
        JPanel p=new JPanel(new BorderLayout(5,5));
        p.setBackground(DARK);
        p.setBorder(BorderFactory.createEmptyBorder(8,4,5,8));
        logArea=new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(CARD);
        logArea.setForeground(new Color(180,220,180));
        logArea.setFont(new Font("Monospaced",Font.PLAIN,12));
        logArea.setBorder(BorderFactory.createEmptyBorder(6,8,6,8));
        JScrollPane scroll=new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BLUE)," Activity Log ", TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), BLUE));
        
        JPanel notifPanel=new JPanel(new GridLayout(1,3,4,4));
        notifPanel.setBackground(DARK);
        notifPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BLUE), " Notifications ", TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), BLUE));
        JButton btn1=makeBtn("Send Notification",new Color(0,130,180));
        JButton btn2=makeBtn("View Notification Log",new Color(60,100,140));
        JButton btn3=makeBtn("View Alert Log",new Color(140,70,70));
        btn1.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                sendNotification(); 
            }
        });
        btn2.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                showLog("Notification Log", notificationService.getNotificationLog());
            }
        });
        btn3.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                showLog("Alert Log", notificationService.getAlertLog());
            }
        });
        notifPanel.add(btn1);
        notifPanel.add(btn2);
        notifPanel.add(btn3);
        p.add(scroll,BorderLayout.CENTER);
        p.add(notifPanel,BorderLayout.SOUTH);
        return p;
    }
    private JPanel buildStatusBar(){
        JPanel bar=new JPanel(new BorderLayout());
        bar.setBackground(new Color(12,20,32));
        bar.setBorder(BorderFactory.createEmptyBorder(4,12,4,12));
        statusBar=new JLabel("Ready");
        statusBar.setForeground(new Color(150,180,210));
        statusBar.setFont(new Font("Times New Roman",Font.PLAIN,13));
        bar.add(statusBar,BorderLayout.WEST);
        return bar;
    }
    private void refreshTable(){
        tableModel.setRowCount(0);
        ArrayList<Device> list=deviceManager.getDevices();
    
        for(int i=0;i<list.size();i++){
            Device d=list.get(i);
            String[] row=d.toTableRow();
            String roomName=roomManager.getRoomOfDevice(d.getDeviceID());
            Object[] fullRow={row[0],row[1],row[2],row[3],row[4],roomName};
            tableModel.addRow(fullRow);
        }
        deviceTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c){
                JLabel lbl=(JLabel) super.getTableCellRendererComponent(t,v,sel,foc,r,c);
                if("ON".equals(v))
                    lbl.setForeground(GREEN);
                else
                    lbl.setForeground(RED);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        });
        int total=deviceManager.getDevices().size();
        int on=deviceManager.getOnCount();
        int off=deviceManager.getOffCount();
        int rooms=roomManager.getRooms().size();       
        statusBar.setText("Total: " +total+ "  |  ON: " + on + "  |  OFF: " + off + "  |  Rooms: " + rooms);    
        if(dashboardPanel!=null)
            dashboardPanel.refresh();
    }
    private int getSelectedDeviceID(){
        int row=deviceTable.getSelectedRow();
        if(row<0){
            JOptionPane.showMessageDialog(this,"Please select a device from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        String idStr=(String) tableModel.getValueAt(row,0);
        return Integer.parseInt(idStr);
    }
    private void turnDevice(boolean on){
        int id=getSelectedDeviceID();
        if(id<0)
            return;
        
        Device d=deviceManager.findDevice(id);
        if(d==null)
            return; 
        if(on)
            d.turnON();
        else
            d.turnOFF();
        deviceManager.saveToFile();
        if(on)
            log("Turned ON: "+d.getDeviceName());
        else
            log("Turned OFF: "+d.getDeviceName());
        refreshTable();
    }
    private void controlDevice(){
        int id=getSelectedDeviceID();
        if(id<0)
            return; 
        Device d=deviceManager.findDevice(id);
        if(d==null)
            return;       
        String type=d.getDeviceType();      
        if(type.equals("Light"))
            controlLight((Light)d);
        else if(type.equals("Thermostat"))
            controlThermostat((Thermostat)d);
        else if(type.equals("SecuritySensor"))
            controlSensor((SecuritySensor)d);
        else if(type.equals("SmartLock"))
            controlLock((SmartLock)d);
        else if(type.equals("Camera"))
            controlCamera((Camera)d);
        else if(type.equals("SmartFan"))
            controlFan((SmartFan)d);
        else if(type.equals("SmartTV"))
            controlTV((SmartTV)d);      
        deviceManager.saveToFile();
        refreshTable();
    }
    private void controlLight(Light l){
        JSlider slider=new JSlider(0,100,l.getBrightnessLevel());
        slider.setMajorTickSpacing(25);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);       
        int result = JOptionPane.showConfirmDialog(this,slider,"Set Brightness - "+l.getDeviceName(), JOptionPane.OK_CANCEL_OPTION);
        if(result==JOptionPane.OK_OPTION){
            l.setBrightnessLevel(slider.getValue());
            log("Brightness set to "+slider.getValue()+"% for " + l.getDeviceName());
        }
    }
    private void controlThermostat(Thermostat t){
        String input = JOptionPane.showInputDialog(this,"Enter temperature (C):",t.getThermostat());
        if(input==null)
            return;   
        try
        {
            double temp=Double.parseDouble(input);
            t.setThermostat(temp);
            log("Thermostat set to "+temp+"C");
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this,"Please enter a valid number.","Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void controlSensor(SecuritySensor s){
        String[] options={"Trigger Alert","Reset Alert"};
        int result=JOptionPane.showOptionDialog(this,"Sensor: "+s.getDeviceName(),"Security Sensor", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if(result==0){
            s.triggerAlert();
            notificationService.sendAlert("Motion detected by "+s.getDeviceName());
            log("Alert triggered: "+s.getDeviceName());
        }
        else if(result==1){
            s.resetAlert();
            log("Alert reset: "+s.getDeviceName());
        }
    }
    private void controlLock(SmartLock l){
        String[] options={"Lock","Unlock"};
        String currentState=l.isLocked()?"LOCKED":"UNLOCKED";
        int result=JOptionPane.showOptionDialog(this,l.getDeviceName()+" is currently " + currentState, "Smart Lock", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if(result==0){
            l.lockDoor();
            log("Locked: "+l.getDeviceName());
        }
        else if(result==1){
            l.unlockDoor();
            log("Unlocked: "+l.getDeviceName());
        }
    }
    private void controlCamera(Camera c){
        String[] options={"Start Recording","Stop Recording"};
        String recState=c.isRecording()? "ON":"OFF";
        int result=JOptionPane.showOptionDialog(this,c.getDeviceName()+" - Recording: "+recState,"Camera Control", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);      
        if(result==0){
            c.startRecording();
            log("Camera started recording: "+c.getDeviceName());
        }
        else if(result==1){
            c.stopRecording();
            log("Camera stopped recording: "+c.getDeviceName());
        }
    }
    private void controlFan(SmartFan f){
        JSlider speedSlider=new JSlider(1,5,f.getSpeed());
        speedSlider.setMajorTickSpacing(1);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        JComboBox<String> modeBox=new JComboBox<String>(new String[]{"Normal","Sleep","Turbo"});
        modeBox.setSelectedItem(f.getMode());
        JPanel panel=new JPanel(new GridLayout(4,2,8,8));
        panel.add(new JLabel("Fan Speed (1-5):"));
        panel.add(speedSlider);
        panel.add(new JLabel("Fan Mode:"));
        panel.add(modeBox);      
        int result=JOptionPane.showConfirmDialog(this, panel, "Control Fan - " + f.getDeviceName(), JOptionPane.OK_CANCEL_OPTION);
        if(result==JOptionPane.OK_OPTION){
            f.setSpeed(speedSlider.getValue());
            f.setMode((String) modeBox.getSelectedItem());
            log("Fan updated: " +f.getDeviceName()+" speed="+f.getSpeed()+ " mode="+f.getMode());
        }
    }
    private void controlTV(SmartTV tv){
        if(tv.getStatus()==false){
            JOptionPane.showMessageDialog(this,"TV is OFF. Please turn it ON first.","TV is OFF",JOptionPane.WARNING_MESSAGE);
            return;
        }
        int currentChannel=tv.getChannel();
        if(currentChannel<1)
            currentChannel=1;
        int currentVolume=tv.getVolume();
        if(currentVolume<0)
            currentVolume=0;
        JSpinner channelSpinner=new JSpinner(new SpinnerNumberModel(tv.getChannel(),1,999,1));
        JSlider volumeSlider=new JSlider(0,100,tv.getVolume());
        volumeSlider.setMajorTickSpacing(20);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true); 
        JPanel panel=new JPanel(new GridLayout(4,2,8,8));
        panel.add(new JLabel("Channel:"));
        panel.add(channelSpinner);
        panel.add(new JLabel("Volume:"));
        panel.add(volumeSlider);
        int result=JOptionPane.showConfirmDialog(this,panel,"Control TV - "+tv.getDeviceName(),JOptionPane.OK_CANCEL_OPTION);
        if(result==JOptionPane.OK_OPTION){
            tv.changeChannel((int)channelSpinner.getValue());
            tv.setVolume(volumeSlider.getValue());
            log("TV updated: ch="+tv.getChannel()+" vol="+tv.getVolume());
        }
    }
    private void searchDevice(){
        String name=JOptionPane.showInputDialog(this,"Enter device name to search:");
        if(name==null||name.trim().equals(""))
            return;
        Device d=deviceManager.findDeviceByName(name.trim());
        if(d!=null){
            String statusStr=d.getStatus()?"ON":"OFF";
            String room=roomManager.getRoomOfDevice(d.getDeviceID());
            String info="ID: "+d.getDeviceID()+"\n"+"Name: "+d.getDeviceName()+"\n"+"Type: "+d.getDeviceType()+"\n"+"Status: "+statusStr+"\n"+"Details: "+d.getExtraInfo()+"\n"+"Room: "+room;       
            JOptionPane.showMessageDialog(this,info,"Device Found", JOptionPane.INFORMATION_MESSAGE);
            for(int i=0;i<tableModel.getRowCount();i++)
            {
                if(tableModel.getValueAt(i,0).equals(String.valueOf(d.getDeviceID())))
                {
                    deviceTable.setRowSelectionInterval(i,i);
                    break;
                }
            }
        }
        else
        {
            JOptionPane.showMessageDialog(this,"No device found with name: "+name,"Not Found",JOptionPane.WARNING_MESSAGE);
        }
    }
    private void addDevice(){
        JTextField idField=new JTextField();
        JTextField nameField=new JTextField();
        JComboBox<String> typeBox=new JComboBox<String>(new String[]{
            "Light","Thermostat","SecuritySensor","SmartLock","Camera","SmartFan","SmartTV"
        });
        JPanel panel=new JPanel(new GridLayout(0,2,8,8));
        panel.add(new JLabel("Device ID:"));
        panel.add(idField);
        panel.add(new JLabel("Device Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Device Type:"));
        panel.add(typeBox);
        int result=JOptionPane.showConfirmDialog(this,panel,"Add New Device", JOptionPane.OK_CANCEL_OPTION);
        if(result!=JOptionPane.OK_OPTION)
            return;
        try
        {
            int id=Integer.parseInt(idField.getText().trim());
            String name=nameField.getText().trim();       
            if(name.equals("")){
                JOptionPane.showMessageDialog(this, "Device name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if(deviceManager.findDevice(id)!=null){
                JOptionPane.showMessageDialog(this, "A device with this ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String type=(String)typeBox.getSelectedItem();
            Device d;            
            if(type.equals("Light"))
                d=new Light(id,name,true,"Light",50);
            else if(type.equals("Thermostat"))
                d=new Thermostat(id,name,true,"Thermostat",22.0);
            else if(type.equals("SecuritySensor"))
                d=new SecuritySensor(id,name,false,"SecuritySensor",false);
            else if(type.equals("SmartLock"))
                d=new SmartLock(id,name,true,"SmartLock",true);
            else if(type.equals("Camera"))
                d=new Camera(id,name,true,"Camera",false);
            else if(type.equals("SmartFan"))
                d=new SmartFan(id,name,true,"SmartFan",3,"Normal");
            else
                d=new SmartTV(id,name,true,"SmartTV",1,30);
            deviceManager.addDevice(d);
            log("New device added: "+name+" [" + type + "]");
            refreshTable();
        }
        catch(NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this, "Device ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeDevice(){
        int id=getSelectedDeviceID();
        if(id<0)
            return;
        Device d=deviceManager.findDevice(id);
        if(d==null)
            return;
        int confirm=JOptionPane.showConfirmDialog(this, "Are you sure you want to remove: " + d.getDeviceName() + "?", "Remove Device", JOptionPane.YES_NO_OPTION);
        if(confirm==JOptionPane.YES_OPTION){
            deviceManager.removeDevice(id);
            log("Removed device: " + d.getDeviceName());
            refreshTable();
        }
    }
    private void manageUsers(){
        String[] cols={"Username","Role"};
        DefaultTableModel uModel=new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c)
            {
                return false;
            }
        };      
        ArrayList<User> users=userManager.getUsers();
        for(int i=0;i<users.size();i++){
            uModel.addRow(new Object[]{users.get(i).getUsername(),users.get(i).getRole()});
        }       
        JTable uTable=new JTable(uModel);
        setupTable(uTable);
        JPanel panel=new JPanel(new BorderLayout(5,5));
        panel.setPreferredSize(new Dimension(380,260));
        panel.add(new JScrollPane(uTable),BorderLayout.CENTER);    
        JPanel btns=new JPanel(new FlowLayout());
        JButton addBtn=makeBtn("Add User",GREEN);
        JButton remBtn = makeBtn("Remove User",RED);
        btns.add(addBtn);
        btns.add(remBtn);
        panel.add(btns, BorderLayout.SOUTH);
        JDialog dlg=new JDialog(this,"Manage Users",true);
        dlg.setContentPane(panel);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        addBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                JTextField unField=new JTextField();
                JPasswordField pwField=new JPasswordField();
                JComboBox<String> roleBox=new JComboBox<String>(new String[]{"Guest", "Admin"}); 
                JPanel fp=new JPanel(new GridLayout(0,2,6,6));
                fp.add(new JLabel("Username:")); 
                fp.add(unField);
                fp.add(new JLabel("Password:"));
                fp.add(pwField);
                fp.add(new JLabel("Role:"));     
                fp.add(roleBox);              
                int res=JOptionPane.showConfirmDialog(dlg, fp,"Add New User", JOptionPane.OK_CANCEL_OPTION);
                if(res==JOptionPane.OK_OPTION){
                    String un=unField.getText().trim();
                    String pw=new String(pwField.getPassword());                 
                    if(un.equals("")||pw.equals("")){
                        JOptionPane.showMessageDialog(dlg, "Username and password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }                  
                    String role=(String) roleBox.getSelectedItem();
                    userManager.addUser(new User(un,pw,role));
                    uModel.addRow(new Object[]{un,role});
                    log("User added: "+un);
                }
            }
        });
        remBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                int row=uTable.getSelectedRow();
                if(row<0){
                    JOptionPane.showMessageDialog(dlg,"Select a user first.", "No Selection", JOptionPane.WARNING_MESSAGE);
                    return;
                }    
                String un=(String) uModel.getValueAt(row,0);            
                if(un.equals(currentUser.getUsername())){
                    JOptionPane.showMessageDialog(dlg,"You cannot remove your own account.","Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }              
                if(userManager.removeUser(un)){
                    uModel.removeRow(row);
                    log("User removed: "+un);
                }
            }
        });
        dlg.setVisible(true);
    }
    private void sendNotification(){
        String msg=JOptionPane.showInputDialog(this,"Type your notification message:");
        if(msg==null)
            return;
        if(msg.trim().equals(""))
            return;     
        notificationService.sendNotification(msg.trim());
        log("[Notification sent] "+msg);
        dashboardPanel.refresh();
    }
    private void showLog(String title,ArrayList<String> entries){
        String content;
        if(entries.isEmpty())
            content="No entries found.";
        else
        {
            String combined="";
            for(int i=0;i<entries.size();i++){
                if(i>0)
                    combined=combined+"\n";
                combined=combined+entries.get(i);
            }
            content=combined;
        }      
        JTextArea area=new JTextArea(content);
        area.setEditable(false);
        area.setFont(new Font("Monospaced",Font.PLAIN,12));
        area.setBackground(CARD);
        area.setForeground(new Color(180,220,180));  
        JScrollPane sp=new JScrollPane(area);
        sp.setPreferredSize(new Dimension(500,300));
        JOptionPane.showMessageDialog(this,sp,title,JOptionPane.PLAIN_MESSAGE);
    }

    private void log(String msg)
    {
        SimpleDateFormat sdf=new SimpleDateFormat("HH:mm:ss");
        String time=sdf.format(new Date());
        logArea.append("[" + time + "]  " + msg+ "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private JButton makeBtn(String text,Color bg) {
        JButton btn=new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Times New Roman", Font.BOLD,12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void setupTable(JTable t) {
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setSelectionBackground(BLUE);
        t.setSelectionForeground(Color.WHITE);
        t.setGridColor(new Color(50,70,95));
        t.setRowHeight(28);
        t.setFont(new Font("Times New Roman",Font.PLAIN,14));        
        t.getTableHeader().setBackground(PANEL);
        t.getTableHeader().setForeground(BLUE);
        t.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD,14));
        t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(1,1));
    }
}
