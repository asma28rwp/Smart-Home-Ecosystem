import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class LoginDialog extends JDialog { 
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private UserManager userManager;
    private User loggedInUser;
    private int attempts;
    LoginDialog(UserManager um){
        userManager=um;
        loggedInUser=null;
        attempts=0;
        setTitle("Smart Home - Login");
        setModal(true);
        setSize(440,340);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        JPanel main=new JPanel(new BorderLayout());
        main.setBackground(new Color(20,30,48));
        JLabel header=new JLabel("SMART HOME ECOSYSTEM",SwingConstants.CENTER);
        header.setForeground(new Color(100,200,255));
        header.setFont(new Font("Times New Roman",Font.BOLD,18));
        header.setBorder(BorderFactory.createEmptyBorder(20,10,10,10));
        main.add(header,BorderLayout.NORTH);
        JPanel form=new JPanel(new GridBagLayout());
        form.setBackground(new Color(20,30,48));
        GridBagConstraints gc=new GridBagConstraints();
        gc.insets=new Insets(8,10,8,10);
        gc.fill=GridBagConstraints.HORIZONTAL;
        usernameField=new JTextField(15);
        passwordField=new JPasswordField(15);
        styleField(usernameField);
        styleField(passwordField);
        statusLabel=new JLabel(" ",SwingConstants.CENTER);
        statusLabel.setForeground(new Color(255,80,80));
        statusLabel.setFont(new Font("Times New Roman",Font.ITALIC,12));
        addRow(form,gc,0,"Username:",usernameField);
        addRow(form,gc,1,"Password:",passwordField);
        gc.gridx=0;
        gc.gridy=2;
        gc.gridwidth=2;
        form.add(statusLabel,gc);
        JButton loginBtn=new JButton("Login");
        loginBtn.setBackground(new Color(0,122,204));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Times New Roman",Font.BOLD,14));
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gc.gridy=3;
        form.add(loginBtn,gc);
        main.add(form,BorderLayout.CENTER);
        setContentPane(main);
        loginBtn.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                attemptLogin();
            }
        });
        passwordField.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e) {
                attemptLogin();
            }
        });
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e){
                System.exit(0);
            }
        });
    }
    private void addRow(JPanel p,GridBagConstraints gc,int row,String text,JComponent field){
        gc.gridwidth=1;
        gc.gridx=0;
        gc.gridy=row;
        JLabel lbl=new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Times New Roman",Font.PLAIN,13));
        p.add(lbl,gc);
        gc.gridx=1;
        p.add(field,gc);
    }
    private void styleField(JTextField f){
        f.setBackground(new Color(40,55,75));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80,120,160)),
            BorderFactory.createEmptyBorder(4,8,4,8)));
    }
    private void attemptLogin(){
        String u=usernameField.getText().trim();
        String p=new String(passwordField.getPassword());
        User user=userManager.login(u,p);
        if(user!=null){
            loggedInUser=user;
            dispose();
        }
        else
        {
            attempts++;
            int remaining=3-attempts;
            if(remaining<=0){
                JOptionPane.showMessageDialog(this,"Too many wrong attempts. Closing.","Locked",JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            statusLabel.setText("Wrong credentials! Attempts left: "+remaining);
            passwordField.setText("");
        }
    }
    public User getLoggedInUser(){
        return loggedInUser;
    }
}
