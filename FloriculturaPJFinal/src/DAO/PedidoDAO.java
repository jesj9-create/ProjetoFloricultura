package DAO;

import Modelos.Pedido;
import Modelos.ItemPedido;
import Modelos.ItemBuque;
import Modelos.Buque;

import Conexao.ConexaoSQL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JOptionPane;

public class PedidoDAO {

    private Connection conexao;

    public PedidoDAO() {
        conexao = new ConexaoSQL().getConexao();
    }

    public boolean finalizarPedido(Pedido pedido) {

        if (pedido == null || pedido.getCliente() == null || pedido.getItens().size() == 0) {
            JOptionPane.showMessageDialog(null, "Pedido inválido.");
            return false;
        }

        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return false;
        }

        try {

            conexao.setAutoCommit(false);

            String sqlPedido = "INSERT INTO Pedido " + "(idCliente, status, valorTotal, dataRetirada, formaPagamento, valorPago) " + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement psPedido = conexao.prepareStatement(
                    sqlPedido, PreparedStatement.RETURN_GENERATED_KEYS);

            psPedido.setInt(1, pedido.getCliente().getIdPessoa());
            psPedido.setString(2, "Pendente");
            psPedido.setFloat(3, pedido.getValorTotal());
            psPedido.setDate(4, java.sql.Date.valueOf(pedido.getDataRetirada()));
            psPedido.setString(5, pedido.getFormaPagamento());
            psPedido.setFloat(6, pedido.getValorPago());

            psPedido.executeUpdate();

            ResultSet resultado = psPedido.getGeneratedKeys();

            if (!resultado.next()) {
                resultado.close();
                psPedido.close();
                conexao.rollback();
                return false;
            }

            Integer idPedido = resultado.getInt(1);
            pedido.setIdPedido(idPedido);

            resultado.close();
            psPedido.close();

            for (ItemPedido item : pedido.getItens()) {

                if (item.getProduto() != null) {

                    String sqlItem = "INSERT INTO ItemPedido "+ "(idPedido, idProduto, quantidade, precoUnitario) "+ "VALUES (?, ?, ?, ?)";

                    PreparedStatement psItem = conexao.prepareStatement(sqlItem);

                    psItem.setInt(1, idPedido);
                    psItem.setInt(2, item.getProduto().getIdProduto());
                    psItem.setInt(3, item.getQuantidade());
                    psItem.setFloat(4, item.getPrecoUnitario());

                    psItem.executeUpdate();
                    psItem.close();

                    if (!baixarEstoque( item.getProduto().getIdProduto(), item.getQuantidade())) {

                        conexao.rollback();

                        JOptionPane.showMessageDialog(null, "Estoque insuficiente para uma das flores.");
                        return false;
                    }
                }

                else if (item.getBuque() != null) {

                    Buque buque = item.getBuque();

                    String sqlBuque = "INSERT INTO BuquePedido "+ "(idPedido, embalagem, quantidade, precoTotal) "+ "VALUES (?, ?, ?, ?)";

                    PreparedStatement psBuque = conexao.prepareStatement(sqlBuque, PreparedStatement.RETURN_GENERATED_KEYS);

                    psBuque.setInt(1, idPedido);
                    psBuque.setString(2, buque.getEmbalagem());
                    psBuque.setInt(3, item.getQuantidade());
                    psBuque.setFloat(4, item.calcularSubtotal());

                    psBuque.executeUpdate();

                    ResultSet resultadoBuque = psBuque.getGeneratedKeys();

                    if (!resultadoBuque.next()) {
                        resultadoBuque.close();
                        psBuque.close();
                        conexao.rollback();
                        return false;
                    }

                    Integer idBuquePedido = resultadoBuque.getInt(1);

                    resultadoBuque.close();
                    psBuque.close();

                    for (ItemBuque flor : buque.getFlores()) {

                        String sqlFlor = "INSERT INTO ItemBuquePedido "+ "(idBuquePedido, idFlor, quantidade, precoUnitario) "+ "VALUES (?, ?, ?, ?)";

                        PreparedStatement psFlor = conexao.prepareStatement(sqlFlor);

                        psFlor.setInt(1, idBuquePedido);
                        psFlor.setInt(2, flor.getFlor().getIdProduto());
                        psFlor.setInt(3, flor.getQuantidade());
                        psFlor.setFloat(4, flor.getPrecoUnitario());

                        psFlor.executeUpdate();
                        psFlor.close();

                        int quantidadeNecessaria = flor.getQuantidade() * item.getQuantidade();

                        if (!baixarEstoque(
                                flor.getFlor().getIdProduto(),
                                quantidadeNecessaria)) {

                            conexao.rollback();

                            JOptionPane.showMessageDialog(null, "Estoque insuficiente para montar o buquê.");

                            return false;
                        }
                    }
                }
            }

            conexao.commit();

            JOptionPane.showMessageDialog(null,"Pedido realizado com sucesso!");

            return true;

        } catch (SQLException e) {

            try {
                conexao.rollback();
            } catch (SQLException erro) {
                JOptionPane.showMessageDialog(null,"Erro ao desfazer pedido: " + erro.getMessage());
            }

            JOptionPane.showMessageDialog(null,"Erro ao finalizar pedido: " + e.getMessage());
            return false;

        } finally {

            try {
                conexao.setAutoCommit(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,"Erro na conexão: " + e.getMessage());
            }
        }
    }

    private boolean baixarEstoque(Integer idFlor, int quantidade) throws SQLException {

        String sql = "UPDATE Produto " + "SET estoque = estoque - ? "+ "WHERE idProduto = ? AND estoque >= ?";

        PreparedStatement ps = conexao.prepareStatement(sql);

        ps.setInt(1, quantidade);
        ps.setInt(2, idFlor);
        ps.setInt(3, quantidade);

        int resultado = ps.executeUpdate();
        
        System.out.println("ID do produto: " + idFlor);
        System.out.println("Quantidade descontada: " + quantidade);
        System.out.println("Linhas alteradas: " + resultado);
        ps.close();

        return resultado > 0;
    }
        
    public void atualizarStatus (Integer idPedido, String novoStatus, boolean funcionarioLogado) {
        
        if (funcionarioLogado == false) {
            JOptionPane.showMessageDialog(null, "Apenas funcionários podem atualizar o status de pedidos.");
            return;
        }
        
        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return;
        }
        
        try {
            String sql = "UPDATE Pedido SET status = ? WHERE idPedido = ?";
            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setString(1, novoStatus);
            ps.setInt(2, idPedido);

            int resultado = ps.executeUpdate();
            ps.close();

            if (resultado > 0) {
                JOptionPane.showMessageDialog(null, "Status do pedido atualizado com sucesso!");
            } else {
                JOptionPane.showMessageDialog(null, "Pedido não encontrado.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro ao atualizar status: " +e.getMessage());
        }
    }
    
    
    public boolean registrarPagamento(Integer idPedido, float valorRecebido, boolean funcionarioLogado) {

        if (!funcionarioLogado) {
            JOptionPane.showMessageDialog(null,
                    "Apenas funcionários podem registrar pagamentos.");
            return false;
        }

        if (valorRecebido <= 0) {
            JOptionPane.showMessageDialog(null,
                    "Informe um valor válido.");
            return false;
        }

        if (conexao == null) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao banco.");
            return false;
        }

        try {
            System.out.println("Banco conectado: " + conexao.getCatalog());
            System.out.println("AutoCommit: " + conexao.getAutoCommit());
            conexao.setAutoCommit(false);

            String sqlConsulta = "SELECT valorTotal, status FROM Pedido WHERE idPedido = ?";

            PreparedStatement psConsulta = conexao.prepareStatement(sqlConsulta);
            psConsulta.setInt(1, idPedido);

            ResultSet rs = psConsulta.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(null, "Pedido não encontrado.");
                rs.close();
                psConsulta.close();
                conexao.rollback();
                return false;
            }

            float valorTotal = rs.getFloat("valorTotal");
            String status = rs.getString("status");

            rs.close();
            psConsulta.close();

            if ("Pago".equals(status)) {
                JOptionPane.showMessageDialog(null, "Este pedido já foi pago.");
                conexao.rollback();
                return false;
            }

            if (valorRecebido < valorTotal) {
                JOptionPane.showMessageDialog(null,
                        "O valor recebido é insuficiente.");
                conexao.rollback();
                return false;
            }

            String sql = "UPDATE Pedido SET valorPago = ?, status = ? WHERE idPedido = ?";

            PreparedStatement ps = conexao.prepareStatement(sql);

            ps.setFloat(1, valorRecebido);
            ps.setString(2, "Pago");
            ps.setInt(3, idPedido);

            int resultado = ps.executeUpdate();
            System.out.println("Linhas alteradas: " + resultado);
            
            ps.close();

            if (resultado > 0) {
                conexao.commit();

                JOptionPane.showMessageDialog(null,
                        "Pagamento registrado com sucesso!");

                return true;
            }

            conexao.rollback();

        } catch (SQLException e) {

            try {
                conexao.rollback();
            } catch (SQLException erro) {
                JOptionPane.showMessageDialog(null,
                        "Erro ao desfazer pagamento: " + erro.getMessage());
            }

            JOptionPane.showMessageDialog(null,
                    "Erro ao registrar pagamento: " + e.getMessage());

        } finally {
            try {
                conexao.setAutoCommit(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Erro na conexão: " + e.getMessage());
            }
        }

        return false;
    }

}
