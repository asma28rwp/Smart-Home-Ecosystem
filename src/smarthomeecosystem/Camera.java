public class Camera extends Device
{
    private static final long serialVersionUID=1L;
    private boolean recordingStatus;
    Camera(){
        super();
        recordingStatus=false;
    }
    Camera(int id,String n,boolean s,String dt,boolean r){
        super(id,n,s,dt);
        recordingStatus=r;
    }
    public void startRecording(){
        recordingStatus=true;
    }
    public void stopRecording(){
        recordingStatus=false;
    }
    public boolean isRecording(){ 
        return recordingStatus; 
    }
    @Override
    public String getExtraInfo()
    {
        if(recordingStatus)
            return "Recording: ON"; 
        else
            return "Recording: OFF";
    }
}
