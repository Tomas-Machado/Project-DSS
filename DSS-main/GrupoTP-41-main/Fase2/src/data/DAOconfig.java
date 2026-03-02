package data;

public class DAOconfig {

    static final String USERNAME = "root";
    static final String PASSWORD = "root";

    static final String DATABASE = "Simulacao";
    static final int PORT = 3311;

    static final String DRIVER = "jdbc:mariadb";

    static final String URL =
            DRIVER + "://localhost:" + PORT + "/" + DATABASE + "?useSSL=false";
}
