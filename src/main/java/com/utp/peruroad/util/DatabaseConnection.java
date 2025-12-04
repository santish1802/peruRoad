package com.utp.peruroad.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase de utilidad para establecer y gestionar la conexión a la base de datos MySQL.
 * * NOTA: En un proyecto grande de Java EE, se recomienda usar JNDI y un Pool 
 * de Conexiones de Tomcat, pero esta clase cumple con el requisito de ser 
 * simple y centralizada (JDBC Estándar).
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    
    // Configuración de la Base de Datos (tomada de tu spring.datasource.*)
    private static final String JDBC_URL = 
        "jdbc:mysql://localhost:3306/peruroad_optimizado?useSSL=false&serverTimezone=UTC";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "";

    /**
     * Obtiene una nueva conexión a la base de datos.
     * @return Objeto Connection.
     * @throws SQLException si ocurre un error de conexión o el driver no se encuentra.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Cargar el Driver de MySQL (necesario en entornos tradicionales)
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establecer la conexión
            return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
        } catch (ClassNotFoundException e) {
            // Esto sucede si el conector de MySQL no está en el classpath (ej: no está en el pom.xml)
            LOGGER.log(Level.SEVERE, "Driver de MySQL no encontrado. Asegúrate de que mysql-connector-java esté en tu pom.xml.", e);
            throw new SQLException("Error: Driver de la base de datos no encontrado.", e);
        }
    }
    
    /**
     * Cierra de forma segura una conexión.
     * @param conn La conexión a cerrar.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error al cerrar la conexión a la BD.", e);
            }
        }
    }
}