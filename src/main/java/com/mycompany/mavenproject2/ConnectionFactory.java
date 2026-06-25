package com.mycompany.mavenproject2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexão com o banco PostgreSQL.
 * Ajuste URL, USER e PASSWORD conforme seu ambiente.
 *
 * Quando o banco ainda não existe / não está configurado, o restante do
 * jogo continua funcionando normalmente através do fallback em memória
 * (veja DatabaseInitializer e JogadorDAO).
 */
public class ConnectionFactory {

    private static final String URL = "jdbc:postgresql://localhost:5432/highwizzard";
    private static final String USER = "postgres";
    private static final String PASS = "postgres";

    private ConnectionFactory() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
