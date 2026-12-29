package projetoFinal;

public class PecaConsignada extends Peca implements Comissionavel {
	private Fornecedor fornecedor;
	private double percentualRepasse;
	private String statusRepasse; // "Aguardando Venda/Pendente/Pago ao Fornecedor"
	
	public PecaConsignada(int id, String descricao, String categoria, String tamanho, 
            double precoVenda, Fornecedor fornecedor, double percentualRepasse) throws RegraNegocioException {
		super(id, descricao, categoria, tamanho, precoVenda);
		if (fornecedor == null) { throw new RegraNegocioException("Peça consignada exige vínculo com um fornecedor cadastrado."); }
        if (percentualRepasse <= 0 || percentualRepasse >= 1) { throw new RegraNegocioException("Percentual de repasse deve estar entre 1% e 99%."); }
        
		this.fornecedor = fornecedor;
		this.percentualRepasse = percentualRepasse;
		this.statusRepasse = "Aguardando Venda"; // Status inicial obrigatório
	}
	

	@Override 
	public void registrarVenda() throws RegraNegocioException {
		super.registrarVenda();
		this.statusRepasse = "Pendente";
		this.fornecedor.adicionarSaldo(calcularValorFornecedor());
	}
	
	@Override
	public double calcularValorFornecedor() {
		return getPrecoVenda() * percentualRepasse;
	}
	
	@Override 
	public double calcularComissaoBrecho() {
		return getPrecoVenda() - calcularValorFornecedor();
	}
	
	@Override
	public void quitarRepasse() throws RepasseInvalidoException{
		if (!getStatus().equalsIgnoreCase("Vendida")) {
            throw new RepasseInvalidoException("Não é possível quitar repasse de peça ainda não vendida.");
        }
        if (getStatusRepasse().equalsIgnoreCase("Pago ao Fornecedor")) {
            throw new RepasseInvalidoException("O repasse desta peça já foi quitado.");
        }
        this.fornecedor.abaterSaldo(calcularValorFornecedor());
		this.statusRepasse = "Pago ao Fornecedor";
	}
	
	@Override
	public String getStatusRepasse() {
		return statusRepasse;
	}
	
	@Override
    public String getTipoOrigem() {
        return "Consignada - Fornecedor: " + fornecedor.getNome();
    }
	
	public Fornecedor getFornecedor() {
		return fornecedor;
	}
	
	public double getPercentualRepasse() {
		return percentualRepasse;
	}
	
	@Override
    public String gerarLinha() {
        return "CONSIGNADA;" + getId() + ";" + getDescricao() + ";" + getCategoria() + ";"
                + getTamanho() + ";" + getPrecoVenda() + ";" + getStatus() + ";"
                + fornecedor.getId() + ";" + percentualRepasse + ";" + statusRepasse;
    }
}
