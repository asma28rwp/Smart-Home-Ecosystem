
public class Light extends Device
{
    private static final long serialVersionUID=1L;
    private int brightnessLevel;
    Light(){
        super();
        brightnessLevel=0;
    }
    Light(int id,String n,boolean s,String dt,int b){
        super(id,n,s,dt);
        brightnessLevel=b;
    }
    void setBrightnessLevel(int level){
        if(level<0)
            level=0;
        if(level>100)
            level=100;
        brightnessLevel=level;
    }
    int getBrightnessLevel(){
        return brightnessLevel;
    }
    @Override
    public String getExtraInfo()
    {
        return "Brightness: "+brightnessLevel+"%";
    }
}
