
package DAO;

import Modelos.ItemBuque;
import Modelos.Buque;
import Modelos.Flor;

import Conexao.ConexaoSQL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JOptionPane;

public class BuqueDAO {

    private Connection conexao;

    public BuqueDAO() {
        conexao = new ConexaoSQL().getConexao();
    }

    public Integer montarBuque(Buque buque, String nome, int estoque) {

        if (buque == null || buque.getFlores().isEmpty()) {
            JOptionPane.showMessageDialog(null, "O buquê está vazio.");
            return null;
        }

        if (conexao == null) {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco.");
            return null;
        }

        try {

            String sqlProduto = "INSERT INTO Produto (estoque, nome, preco) VALUES (?, ?, ?)";

            PreparedStatement ps = conexao.prepareStatement(
                    sqlProduto, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setInt(1, estoque);
            ps.setString(2, nome);
            ps.setFloat(3, buque.getPreco());

            ps.executeUpdate();

            ResultSet resultado = ps.getGeneratedKeys();

            if (!resultado.next()) {
                resultado.close();
                ps.close();
                return null;
            }

            Integer idBuque = resultado.getInt(1);

            resultado.close();
            ps.close();

            String sqlBuque = "INSERT INTO Buque (idBuque, nome, embalagem) VALUES (?, ?, ?)";

            PreparedStatement psBuque = conexao.prepareStatement(sqlBuque);

            psBuque.setInt(1, idBuque);
            psBuque.setString(2, nome);
            psBuque.setString(3, buque.getEmbalagem());

            psBuque.executeUpdate();
            psBuque.close();

            String sqlFlores = "INSERT INTO ItemBuque (idBuque, idFlor, quantidade) VALUES (?, ?, ?)";

            PreparedStatement psFlores = conexao.prepareStatement(sqlFlores);

            for (ItemBuque item : buque.getFlores()) {

                psFlores.setInt(1, idBuque);
                psFlores.setInt(2, item.getFlor().getIdProduto());
                psFlores.setInt(3, item.getQuantidade());

                psFlores.executeUpdate();
            }

            psFlores.close();

            JOptionPane.showMessageDialog(null, "Buquê cadastrado com sucesso!");

            return idBuque;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao montar o buquê: " + e.getMessage());
            return null;
        }
    }

    public Buque buscarBuque(int idBuque) {

        Buque buque = null;

        String sql = "SELECT b.idBuque, b.nome, b.embalagem "
                + "FROM Buque b WHERE b.idBuque = ?";

        try {

            PreparedStatement ps = conexao.prepareStatement(sql);
            ps.setInt(1, idBuque);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                buque = new Buque();
                buque.setIdBuque(rs.getInt("idBuque"));
                buque.setNome(rs.getString("nome"));
                buque.setEmbalagem(rs.getString("embalagem"));
            }

            rs.close();
            ps.close();

            if (buque == null) {
                return null;
            }

            String sqlFlores = "SELECT p.idProduto, p.estoque, p.nome, "
                    + "p.preco, f.especie, f.significado, f.cuidado, "
                    + "ib.quantidade "
                    + "FROM ItemBuque ib "
                    + "INNER JOIN Flor f ON ib.idFlor = f.idFlor "
                    + "INNER JOIN Produto p ON f.idFlor = p.idProduto "
                    + "WHERE ib.idBuque = ?";

            PreparedStatement psFlores = conexao.prepareStatement(sqlFlores);
            psFlores.setInt(1, idBuque);

            ResultSet rsFlores = psFlores.executeQuery();

            while (rsFlores.next()) {

                Flor flor = new Flor(
                        rsFlores.getInt("idProduto"),
                        rsFlores.getInt("estoque"),
                        rsFlores.getString("nome"),
                        rsFlores.getFloat("preco"),
                        rsFlores.getString("especie"),
                        rsFlores.getString("significado"),
                        rsFlores.getString("cuidado")
                );

                int quantidade = rsFlores.getInt("quantidade");

                buque.getFlores().add(new ItemBuque(flor, quantidade));
            }

            rsFlores.close();
            psFlores.close();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(null,
                    "Erro ao buscar buquê: " + e.getMessage());
        }

        return buque;
    }
}
