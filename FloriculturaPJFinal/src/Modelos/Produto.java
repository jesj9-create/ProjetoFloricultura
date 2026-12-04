package Modelos;

public abstract class Produto {
    protected Integer idProduto;
    protected int estoque;
    protected String nome;
    protected float preco;
    
    public Produto (Integer idProduto, int estoque, String nome, float preco) {
       this.idProduto = idProduto;
       this.estoque = estoque;
       this.nome = nome;
       this.preco = preco;
    }

    public Integer getIdProduto() {
        return idProduto;
    }

    public int getEstoque() {
        return estoque;
    }

    public String getNome() {
        return nome;
    }

    public float getPreco() {
        return preco;
    }
    
    public void setIdProduto(Integer idProduto) {
        this.idProduto = idProduto;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }
}
