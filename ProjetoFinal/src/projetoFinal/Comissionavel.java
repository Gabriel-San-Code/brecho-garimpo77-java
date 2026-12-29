package projetoFinal;

// Interface para as peças consginadas
public interface Comissionavel {
	double calcularValorFornecedor();
	double calcularComissaoBrecho();
	void quitarRepasse() throws RepasseInvalidoException;
	String getStatusRepasse();
}
