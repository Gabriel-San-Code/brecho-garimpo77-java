package projetoFinal;

public abstract class Peca {
	private int id;
    private String descricao;
    private String categoria;
    private String tamanho;
    private double precoVenda;
    private String status; // "Disponível/Vendida"
	
	public Peca(int id, String descricao, String categoria, String tamanho, double precoVenda) throws RegraNegocioException{
		if (descricao == null || descricao.isBlank()) { throw new RegraNegocioException("Descrição da peça é obrigatória."); }
        if (categoria == null || categoria.isBlank()) { throw new RegraNegocioException("Categoria da peça é obrigatória."); }
        if (tamanho == null || tamanho.isBlank()) { throw new RegraNegocioException("Tamanho da peça é obrigatório."); }
        if (precoVenda <= 0) { throw new RegraNegocioException("Preço de venda deve ser maior que zero."); }
        
	    this.id = id;
	    this.descricao = descricao.trim();
	    this.categoria = categoria.trim();
	    this.tamanho = tamanho.trim().toUpperCase();
	    this.precoVenda = precoVenda;
	    this.status = "Disponível"; // Status inicial obrigatório
	}
	
	public void registrarVenda() throws RegraNegocioException {
		if(!this.status.equalsIgnoreCase("Disponível")) { 
			throw new RegraNegocioException("Peça ID " + id + " não está disponível para venda (Status atual: " + status + ")."); 
		}
        this.status = "Vendida";
    }
	
	// Método abstrato para mostrar o tipo da peca
	public abstract String getTipoOrigem();
	
	// Getters
    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public String getCategoria() { return categoria; }
    public String getTamanho() { return tamanho; }
    public double getPrecoVenda() { return precoVenda; }
    public String getStatus() { return status; }
    
    @Override
    public String toString() {
        return String.format("[%d] %s (%s) | Cat: %s | Tam: %s | R$ %.2f | Status: %s",
                id, descricao, getTipoOrigem(), categoria, tamanho, precoVenda, status);
    }
    
    public abstract String gerarLinha();
}