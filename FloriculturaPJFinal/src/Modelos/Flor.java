package Modelos;

import javax.swing.JOptionPane;

public class Flor extends Produto {
    private String especie, significado, cuidado;

    public Flor(int estoque, String nome, float preco, String especie, String significado, String cuidado) {
        super(null, estoque, nome, preco);
        this.especie = especie;
        this.significado = significado;
        this.cuidado = cuidado;
    }
    
    public Flor(Integer idProduto, int estoque, String nome, float preco, String especie, String significado, String cuidado) {
        super(idProduto, estoque, nome, preco);
        this.especie = especie;
        this.significado = significado;
        this.cuidado = cuidado;
    }
    
    public String getEspecie() {
        return especie;
    }

    public String getSignificado() {
        return significado;
    }

    public String getCuidado() {
        return cuidado;
    }
    
    public void guiaCS () {
        JOptionPane.showMessageDialog (null, "GUIA DE SIGNIFICADO E CUIDADOS DA FLOR\nSignificado: "+significado+"\nCuidados: "+cuidado);
    }
}