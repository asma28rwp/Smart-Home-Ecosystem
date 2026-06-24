import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
public class NotificationService { 
    private ArrayList<String> notificationLog;
    private ArrayList<String> alertLog;
    private static final String NOTIF_FILE="notifications.dat";
    private static final String ALERT_FILE="alerts.dat";
    NotificationService(){
        notificationLog=new ArrayList<String>();
        alertLog=new ArrayList<String>();
        loadFromFiles();
    }
    public void sendNotification(String msg){
        String entry=getTime()+"  "+msg;
        notificationLog.add(entry);
        appendToFile(NOTIF_FILE,notificationLog);
    }
    public void sendAlert(String msg){
        String entry=getTime()+"  [ALERT]  "+msg;
        alertLog.add(entry);
        appendToFile(ALERT_FILE,alertLog);
    }
    public ArrayList<String> getNotificationLog(){
        return notificationLog;
    }
    public ArrayList<String> getAlertLog(){
        return alertLog;
    }
    private String getTime(){
        SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date());
    }
    private void appendToFile(String filename,ArrayList<String> log){
        try
        {
            FileOutputStream fos=new FileOutputStream(filename);
            ObjectOutputStream oos=new ObjectOutputStream(fos);
            oos.writeInt(log.size());
            for(int i=0;i<log.size();i++){
                oos.writeObject(log.get(i));
            }
            oos.close();
            fos.close();
        }
        catch(IOException e){
            System.out.println("Could not write to "+filename+": "+e.getMessage());
        }
    }
    private void loadFromFiles(){
        readLog(NOTIF_FILE,notificationLog);
        readLog(ALERT_FILE,alertLog);
    }
    private void readLog(String filename,ArrayList<String> log){
        File f=new File(filename);
        if(f.exists()==false)
            return;
        try
        {
            FileInputStream fis=new FileInputStream(filename);
            ObjectInputStream ois=new ObjectInputStream(fis);
            int count=ois.readInt();
            for(int i=0;i<count;i++){
                String entry=(String)ois.readObject();
                log.add(entry);
            }
            ois.close();
            fis.close();
        }
        catch(ClassNotFoundException e1)
        {
            System.out.println("Error reading log: "+e1.getMessage());
        }
        catch(IOException e)
        {
            System.out.println("Could not read "+filename);
        }
    }
}