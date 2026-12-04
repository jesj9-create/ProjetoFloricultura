package Modelos;

import java.util.ArrayList;
import javax.swing.JOptionPane;

public class Carrinho {

    private Integer idCarrinho;
    private Cliente cliente;
    private String status;
    private ArrayList<ItemCarrinho> itens;

    public Carrinho(int idCarrinho, Cliente cliente, String status) {
        this.idCarrinho = idCarrinho;
        this.cliente = cliente;
        this.status = status;
        this.itens = new ArrayList<>();
    }

    public void adicionarProduto(Produto produto, int quantidade) {

        if (!(produto instanceof Flor)) {
            JOptionPane.showMessageDialog(null, "Produto inválido.");
            return;
        }

        if (quantidade <= 0) {
            JOptionPane.showMessageDialog(null, "Informe uma quantidade válida.");
            return;
        }

        boolean encontrado = false;

        for (ItemCarrinho item : itens) {

            if (item.getProduto() != null
                    && item.getProduto().getIdProduto().equals(produto.getIdProduto())) {

                encontrado = true;
                int novaQuantidade = item.getQuantidade() + quantidade;

                if (novaQuantidade > produto.getEstoque()) {
                    JOptionPane.showMessageDialog(null, "Estoque insuficiente.");
                } else {
                    item.setQuantidade(novaQuantidade);
                    JOptionPane.showMessageDialog(null, "Quantidade atualizada!");
                }

                break;
            }
        }

        if (!encontrado) {

            if (quantidade > produto.getEstoque()) {
                JOptionPane.showMessageDialog(null, "Estoque insuficiente.");
            } else {
                itens.add(new ItemCarrinho(produto, quantidade));
                JOptionPane.showMessageDialog(null, "Flor adicionada ao carrinho!");
            }
        }
    }

    public void adicionarBuque(Buque buque) {

        if (buque == null || buque.getFlores().size() == 0) {
            JOptionPane.showMessageDialog(null, "Monte seu buquê primeiro.");
            return;
        }

        if (buque.calcularPrecoEmbalagem() == 0) {
            JOptionPane.showMessageDialog(null, "Escolha uma embalagem válida.");
            return;
        }

        itens.add(new ItemCarrinho(buque, 1));

        JOptionPane.showMessageDialog(null, "Buquê adicionado ao carrinho!");
    }

    public void removerProduto(int idProduto) {

        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getProduto() != null
                    && itens.get(i).getProduto().getIdProduto() == idProduto) {

                itens.remove(i);
                JOptionPane.showMessageDialog(null, "Flor removida do carrinho!");
                return;
            }
        }

        JOptionPane.showMessageDialog(null, "Flor não encontrada no carrinho.");
    }

    public void removerBuque(Buque buque) {

        for (int i = 0; i < itens.size(); i++) {

            if (itens.get(i).getBuque() == buque) {
                itens.remove(i);
                JOptionPane.showMessageDialog(null, "Buquê removido do carrinho!");
                return;
            }
        }
    }

    public float calcularTotal() {

        float total = 0;

        for (ItemCarrinho item : itens) {
            total += item.calcularSubtotal();
        }

        return total;
    }

    public Pedido criarPedido(String dataRetirada) {

        if (cliente == null) {
            JOptionPane.showMessageDialog(null, "Cliente não identificado.");
            return null;
        }

        if (itens.size() == 0) {
            JOptionPane.showMessageDialog(null, "O carrinho está vazio.");
            return null;
        }

        if (dataRetirada == null || dataRetirada.equals("")) {
            JOptionPane.showMessageDialog(null, "Informe a data de retirada.");
            return null;
        }

        Pedido pedido = new Pedido(cliente, "Pendente", dataRetirada, "");

        for (ItemCarrinho item : itens) {

            if (item.getProduto() != null) {
                pedido.adicionarProduto(
                        item.getProduto(),
                        item.getQuantidade()
                );
            } else {
                pedido.adicionarBuque(
                        item.getBuque(),
                        item.getQuantidade()
                );
            }
        }

        return pedido;
    }

    public void limparCarrinho() {
        itens.clear();
    }

    public int getIdCarrinho() {
        return idCarrinho;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getStatus() {
        return status;
    }

    public ArrayList<ItemCarrinho> getItens() {
        return itens;
    }
    
    public void removerItem(ItemCarrinho item) {
        itens.remove(item);
    }
}
