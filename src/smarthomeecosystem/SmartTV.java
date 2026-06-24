
public class SmartTV extends Device 
{
    private static final long serialVersionUID=1L;
    private int channel;
    private int volume;
    SmartTV(){
        super();
        channel=0;
        volume=0;
    }
    SmartTV(int id,String n,boolean s,String dt,int ch,int v){
        super(id,n,s,dt);
        channel=ch;
        if(v<0)
            v=0;
        if(v>100)
            v=100;
        volume=v;
    }
    public void changeChannel(int ch){
        if(status==false){
            System.out.println(deviceName+" is OFF.Turn it ON first.");
            return;
        }
        if(ch<1){
            System.out.println("Invalid channel.Minimum channel is 1");
            channel=1;
        }
        else if(ch>999){
            System.out.println("Invalid channel.Maximum channel is 100");
            channel=999;
        }
        else{
        channel=ch;
        System.out.println(deviceName+" channel changed to "+channel);
        }
    }
    public void setVolume(int v){
        if (status==false){
            System.out.println(deviceName+" is OFF.Turn it ON first.");
            return;
        }
        if(v<0){
            System.out.println("Volume too low. Setting to 0");
            volume=0;
        }
        else if(v>100){
            System.out.println("Volume too high. Setting to 100");
            volume=100;
        }     
        else{
        volume=v;
        System.out.println(deviceName+" volume set to "+volume);
        }
    }
    public int getChannel(){ 
        return channel; 
    }
    public int getVolume(){ 
        return volume; 
    }
    @Override
    public String getExtraInfo()
    {
        if(status)
            return "Ch: "+channel+" | Vol: "+volume;
        else
            return "N/A";
    }
}
