
package DAO;

import Conexao.ConexaoSQL;
import Modelos.Carrinho;
import Modelos.Cliente;
import Modelos.Flor;
import Modelos.ItemCarrinho;
import Modelos.Buque;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class CarrinhoDAO {

    private Connection conexao;

    public CarrinhoDAO() {
        conexao = new ConexaoSQL().getConexao();
    }

    public Carrinho buscarOuCriarCarrinho(Cliente cliente) {

        String sql = "SELECT idCarrinho, status FROM Carrinho "
                + "WHERE idCliente = ? AND status = 'Aberto'";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);
            ps.setInt(1, cliente.getIdPessoa());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int idCarrinho = rs.getInt("idCarrinho");
                String status = rs.getString("status");

                Carrinho carrinho = new Carrinho(idCarrinho, cliente, status);

                carregarItens(carrinho);

                rs.close();
                ps.close();

                return carrinho;
            }

            rs.close();
            ps.close();

            String sqlInsert = "INSERT INTO Carrinho (idCliente, status) "
                    + "VALUES (?, 'Aberto')";

            PreparedStatement psInsert = conexao.prepareStatement(
                    sqlInsert, PreparedStatement.RETURN_GENERATED_KEYS);

            psInsert.setInt(1, cliente.getIdPessoa());

            psInsert.executeUpdate();

            ResultSet rsInsert = psInsert.getGeneratedKeys();

            if (rsInsert.next()) {

                int idCarrinho = rsInsert.getInt(1);

                Carrinho carrinho = new Carrinho(idCarrinho, cliente, "Aberto");

                rsInsert.close();
                psInsert.close();

                return carrinho;
            }

            rsInsert.close();
            psInsert.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao buscar/criar carrinho: " + e.getMessage());
        }

        return null;
    }

    public void carregarItens(Carrinho carrinho) {

        String sql = "SELECT idProduto, quantidade FROM ItemCarrinho "
                + "WHERE idCarrinho = ?";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);
            ps.setInt(1, carrinho.getIdCarrinho());

            ResultSet rs = ps.executeQuery();

            FlorDAO daoFlor = new FlorDAO();
            BuqueDAO daoBuque = new BuqueDAO();

            java.util.ArrayList<Flor> flores = daoFlor.consultarTodas();

            while (rs.next()) {

                int idProduto = rs.getInt("idProduto");
                int quantidade = rs.getInt("quantidade");

                boolean encontrouFlor = false;

                for (Flor flor : flores) {

                    if (flor.getIdProduto() != null
                            && flor.getIdProduto().intValue() == idProduto) {

                        ItemCarrinho item = new ItemCarrinho(flor, quantidade);
                        carrinho.getItens().add(item);

                        encontrouFlor = true;
                        break;
                    }
                }

                if (!encontrouFlor) {

                    Buque buque = daoBuque.buscarBuque(idProduto);

                    if (buque != null) {

                        ItemCarrinho item = new ItemCarrinho(buque, quantidade);
                        carrinho.getItens().add(item);
                    }
                }
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao carregar itens do carrinho: " + e.getMessage());
        }
    }

    public void salvarFlor(Carrinho carrinho, Flor flor) {

        String sql = "INSERT INTO ItemCarrinho (idCarrinho, idProduto, quantidade) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantidade = VALUES(quantidade)";

        for (ItemCarrinho item : carrinho.getItens()) {

            if (item.getProduto() != null
                    && item.getProduto().getIdProduto().equals(flor.getIdProduto())) {

                try {

                    PreparedStatement ps = conexao.prepareStatement(sql);

                    ps.setInt(1, carrinho.getIdCarrinho());
                    ps.setInt(2, flor.getIdProduto());
                    ps.setInt(3, item.getQuantidade());

                    ps.executeUpdate();

                    ps.close();

                } catch (SQLException e) {

                    JOptionPane.showMessageDialog(null,
                            "Erro ao salvar flor no carrinho: " + e.getMessage());
                }

                break;
            }
        }
    }

    public void removerFlor(Carrinho carrinho, Flor flor) {

        String sql = "DELETE FROM ItemCarrinho "
                + "WHERE idCarrinho = ? AND idProduto = ?";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setInt(1, carrinho.getIdCarrinho());
            ps.setInt(2, flor.getIdProduto());

            ps.executeUpdate();

            ps.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao remover flor do carrinho: " + e.getMessage());
        }
    }

    public void limparCarrinhoBanco(Carrinho carrinho) {

        String sql = "DELETE FROM ItemCarrinho WHERE idCarrinho = ?";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setInt(1, carrinho.getIdCarrinho());

            ps.executeUpdate();

            ps.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao limpar carrinho: " + e.getMessage());
        }
    }

    
    public void finalizarCarrinho(Carrinho carrinho) {

        String sql = "UPDATE Carrinho SET status = 'Finalizado' "
                + "WHERE idCarrinho = ?";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setInt(1, carrinho.getIdCarrinho());

            ps.executeUpdate();

            ps.close();

            limparCarrinhoBanco(carrinho);

            carrinho.getItens().clear();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao finalizar carrinho: " + e.getMessage());
        }
    }


    public void salvarBuque(Carrinho carrinho, Buque buque) {

        String sql = "INSERT INTO ItemCarrinho (idCarrinho, idProduto, quantidade) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantidade = VALUES(quantidade)";

        for (ItemCarrinho item : carrinho.getItens()) {

            if (item.getBuque() != null
                    && item.getBuque().getIdBuque().equals(buque.getIdBuque())) {

                try {

                    PreparedStatement ps = conexao.prepareStatement(sql);

                    ps.setInt(1, carrinho.getIdCarrinho());
                    ps.setInt(2, buque.getIdBuque());
                    ps.setInt(3, item.getQuantidade());

                    ps.executeUpdate();

                    ps.close();

                } catch (SQLException e) {

                    JOptionPane.showMessageDialog(null,
                            "Erro ao salvar buquê no carrinho: " + e.getMessage());
                }

                break;
            }
        }
    }

    public void removerBuque(Carrinho carrinho, Modelos.Buque buque) {

        String sql = "DELETE FROM ItemCarrinho "
                + "WHERE idCarrinho = ? AND idProduto = ?";

        try {
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setInt(1, carrinho.getIdCarrinho());
            ps.setInt(2, buque.getIdBuque());

            ps.executeUpdate();
            ps.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null, "Erro ao remover buquê do carrinho: " + e.getMessage());
        }
    }
}
