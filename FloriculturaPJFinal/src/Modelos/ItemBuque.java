package Modelos;

public class ItemBuque {
    private Flor flor;
    private int quantidade;
    private float precoUnitario;

    public ItemBuque(Flor flor, int quantidade) {
        this.flor = flor;
        this.quantidade = quantidade;
        this.precoUnitario = flor.getPreco();
    }

    public Flor getFlor() {
        return flor;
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
