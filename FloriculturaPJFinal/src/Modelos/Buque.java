package Modelos;

import java.util.ArrayList;
import javax.swing.JOptionPane;

public class Buque {

    private ArrayList<ItemBuque> flores;
    private String embalagem;
    private String nome;
    private Integer idBuque;

    public Buque() {
        this.flores = new ArrayList<>();
        this.embalagem = null;
    }

    public void adicionarFlor(Flor flor, int quantidade) {
        if (flor == null || quantidade <= 0) {
            JOptionPane.showMessageDialog(null, "Flor ou quantidade inválida.");
            return;
        }

        int quantidadeAtual = 0;

        for (ItemBuque item : flores) {
            if (item.getFlor().getIdProduto().equals(flor.getIdProduto())) {
                quantidadeAtual = item.getQuantidade();
                break;
            }
        }

        if (quantidadeAtual + quantidade > flor.getEstoque()) {
            JOptionPane.showMessageDialog(null, "Estoque insuficiente.");
            return;
        }

        if (quantidadeAtual > 0) {
            for (int i = 0; i < flores.size(); i++) {
                if (flores.get(i).getFlor().getIdProduto().equals(flor.getIdProduto())) {
                    int novaQuantidade = flores.get(i).getQuantidade() + quantidade;
                    flores.remove(i);
                    flores.add(new ItemBuque(flor, novaQuantidade));
                    break;
                }
            }
        } else {
            flores.add(new ItemBuque(flor, quantidade));
        }

        JOptionPane.showMessageDialog(null, "Flor adicionada ao buquê!");
    }

    public void removerFlor(int idFlor) {
        for (int i = 0; i < flores.size(); i++) {
            if (flores.get(i).getFlor().getIdProduto() == idFlor) {
                flores.remove(i);
                JOptionPane.showMessageDialog(null, "Flor removida do buquê!");
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Flor não encontrada no buquê.");
    }

    public float calcularPrecoFlores() {
        float total = 0;
        for (ItemBuque item : flores) {
            total += item.calcularSubtotal();
        }
        return total;
    }

    public float calcularPrecoEmbalagem() {
    if (embalagem == null) {
        return 0;
    }

    if (embalagem.equals("Simples (apenas fita) R$10")) {
        return 10;
    } else if (embalagem.equals("Mediana (fita e papel) R$15")) {
        return 15;
    } else if (embalagem.equals("Completa (fita, papel e papel celofone) R$20")) {
        return 20;
    }

    return 0;
}

    public float getPreco() {
        return calcularPrecoFlores() + calcularPrecoEmbalagem();
    }

    public ArrayList <ItemBuque> getFlores() {
        return flores;
    }

    public String getEmbalagem() {
        return embalagem;
    }
    
    public void setEmbalagem(String embalagem) {
        this.embalagem = embalagem;
    }
    
    public Integer getIdBuque() {
        return idBuque;
    }

    public void setIdBuque(Integer idBuque) {
        this.idBuque = idBuque;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
