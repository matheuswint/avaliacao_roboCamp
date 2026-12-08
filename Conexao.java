
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    private static final String URL =
            System.getenv().getOrDefault(
                    "ROBO_DB_URL",
                    "jdbc:mysql://localhost:3306/robocamp?useSSL=false&serverTimezone=UTC"
            );

    private static final String USUARIO =
            System.getenv().getOrDefault("ROBO_DB_USER", "root");

    private static final String SENHA =
            System.getenv().getOrDefault("ROBO_DB_PASSWORD", "");

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
