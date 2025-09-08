import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private Properties properties = new Properties();

    public Config() throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.txt")) {
            if (inputStream == null) {
                throw new IOException("Impossibile trovare config.txt nelle resources!");
            }
            properties.load(inputStream);
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public int getInt(String key) {
        return Integer.parseInt(properties.getProperty(key));
    }
}
