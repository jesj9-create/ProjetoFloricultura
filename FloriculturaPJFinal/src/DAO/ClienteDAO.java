package DAO;

import Conexao.ConexaoSQL;
import Modelos.Cliente;

import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;
        
public class ClienteDAO {
    
    Connection conexao;

    public ClienteDAO(){
        conexao = new ConexaoSQL().getConexao();        
    }
    public void cadastroSistema(Cliente c){
        
        if (conexao == null) {
        JOptionPane.showMessageDialog(null,
                "Não foi possível conectar ao banco.");
        return;
        }
        
        try{  
            String sql = "insert into Pessoa (nome, cpf, email, telefone, senha) values ( ?, ?, ?, ?, ?)";
            PreparedStatement ps = conexao.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        
            ps.setString(1, c.getNome());
            ps.setString(2, c.getCpf());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefone());
            ps.setString(5, c.getSenha());
        
            ps.executeUpdate();
            
            ResultSet resultado = ps.getGeneratedKeys();

            resultado.next();
            Integer idCliente = resultado.getInt(1);

            resultado.close();
            ps.close();
                
            String sqlCliente = "INSERT INTO Cliente (idCliente) VALUES (?)";

            PreparedStatement psCliente = conexao.prepareStatement(sqlCliente);

            psCliente.setInt(1, idCliente);
            psCliente.executeUpdate();

            psCliente.close();

            JOptionPane.showMessageDialog(null, "Cadastro realizado com sucesso!");
        
        }catch(Exception e){
            JOptionPane.showMessageDialog(null, "Erro no cadastro."+e);
        }
    }
    
    public boolean verificarLogin(String email, String senha) {
        try {
            String sql = "SELECT * FROM Pessoa INNER JOIN Cliente ON Pessoa.idPessoa = Cliente.idCliente WHERE email = ? AND senha = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, senha);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            return false;
        }
    }
    
        public Cliente consultarCliente(String email) {
        Cliente cliente = null;

        try {
            String sql = "SELECT * FROM Pessoa "
                       + "INNER JOIN Cliente ON Pessoa.idPessoa = Cliente.idCliente "
                       + "WHERE Pessoa.email = ?";

            PreparedStatement ps = conexao.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                cliente = new Cliente(
                    rs.getInt("idPessoa"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    rs.getString("email"),
                    rs.getString("telefone"),
                    rs.getString("senha")
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao consultar cliente: " + e);
        }

        return cliente;
    }
    
}