
public class SmartLock extends Device
{
    private static final long serialVersionUID=1L;
    private boolean locked;
    SmartLock(){
        super();
        locked=false;
    }
    SmartLock(int id,String n,boolean s,String dt,boolean l){
        super(id,n,s,dt);
        locked=l;
    }
    public void lockDoor(){
        locked=true;
    }
    public void unlockDoor(){
        locked=false;
    }
    
    public boolean isLocked(){
        return locked;
    }
    @Override
    public String getExtraInfo()
    {
        if(locked)
            return "LOCKED";
        else
            return "UNLOCKED";
    }
}
