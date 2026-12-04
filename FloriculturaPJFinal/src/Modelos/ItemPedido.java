package Modelos;

public class ItemPedido {

    private Produto produto;
    private Buque buque;
    private int quantidade;
    private float precoUnitario;

    public ItemPedido(Produto produto, int quantidade) {
        this.produto = produto;
        this.buque = null;
        this.quantidade = quantidade;
        this.precoUnitario = produto.getPreco();
    }

    public ItemPedido(Buque buque, int quantidade) {
        this.produto = null;
        this.buque = buque;
        this.quantidade = quantidade;
        this.precoUnitario = buque.getPreco();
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

    public float getPrecoUnitario() {
        return precoUnitario;
    }

    public float calcularSubtotal() {
        return precoUnitario * quantidade;
    }
}
