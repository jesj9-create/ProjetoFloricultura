package Modelos;

import java.util.ArrayList;

public class Pedido {

    private Integer idPedido;
    private Cliente cliente;
    private String status;
    private ArrayList<ItemPedido> itens;
    private float valorTotal;
    private String dataRetirada;
    private String formaPagamento;
    private float valorPago;

    public Pedido(Cliente cliente, String status, String dataRetirada, String formaPagamento) {
        this.cliente = cliente;
        this.status = status;
        this.itens = new ArrayList<>();
        this.valorTotal = 0;
        this.dataRetirada = dataRetirada;
        this.formaPagamento = formaPagamento;
        this.valorPago = 0;
    }

    public void adicionarProduto(Produto produto, int quantidade) {

        if (produto != null && quantidade > 0) {

            ItemPedido item = new ItemPedido(produto, quantidade);
            itens.add(item);
            valorTotal += item.calcularSubtotal();
        }
    }

    public void adicionarBuque(Buque buque, int quantidade) {

        if (buque != null && buque.getFlores().size() > 0 && quantidade > 0) {

            ItemPedido item = new ItemPedido(buque, quantidade);
            itens.add(item);
            valorTotal += item.calcularSubtotal();
        }
    }

    public boolean registrarPagamento(float valorRecebido) {

        if (valorRecebido <= 0) {
            return false;
        }

        valorPago = valorRecebido;

        if (valorPago < valorTotal) {
            status = "Pendente";
            return false;
        } else {
            status = "Pago";
            return true;
        }
    }
    
    
    
    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public void setIdPedido(Integer idPedido) {
        this.idPedido = idPedido;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getStatus() {
        return status;
    }

    public ArrayList<ItemPedido> getItens() {
        return itens;
    }

    public float getValorTotal() {
        return valorTotal;
    }

    public String getDataRetirada() {
        return dataRetirada;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public float getValorPago() {
        return valorPago;
    }
}