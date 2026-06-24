
public class SecuritySensor extends Device
{
    private static final long serialVersionUID=1L;
    private boolean alertStatus;
    SecuritySensor(){
        super();
        alertStatus=false; 
    }
    SecuritySensor(int id,String n,boolean s,String dt,boolean a){
        super(id,n,s,dt);
        alertStatus=a; 
    }
    public void triggerAlert(){
        alertStatus=true;
    }
    public void resetAlert(){
        alertStatus=false;
    }
    public boolean isAlertActive(){
        return alertStatus;
    }
    @Override
    public String getExtraInfo()
    {
        if(alertStatus==true)
            return "Alert: TRIGGERED";
        else
            return "Alert: Normal";
    }
}
