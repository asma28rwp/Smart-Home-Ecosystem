import java.io.Serializable;
import java.util.*;
public class Room implements Serializable { 
    private static final long serialVersionUID=1L;
    private String roomName;
    private ArrayList<Integer> deviceIDs;
    Room(){
        roomName="";
        deviceIDs=new ArrayList<Integer>();
    }
    Room(String name){
        roomName=name;
        deviceIDs=new ArrayList<Integer>();
    }
    public String getRoomName(){
        return roomName;
    }
    public void addDevice(int id){
        if(!deviceIDs.contains(id))
            deviceIDs.add(id);
    }
    public void removeDevice(int id){
            deviceIDs.remove(Integer.valueOf(id));
    }
    public ArrayList<Integer> getDeviceIDs(){
        return deviceIDs;
    }
    public boolean hasDevice(int id){
        return deviceIDs.contains(id);
    }
}
