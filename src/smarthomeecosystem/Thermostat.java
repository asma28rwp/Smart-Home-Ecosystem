
public class Thermostat extends Device
{
    private static final long serialVersionUID=1L;
    private double temperature;
    Thermostat(){
        super();
        temperature=0.0;
    }
    Thermostat(int id,String n,boolean s,String dt,double t){
        super(id,n,s,dt);
        temperature=t;
    }
    void setThermostat(double t){
        temperature=t;
    }
    double getThermostat(){
        return temperature;
    }
    @Override
    public String getExtraInfo()
    {
        return "Temp: "+temperature+" C";
    }
}
