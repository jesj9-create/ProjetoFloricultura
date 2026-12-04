package Modelos;

public class ItemCarrinho {

    private Produto produto;
    private Buque buque;
    private int quantidade;

    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto = produto;
        this.buque = null;
        this.quantidade = quantidade;
    }

    public ItemCarrinho(Buque buque, int quantidade) {
        this.produto = null;
        this.buque = buque;
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public Buque getBuque() {
        return buque;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public float calcularSubtotal() {

        if (buque != null) {
            return buque.getPreco() * quantidade;
        }

        return produto.getPreco() * quantidade;
    }
    
    public float precoUnidade (float preco, int quantidade) {
        return preco * quantidade;
    }
}
