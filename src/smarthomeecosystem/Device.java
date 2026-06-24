import java.io.Serializable;
public abstract class Device implements Serializable
{
    private static final long serialVersionUID=1L;
    protected int deviceID;
    protected String deviceName;
    protected boolean status;
    protected String deviceType;
    Device(){
        deviceID=0;
        deviceName="";
        status=false;
        deviceType="";
    }
    Device(int id,String n,boolean s,String dt){
        deviceID=id;
        deviceName=n;
        status=s;
        deviceType=dt;
    }
    int getDeviceID(){
        return deviceID;
    }
    String getDeviceName(){
        return deviceName;
    }
    boolean getStatus(){
        return status;
    }
    String getDeviceType(){
        return deviceType;
    }
    public void turnON(){
        status=true;
    }
    public void turnOFF(){
        status=false;
    }
    public String[] toTableRow()
    {
        String s;
        if(status==true)
            s="ON";
        else
            s="OFF";
        
        String[] row={String.valueOf(deviceID),deviceName,deviceType,s,getExtraInfo()};
        return row;
    }
    public abstract String getExtraInfo();
}
