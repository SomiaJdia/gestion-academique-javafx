package org.example.gestionacademiqueavance.examen.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection {
    private static DataBaseConnection Instance;
    private Connection conn=null;
    private final String url="jdbc:postgresql://localhost:5432/GestionAcadimique";
    private final String user="postgres";
    private final String password="12345";
    private DataBaseConnection(){
        try{
            conn= DriverManager.getConnection(url,user,password);
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public  static DataBaseConnection getInstance(){
        if(Instance==null){
            Instance=new DataBaseConnection();
        }
        return Instance;
    }
    public  Connection getConnection(){
        return conn;
    }
public void closeConnection(){
        try{
        if(conn != null){
            conn.close();
            System.out.println("Connection closed");
        }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
}

}
