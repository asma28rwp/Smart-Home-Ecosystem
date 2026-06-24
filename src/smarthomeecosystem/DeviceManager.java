import java.util.*;
import java.io.*;
public class DeviceManager {  
    private ArrayList<Device> devices;
    private static final String FILE="devices.dat";
    DeviceManager(){
        devices=new ArrayList<Device>();
        loadFromFile();
    }
    public void addDevice(Device d){
        devices.add(d);
        saveToFile();
    }
    public boolean removeDevice(int id){
           for(int i=0;i<devices.size();i++){
            if(devices.get(i).getDeviceID()==id){
                devices.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }
    public Device findDevice(int id){
        for(int i=0;i<devices.size();i++){
            if(devices.get(i).getDeviceID()==id)
                return devices.get(i);
        }
        return null;
    }
    public Device findDeviceByName(String name){
        for(int i=0;i<devices.size();i++){
            if(devices.get(i).getDeviceName().equalsIgnoreCase(name))
                return devices.get(i);
        }
        return null;
    }
    public ArrayList<Device> getDevices(){
        return devices;
    }
    public int getOnCount(){
        int count=0;
        for(int i=0;i<devices.size();i++){
            if(devices.get(i).getStatus()==true)
                count++;
        }
        return count;
    }
    public int getOffCount(){
        int count=0;
        for(int i=0;i<devices.size();i++){
            if(devices.get(i).getStatus()==false)
                count++;
        }
        return count;
    }
    public void saveToFile(){
        try
        {
            FileOutputStream fos=new FileOutputStream(FILE);
            ObjectOutputStream oos=new ObjectOutputStream(fos);
            oos.writeInt(devices.size());
            for(int i=0;i<devices.size();i++){
                oos.writeObject(devices.get(i));
            }
            oos.close();
            fos.close();
            System.out.println("Devices saved successfully.");
        }
        catch(IOException e)
        {
            System.out.println("Error saving devices: "+e.getMessage());
        }
    }
    public void loadFromFile(){
        File f=new File(FILE);
        if(f.exists()==false)
            return;
        try
        {
            FileInputStream fis=new FileInputStream(FILE);
            ObjectInputStream ois=new ObjectInputStream(fis);
            int count=ois.readInt();
            for(int i=0;i<count;i++){
                Device d=(Device)ois.readObject();
                devices.add(d);
            }  
            ois.close();
            fis.close();
        }
        catch(IOException e)
        {
            System.out.println("Error loading devices: "+e.getMessage());
        }
        catch(ClassNotFoundException e)
        {
            System.out.println("Device class not found: "+e.getMessage());
        }
    }
}