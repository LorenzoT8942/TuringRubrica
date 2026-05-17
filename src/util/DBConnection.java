package util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class DBConnection {

    private static final String FILE_CONFIG = "credenziali_database.properties";
    private static final Properties props = new Properties();

    // blocco static: eseguito UNA volta sola, al primo uso della classe
    static {
        loadConfig();
    }

    private static void loadConfig() {
        // 1. provo a caricarlo dal filesystem (root del progetto)
        Path path = Path.of(FILE_CONFIG);
        if (Files.exists(path)) {
            try (InputStream is = Files.newInputStream(path)) {
                props.load(is);
                return;
            } catch (IOException e) {
                throw new RuntimeException("Impossibile leggere " + FILE_CONFIG, e);
            }
        }

        // 2. fallback: cerca nel classpath
        try (InputStream is = DBConnection.class
                .getClassLoader().getResourceAsStream(FILE_CONFIG)) {
            if (is == null) {
                throw new RuntimeException(
                        "File " + FILE_CONFIG + " non trovato né nel filesystem né nel classpath.");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile leggere " + FILE_CONFIG, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url      = requested("db.url");
        String user     = requested("db.user");
        String password = requested("db.password");

        // costruisce l'URL con i parametri opzionali, se presenti
        String separator = url.contains("?") ? "&" : "?";

        return DriverManager.getConnection(url, user, password);
    }

    /** Legge una proprietà obbligatoria; errore esplicito se manca. */
    private static String requested(String chiave) {
        String valore = props.getProperty(chiave);
        if (valore == null || valore.isBlank()) {
            throw new RuntimeException(
                    "Proprietà '" + chiave + "' mancante in " + FILE_CONFIG);
        }
        return valore;
    }
}
