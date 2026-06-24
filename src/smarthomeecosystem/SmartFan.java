
public class SmartFan extends Device
{
    private static final long serialVersionUID=1L;
    private int speed;
    private String mode;
    SmartFan(){
        super();
        speed=1;
        mode="";
    }
    SmartFan(int id,String n,boolean s,String dt,int sp,String m){
        super(id,n,s,dt);
        if(sp<1)
            sp=1;
        if(sp>5)
            sp=5;
        speed=sp;
        mode=m;
    }
    void setSpeed(int sp){
        if(sp<1)
        {
            System.out.println("Speed too low. Minimum speed is 1.");
            speed=1;
        }
        else if(sp>5)
        {
            System.out.println("Speed too high. Maximum speed is 5.");
            speed=5;
        }
        else
        {
            speed=sp;
            System.out.println(deviceName+" speed set to "+speed);
        }
    }
    void setMode(String m){
        if(m.equalsIgnoreCase("Normal")||m.equalsIgnoreCase("Sleep")||m.equalsIgnoreCase("Turbo"))
        {
            mode=m;
            System.out.println(deviceName+" mode set to "+mode);
        }
        else
        {
            System.out.println("Invalid mode. Use Normal, Sleep or Turbo. Keeping current mode: "+mode);
        }
    }
    int getSpeed(){ 
        return speed; 
    }
    String getMode(){ 
        return mode; 
    }
    @Override
    public String getExtraInfo()
    {
        return "Speed: " +speed+"/5 | Mode: "+mode;
    }
}
