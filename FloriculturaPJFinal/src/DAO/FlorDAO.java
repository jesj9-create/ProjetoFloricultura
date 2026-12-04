package DAO;

import Conexao.ConexaoSQL;
import Modelos.Produto;
import Modelos.Flor;
import Modelos.Funcionario;

import java.sql.Connection;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
    
public class FlorDAO {
    private Connection conexao;
    
    public FlorDAO() {
        conexao = new ConexaoSQL().getConexao();
    }
    
    public void cadastroFlor(Flor flor, boolean funcionarioLogado) {
        if (!funcionarioLogado) {JOptionPane.showMessageDialog(null,
            "Apenas funcionários podem cadastrar flores.");
            return;
        }
        
        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }
        
        try {
            String sqlProduto = "INSERT INTO Produto (estoque, nome, preco) VALUES (?, ?, ?)";
            PreparedStatement psProduto = conexao.prepareStatement(sqlProduto, PreparedStatement.RETURN_GENERATED_KEYS);
                
            psProduto.setInt(1, flor.getEstoque());
            psProduto.setString(2, flor.getNome());
            psProduto.setFloat(3, flor.getPreco());
                
            psProduto.executeUpdate();
                
            ResultSet resultado = psProduto.getGeneratedKeys();

            resultado.next();
            Integer idFlor = resultado.getInt(1);

            resultado.close();
            psProduto.close();
                
            String sqlFlor = "INSERT INTO Flor (idFlor, especie, significado, cuidado) VALUES (?, ?, ?, ?)";
            PreparedStatement psFlor = conexao.prepareStatement(sqlFlor);
                
            psFlor.setInt (1, idFlor);
            psFlor.setString(2, flor.getEspecie());
            psFlor.setString(3, flor.getSignificado());
            psFlor.setString(4, flor.getCuidado());
                
            psFlor.executeUpdate();
                
            psFlor.close();
                
            JOptionPane.showMessageDialog(null, "Flor cadastrada com sucesso!");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro no cadastro da flor: " + e.getMessage());
        }
    }
    
    public void excluirProduto(Integer idFlor, boolean funcionarioLogado) {
        
        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem excluir flores.");
            return;
        }
        
        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }
        
        try {
            conexao.setAutoCommit(false);
            
            String sqlFlor = "DELETE FROM Flor WHERE idFlor = ?";
            PreparedStatement psFlor = conexao.prepareStatement(sqlFlor);
            
            psFlor.setInt(1, idFlor);
            psFlor.executeUpdate();
            psFlor.close();
            
            String sqlProduto = "DELETE FROM Produto WHERE idProduto = ? ";
            PreparedStatement psProduto = conexao.prepareStatement(sqlProduto);
            
            psProduto.setInt(1, idFlor);
            int resultado = psProduto.executeUpdate();
            psProduto.close();
            
            conexao.commit();
            
            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, "Flor excluída com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Flor não encontrada.");
            }
        } catch (SQLException e) {
            try {
                conexao.rollback();
            } catch (SQLException erro) {
                JOptionPane.showMessageDialog(null, erro.getMessage());
            }
            
        JOptionPane.showMessageDialog(null, "Não foi possível excluir a flor. Ela pode estar registrada em um pedido. " + e.getMessage());
        } finally {
            try {
                conexao.setAutoCommit(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
    }
    
    public void atualizarPreco(Integer idFlor, float novoPreco, boolean funcionarioLogado) {
        
        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem atualizar preços.");
            return;
        }

        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }

        try {
            String sql = "UPDATE Produto INNER JOIN Flor ON Produto.idProduto = Flor.idFlor SET preco = ? WHERE idFlor = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setFloat(1, novoPreco);
            ps.setInt(2, idFlor);

            int resultado = ps.executeUpdate();
            ps.close();

            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, "Preço atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Flor não encontrada.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar preço: " +e.getMessage());
        }
    }
    
    public void atualizarEstoque (Integer idFlor, int novoEstoque, boolean funcionarioLogado) {
        
        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem atualizar o estoque de flores.");
            return;
        }
        
        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }
        
        try {
            String sql = "UPDATE Produto INNER JOIN Flor ON Produto.idProduto = Flor.idFlor SET estoque = ? WHERE idFlor = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setFloat(1, novoEstoque);
            ps.setInt(2, idFlor);

            int resultado = ps.executeUpdate();
            ps.close();

            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, "Estoque atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Flor não encontrada.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar estoque: " +e.getMessage());
        }
    }
    
    public void exibirFlores() {
        try {
            
            if (conexao == null) {
                JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
                return;
            }
            
            String sql = "SELECT p.idProduto, p.nome, p.preco, p.estoque, f.especie FROM Produto p INNER JOIN Flor f ON p.idProduto = f.idFlor ";
            PreparedStatement ps = conexao.prepareStatement (sql);
            
            ResultSet rs = ps.executeQuery();
            
            String texto = "";
            
            while (rs.next()) {
                texto = texto + ("\nID da flor: " + rs.getInt("idProduto") + "\nNome: " + rs.getString("nome")+ "\nEspécie: "+rs.getString ("especie")+"\nPreço: " + rs.getFloat("preco")+ "\nEstoque: "+rs.getInt("estoque") + "\n--------------------------\n");
            }
            
            JTextArea area = new JTextArea(
                "FLORES DISPONÍVEIS PARA A MONTAGEM DE BUQUÊ:\n" + texto
            );
            
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);

        JScrollPane rolagem = new JScrollPane(area);

        rolagem.setPreferredSize(new java.awt.Dimension(350, 400));

        JOptionPane.showMessageDialog(
                null,
                rolagem,
                "Flores disponíveis",
                JOptionPane.INFORMATION_MESSAGE
        );
        
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao exibir flores: " +e.getMessage());
        }
    }
        
    public ArrayList<Flor> consultarTodas() {

            ArrayList<Flor> flores = new ArrayList<Flor>();

            try {
                String sql = ("SELECT p.idProduto, p.estoque, p.nome, p.preco, f.especie, f.significado, f.cuidado FROM Produto p INNER JOIN Flor f ON p.idProduto = f.idFlor");
                PreparedStatement ps = conexao.prepareStatement(sql);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {

                    Flor flor = new Flor(
                            rs.getInt ("idProduto"),
                            rs.getInt("estoque"),
                            rs.getString("nome"),
                            rs.getFloat("preco"),
                            rs.getString("especie"),
                            rs.getString("significado"),
                            rs.getString("cuidado")
                    );

                    flores.add(flor);
                }

                rs.close();
                ps.close();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Erro na consulta: " + e.getMessage());
            }

            return flores;
        }
    
    public void guiaFlor (Integer idFlor) {
        try {
            if (conexao == null) {
                JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
                return;
            }
            
            String sql = "SELECT significado, cuidado FROM Flor WHERE idFlor = ?";
            PreparedStatement ps = conexao.prepareStatement (sql);
            
            ps.setInt(1, idFlor);

            ResultSet rs = ps.executeQuery();
            
            String texto = "";
            
            if (rs.next()) {
                texto = texto + ("\nSignificado: " + rs.getString("significado") + "\nCuidados: " + rs.getString("cuidado"));
            } else {
                JOptionPane.showMessageDialog(null, "Flor não encontrada.");
            }
            
            JOptionPane.showMessageDialog (null, "GUIA DA FLOR: "+ texto);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao exibir o guia das flores: " +e.getMessage());
        }
    }
}