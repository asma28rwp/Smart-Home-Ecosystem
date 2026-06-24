import javax.swing.SwingUtilities;
public class SmartHomeEcosystem_GUI {
    public static void main(String[] args){
        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                SmartHomeApp app=new SmartHomeApp();
                app.start();
            }
        });
    }
}
