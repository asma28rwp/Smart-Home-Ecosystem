public class SmartHomeApp { 
    private DeviceManager deviceManager;
    private UserManager userManager;
    private NotificationService notificationService;
    private RoomManager roomManager;
    SmartHomeApp(){
        deviceManager=new DeviceManager();
        userManager=new UserManager();
        notificationService=new NotificationService();
        roomManager=new RoomManager();
        if(deviceManager.getDevices().isEmpty()){
            deviceManager.addDevice(new Light(1,"Living Room Light",true,"Light",80));
            deviceManager.addDevice(new Thermostat(2,"Hall Thermostat",true,"Thermostat",24.5));
            deviceManager.addDevice(new SecuritySensor(3,"Front Door Sensor",false,"SecuritySensor",false));
            deviceManager.addDevice(new SmartLock(4,"Main Door Lock",true,"SmartLock",true));
            deviceManager.addDevice(new Camera(5,"Backyard Camera",true,"Camera",true));
            deviceManager.addDevice(new SmartFan(6,"Bedroom Fan",true,"SmartFan",3,"Normal"));
            deviceManager.addDevice(new SmartTV(7,"Living Room TV",true,"SmartTV",5,30));
        }
    }
    public void start(){
        LoginDialog loginScreen=new LoginDialog(userManager);
        loginScreen.setVisible(true);
        User loggedIn=loginScreen.getLoggedInUser();
        if(loggedIn==null)
            System.exit(0);
        MainWindow mainWin=new MainWindow(deviceManager,userManager,notificationService,roomManager,loggedIn);
        mainWin.setVisible(true);
    }
}