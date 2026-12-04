package DAO;

import Conexao.ConexaoSQL;
import Modelos.Funcionario;

import java.sql.*;
import javax.swing.JOptionPane;

public class FuncionarioDAO {
    Connection conexao;

    public FuncionarioDAO() {
        conexao = new ConexaoSQL().getConexao();
    }

    public void cadastroSistema(Funcionario f, boolean funcionarioLogado) {

        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem cadastrar outros funcionários.");
            return;
        }

        if (f == null) {
            JOptionPane.showMessageDialog(null, "Dados do funcionário inválidos.");
            return;
        }

        try {
            String sql = "INSERT INTO Pessoa (nome, cpf, email, telefone, senha) VALUES ( ?, ?, ?, ?, ?)";

            PreparedStatement ps = conexao.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, f.getNome());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getTelefone());
            ps.setString(5, f.getSenha());

            ps.executeUpdate();
            
            ResultSet resultado = ps.getGeneratedKeys();

            resultado.next();
            Integer idFuncionario = resultado.getInt(1);

            resultado.close();
            ps.close();
            
            String sqlFuncionario = "INSERT INTO Funcionario (idFuncionario, salario, funcao) VALUES (?, ?, ?)";
            PreparedStatement psFuncionario = conexao.prepareStatement (sqlFuncionario);
            
            psFuncionario.setInt (1, idFuncionario);
            psFuncionario.setFloat (2, f.getSalario());
            psFuncionario.setString (3, f.getFuncao());
            
            psFuncionario.executeUpdate();

            psFuncionario.close();

            JOptionPane.showMessageDialog(null,"Funcionário cadastrado com sucesso!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro no cadastro: " + e.getMessage());
        }
    }
    
    public void excluirFuncionario(Integer idFuncionario) {

        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
        return;
        }

        try {
            String sql = "DELETE FROM Funcionario WHERE idFuncionario = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setInt(1, idFuncionario);
            int resultado = ps.executeUpdate();
            
            String sqlPessoa = "DELETE FROM Pessoa WHERE idPessoa = ? ";
            PreparedStatement psPessoa = conexao.prepareStatement(sqlPessoa);
            
            psPessoa.setInt(1, idFuncionario);
            resultado = psPessoa.executeUpdate();
            psPessoa.close();

            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, "Funcionário excluído com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null,"Funcionário não encontrado.");
            }
            ps.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao excluir funcionário: " + e.getMessage());
        }
    }
    
    public boolean verificarLogin(String email, String senha) {
        try {
            String sql = "SELECT * FROM Pessoa INNER JOIN Funcionario ON Pessoa.idPessoa = Funcionario.idFuncionario WHERE email = ? AND senha = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, senha);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            return false;
        }
    }
    
    public void atualizarDados (Integer idFuncionario, String opcaoDado, String novoDado, boolean funcionarioLogado) {
        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem atualizar dados de outros funcionários.");
            return;
        }

        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }

        try {
            
            if (opcaoDado.equals("Email")) {
                String sql = "UPDATE Pessoa SET email = ? WHERE idPessoa = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);

                ps.setString(1, novoDado);
                ps.setInt(2, idFuncionario);

                int resultado = ps.executeUpdate();
                ps.close();
                
                if (resultado > 0) {
                    JOptionPane.showMessageDialog(null, "Email alterado com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Funcionário não encontrado.");
                }
                
            } else if (opcaoDado.equals("Telefone")) {
                String sql = "UPDATE Pessoa SET telefone = ? WHERE idPessoa = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);

                ps.setString(1, novoDado);
                ps.setInt(2, idFuncionario);

                int resultado = ps.executeUpdate();
                ps.close();
                
                if (resultado > 0) {
                    JOptionPane.showMessageDialog(null, "Telefone alterado com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Funcionário não encontrado.");
                }
                
            } else if (opcaoDado.equals ("Função")) {
                String sql = "UPDATE Funcionario SET funcao = ? WHERE idFuncionario = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);

                ps.setString(1, novoDado);
                ps.setInt(2, idFuncionario);

                int resultado = ps.executeUpdate();
                ps.close();
                
                if (resultado > 0) {
                    JOptionPane.showMessageDialog(null, "Função alterado com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Funcionário não encontrado.");
                }
                
            } else if (opcaoDado.equals ("Salário")) {
                String sql = "UPDATE Funcionario SET salario = ? WHERE idFuncionario = ?";
                PreparedStatement ps = conexao.prepareStatement(sql);

                ps.setFloat(1, Float.parseFloat(novoDado.replace(",", ".")));
                ps.setInt(2, idFuncionario);

                int resultado = ps.executeUpdate();
                ps.close();
                
                if (resultado > 0) {
                    JOptionPane.showMessageDialog(null, "Salário alterado com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(null, "Funcionário não encontrado.");
                }
                
            } else {
                JOptionPane.showMessageDialog (null, "Não há opção correspondente");
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar preço: " +e.getMessage());
        }
    }
} 

