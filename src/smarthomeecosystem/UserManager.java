import java.util.*;
import java.io.*;
public class UserManager {
    private ArrayList<User> list;
    private static final String FILE="users.dat";
    public UserManager(){
        list=new ArrayList<User>();
        boolean loaded=loadFromFile();
        if(loaded==false)
        {
            User u1=new User("sara","1234","Admin");
            User u2=new User("ali","0000","Guest");
            list.add(u1);
            list.add(u2);
        }
    }
    public void addUser(User u){
        list.add(u);
        saveToFile();
    }
    public boolean removeUser(String username){
        for(int i=0;i<list.size();i++){
            if(list.get(i).getUsername().equals(username))
            {
                list.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }
    public User login(String username,String password){
        for(int i=0;i<list.size();i++){
            User u=list.get(i);
            if(u.login(username,password))
                return u;
        }
        return null;
    }
    public ArrayList<User> getUsers(){
        return list;
    }
    public void saveToFile(){
        try
        {
            FileOutputStream fos=new FileOutputStream(FILE);
            ObjectOutputStream oos=new ObjectOutputStream(fos);
            oos.writeInt(list.size());
            for(int i=0;i<list.size();i++){
                oos.writeObject(list.get(i));
            }
            oos.close();
            fos.close();
            System.out.println("Users saved successfully.");
        }
        catch(IOException e)
        {
            System.out.println("Error saving users: " +e.getMessage());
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
                User u=(User)ois.readObject();
                list.add(u);
            }
            ois.close();
            fis.close();
        }
        catch(IOException e)
        {
            System.out.println("Error loading users: "+e.getMessage());
            return false;
        }
        catch(ClassNotFoundException e)
        {
            System.out.println("User class not found: "+e.getMessage());
            return false;
        }
        if(list.isEmpty())
            return false;
        else
            return true;
    }
}
