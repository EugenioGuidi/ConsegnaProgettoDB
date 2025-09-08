import java.sql.SQLException;

import data.DAOUtils;
import view.MainView;
public class App {
    public static void main(String[] args) {
        try {
            Config config = new Config();

            String database = config.get("db.name");
            String user = config.get("db.user");
            String password = config.get("db.password");

            var conn = DAOUtils.localMySQLConnection(database, user, password);
            MainView gui = new MainView(conn);
            gui.show();
            gui.getFrame().addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    try {
                        if (conn != null && !conn.isClosed()) {
                            conn.close();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }                
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
