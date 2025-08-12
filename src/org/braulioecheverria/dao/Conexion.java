package org.braulioecheverria.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static Conexion instancia;
    private Connection conexion;
    
    private static final String URL ="jdbc:mysql://localhost:3306/db_san_judas?useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    
    private Conexion(){
        try{
            Class.forName("com.mysql.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexión exitosa a la db.");
        }catch(ClassNotFoundException e){
            System.out.println("Driver No encontrado");
        }catch(SQLException e){
            System.out.println("Error al conectarse a la db " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static Conexion getInstance(){
        if(instancia == null){
            instancia = new Conexion();
        }
        return instancia;
    }
    
    public Connection getConexion(){
        if(conexion == null){
            System.err.println("Error: Verifica la configuración de conexión");
        }
        return conexion;
    }
}
