import java.util.*;
import java.io.*;
public class RoomManager {
    private ArrayList<Room> rooms;
    private static final String FILE="rooms.dat";
    RoomManager(){
        rooms=new ArrayList<Room>();
        boolean loaded=loadFromFile();
        if(loaded==false){
            Room r1=new Room("Living Room");
            Room r2=new Room("Bedroom");
            Room r3=new Room("Kitchen");
            rooms.add(r1);
            rooms.add(r2);
            rooms.add(r3);
        }
    }
    public void addRoom(Room r){
        rooms.add(r);
        saveToFile();
    }
    public boolean removeRoom(String name){
        for(int i=0;i<rooms.size();i++){
            if(rooms.get(i).getRoomName().equalsIgnoreCase(name)){
                rooms.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }
    public Room findRoom(String name){
        for(int i=0;i<rooms.size();i++){
            if(rooms.get(i).getRoomName().equalsIgnoreCase(name))
                return rooms.get(i);
        }
        return null;
    }
    public ArrayList<Room> getRooms(){
        return rooms;
    }
    public String getRoomOfDevice(int deviceID){
        for(int i=0;i<rooms.size();i++){
            if(rooms.get(i).hasDevice(deviceID))
                return rooms.get(i).getRoomName();
        }
        return "Unassigned";
    }
    public void saveToFile(){
        try
        {
            FileOutputStream fos=new FileOutputStream(FILE);
            ObjectOutputStream oos=new ObjectOutputStream(fos);
            oos.writeInt(rooms.size());
            for(int i=0;i<rooms.size();i++){
                oos.writeObject(rooms.get(i));
            } 
            oos.close();
            fos.close();
            System.out.println("Rooms saved successfully.");
        }
        catch(IOException e)
        {
            System.out.println("Could not save rooms: "+e.getMessage());
        }
    }
    public boolean loadFromFile(){
        File f=new File(FILE);
        if(f.exists()==false)
            return false;
        try
        {
            FileInputStream fis=new FileInputStream(FILE);
            ObjectInputStream ois=new ObjectInputStream(fis);
            int count=ois.readInt();
            for(int i=0;i<count;i++){
                Room r=(Room)ois.readObject();
                rooms.add(r);
            }
            ois.close();
            fis.close();
        }
        catch(IOException e)
        {
            System.out.println("Error loading rooms: "+e.getMessage());
            return false;
        }
        catch(ClassNotFoundException e)
        {
            System.out.println("Room class not found: "+e.getMessage());
            return false;
        }
        if(rooms.isEmpty())
            return false;
        return true;
    }
}
