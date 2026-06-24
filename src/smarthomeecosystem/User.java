import java.io.Serializable;
public class User implements Serializable {
    private static final long serialVersionUID=1L;
    private String username;
    private String password;
    private String role;
    User(){
        username="";
        password="";
        role="";
    }
    User(String n,String p,String r){
        username=n;
        password=p;
        role=r;
    }
    void setRole(String r){
        role=r;
    }
    public String getRole(){
        return role;
    }
    public String getUsername(){
        return username;
    }
    public String getPassword(){
    return password;
    }
    public boolean isAdmin(){
        if(role.equals("Admin"))
            return true;
        else
            return false;
    }
    public boolean login(String u,String p){
        if(username.equals(u)&&password.equals(p))
            return true;
        else
            return false;
    }
}
