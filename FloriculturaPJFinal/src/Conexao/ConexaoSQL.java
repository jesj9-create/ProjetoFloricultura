package Conexao;

import java.sql.*;

public class ConexaoSQL {
    static Connection conexao = null;
    String user = "root";
    String password = "nicole";
    String database = "Floricultura";
    String url = "jdbc:mysql://localhost:3306/"+database;
    

    public ConexaoSQL () {
        try {
            conexao = DriverManager.getConnection(url, user, password);
            System.out.println("Conexão realizada com sucesso!");
        } catch (SQLException e) {
            System.out.println("Problema na conexão: " + e.getMessage());
        }
    }

    public static Connection getConexao() {
        return conexao;
    }
}