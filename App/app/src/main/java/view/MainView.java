package view;

import java.sql.Connection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class MainView {

    private JFrame frame;

    public MainView(final Connection conn) {
        frame = new JFrame("STUDIO PERSONAL TRAINING");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton accediButton = new JButton("Accedi");
        JButton registratiButton = new JButton("Registrati");

        accediButton.setAlignmentX(JButton.CENTER_ALIGNMENT);
        registratiButton.setAlignmentX(JButton.CENTER_ALIGNMENT);

        panel.add(accediButton);
        panel.add(registratiButton);

        registratiButton.addActionListener(e -> {
            RegistrationGUI registrazione = new RegistrationGUI(conn, frame);
            registrazione.show(frame);
            frame.setVisible(true);
        });

        accediButton.addActionListener(e -> {
            AccessGUI accesso = new AccessGUI(conn, frame);
            accesso.show(frame);
            frame.setVisible(true);
        });

        frame.add(panel);
    }
    
    public void show() {
        frame.setSize(400, 200);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public JFrame getFrame() {
        return frame;
    }

}
