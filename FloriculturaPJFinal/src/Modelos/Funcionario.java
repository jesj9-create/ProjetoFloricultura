package Modelos;

public class Funcionario extends Pessoa {
    private String funcao;
    private float salario;
    
    public Funcionario (String nome, String cpf, String email, String telefone, String senha, String funcao, float salario) {
        super (null, nome, cpf, email, telefone, senha);
        this.funcao = funcao;
        this.salario = salario;
    }

    public String getFuncao() {
        return funcao;
    }
    
    public float getSalario() {
        return salario;
    }
}
