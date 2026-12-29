package projetoFinal;

public class Fornecedor {
	private int id;
	private String nome;
	private String contato; // telefone/email
	private double saldoAReceber;
	
	public Fornecedor(int id, String nome, String contato) {
		this.id = id;
		this.nome = nome;
		this.contato = contato;
		this.saldoAReceber = 0.0;
	}
	
	public void adicionarSaldo(double valor) {
		if(valor > 0) {
			this.saldoAReceber += valor;
		}
	}
	
	public void abaterSaldo(double valor) {
        if (valor > 0 && valor <= this.saldoAReceber) {
            this.saldoAReceber -= valor;
        }
    }
	
	// Getters e Setters
    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getContato() { return contato; }
    public double getSaldoAReceber() { return saldoAReceber; }
    
    @Override
    public String toString() {
        return String.format("[%d] %s | Contato: %s | Saldo Pendente: R$ %.2f", 
                id, nome, contato, saldoAReceber);
    }
    
    public String gerarLinha() {
        return id + ";" + nome + ";" + contato + ";" + saldoAReceber;
    }
}
