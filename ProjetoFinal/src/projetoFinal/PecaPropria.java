package projetoFinal;

public class PecaPropria extends Peca {
	
	public PecaPropria(int id, String descricao, String categoria, String tamanho, double precoVenda) throws RegraNegocioException{
        super(id, descricao, categoria, tamanho, precoVenda);
    }
	
	@Override
    public String getTipoOrigem() {
        return "Própria";
    }
	
	@Override
    public String gerarLinha() {
        return "PROPRIA;" + getId() + ";" + getDescricao() + ";" + getCategoria() + ";"
                + getTamanho() + ";" + getPrecoVenda() + ";" + getStatus() + ";;;";
    }
}
