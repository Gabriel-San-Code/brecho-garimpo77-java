package projetoFinal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class SistemaBrecho {
    private PersistenciaArquivo.EstadoSistema estado;

    public SistemaBrecho() {
        this.estado = PersistenciaArquivo.carregarSistemaCompleto();
    }

    public void menuCadastro(Scanner scanner) throws RegraNegocioException {
        System.out.println("\n--- 1. CADASTRAR ---");
        System.out.println("1. Fornecedor");
        System.out.println("2. Peça");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");
        int op = lerInt(scanner);

        switch (op) {
            case 1:
				cadastrarFornecedor(scanner);
				break;
            case 2:
				cadastrarPeca(scanner);
				break;
            case 0:
				{ }
				break;
            default: 
            	System.out.println("Opção inválida.");
        }
    }

    public void menuOperacoes(Scanner scanner) throws RegraNegocioException, RepasseInvalidoException {
        System.out.println("\n--- 2. OPERAÇÕES ---");
        System.out.println("1. Registrar Venda");
        System.out.println("2. Extrato e Repasses de Fornecedor");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");
        int op = lerInt(scanner);

        switch (op) {
            case 1:
			 	registrarVenda(scanner);
				break;
            case 2:
			 	gerenciarRepassesFornecedor(scanner);
				break;
            case 0:
			 	{ }
				break;
            default:
			 	System.out.println("Opção inválida.");
        }
    }

    public void menuConsultas(Scanner scanner) throws RegraNegocioException {
        System.out.println("\n--- 3. CONSULTAS ---");
        System.out.println("1. Listar Todo o Estoque");
        System.out.println("2. Buscar / Filtrar Peças");
        System.out.println("3. Histórico de Vendas");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");
        int op = lerInt(scanner);

        switch (op) {
            case 1: 
				listarTodoEstoque();
				break;
            case 2: 
				buscarPecas(scanner);
				break;
            case 3: 
				listarHistoricoVendas();
				break;
            case 0: 
				{ }
				break;
            default: 
				System.out.println("Opção inválida.");
        }
    }

    private void cadastrarFornecedor(Scanner scanner) throws RegraNegocioException {
        System.out.print("Nome do fornecedor: ");
        String nome = scanner.nextLine();
        System.out.print("Telefone/contato: ");
        String contato = scanner.nextLine();

        Fornecedor f = new Fornecedor(estado.seqFornecedor++, nome, contato);
        estado.fornecedores.add(f);
        System.out.println("Fornecedor cadastrado: " + f);
    }

    private void cadastrarPeca(Scanner scanner) throws RegraNegocioException {
        System.out.print("Descrição: ");
        String desc = scanner.nextLine();
        System.out.print("Categoria: ");
        String cat = scanner.nextLine();
        System.out.print("Tamanho: ");
        String tam = scanner.nextLine();
        System.out.print("Preço de venda (R$): ");
        double preco = lerDouble(scanner);

        System.out.print("Peça consignada? (S/N): ");
        String resposta = scanner.nextLine().trim().toUpperCase();

        Peca peca;
        if ("N".equals(resposta) || "NAO".equals(resposta) || "NÃO".equals(resposta)) {
            peca = new PecaPropria(estado.seqPeca++, desc, cat, tam, preco);
        } else if ("S".equals(resposta) || "SIM".equals(resposta)) {
            if (estado.fornecedores.isEmpty()) {
                throw new RegraNegocioException("Cadastre ao menos um fornecedor antes de cadastrar peça consignada.");
            }
            for (Fornecedor f : estado.fornecedores) {
                System.out.println(f);
            }
            System.out.print("ID do fornecedor: ");
            int idForn = lerInt(scanner);
            Fornecedor fornecedor = buscarFornecedorPorId(idForn);

            System.out.print("Percentual de repasse ao fornecedor (ex: 60 para 60%): ");
            double perc = lerDouble(scanner) / 100.0;

            peca = new PecaConsignada(estado.seqPeca++, desc, cat, tam, preco, fornecedor, perc);
        } else {
            throw new RegraNegocioException("Resposta inválida para 'Peça consignada?'. Informe S ou N.");
        }

        estado.estoque.add(peca);
        System.out.println("Peça cadastrada: " + peca);
    }

    private void registrarVenda(Scanner scanner) throws RegraNegocioException {
        boolean haDisponiveis = false;
        for (Peca p : estado.estoque) {
            if ("Disponível".equalsIgnoreCase(p.getStatus())) {
                System.out.println(p);
                haDisponiveis = true;
            }
        }
        if (!haDisponiveis) {
            throw new RegraNegocioException("Não há peças disponíveis no estoque para venda.");
        }

        System.out.print("Informe o ID da peça vendida: ");
        int idPeca = lerInt(scanner);
        Peca peca = buscarPecaPorId(idPeca);

        peca.registrarVenda();
        estado.historicoVendas.add(peca);

        if (peca instanceof PecaConsignada pc) {
            System.out.printf("Venda registrada! Valor fornecedor: R$ %.2f | Comissão brechó: R$ %.2f%n",
                    pc.calcularValorFornecedor(), pc.calcularComissaoBrecho());
        } else {
            System.out.printf("Venda de peça própria registrada! Valor total brechó: R$ %.2f%n",
                    peca.getPrecoVenda());
        }
    }

    private void gerenciarRepassesFornecedor(Scanner scanner) throws RegraNegocioException, RepasseInvalidoException {
        if (estado.fornecedores.isEmpty()) {
            throw new RegraNegocioException("Nenhum fornecedor cadastrado.");
        }

        for (Fornecedor f : estado.fornecedores) {
            System.out.println(f);
        }

        System.out.print("Informe o ID do fornecedor para consultar extrato: ");
        int idForn = lerInt(scanner);
        Fornecedor fornecedor = buscarFornecedorPorId(idForn);

        System.out.println("\n--- Extrato de Itens Consignados Vendidos: " + fornecedor.getNome() + " ---");
        ArrayList<PecaConsignada> pendentes = new ArrayList<>();

        for (Peca p : estado.historicoVendas) {
            if (p instanceof PecaConsignada pc && pc.getFornecedor().getId() == fornecedor.getId()) {
                System.out.printf("Peça [%d] %s | Venda: R$ %.2f | Repasse: R$ %.2f | Status Repasse: %s%n",
                        pc.getId(), pc.getDescricao(), pc.getPrecoVenda(),
                        pc.calcularValorFornecedor(), pc.getStatusRepasse());
                if ("Pendente".equalsIgnoreCase(pc.getStatusRepasse())) {
                    pendentes.add(pc);
                }
            }
        }
        System.out.printf("Saldo pendente total do fornecedor: R$ %.2f%n", fornecedor.getSaldoAReceber());

        if (!pendentes.isEmpty()) {
            System.out.print("Deseja quitar os repasses pendentes deste fornecedor? (S/N): ");
            if ("S".equalsIgnoreCase(scanner.nextLine().trim())) {
                for (PecaConsignada pc : pendentes) {
                    pc.quitarRepasse();
                }
                System.out.println("Repasses quitados! Status atualizado para 'Pago ao Fornecedor'.");
            }
        }
    }

    private void listarTodoEstoque() {
        System.out.println("\n--- ESTOQUE COMPLETO ---");
        if (estado.estoque.isEmpty()) {
            System.out.println("Nenhuma peça cadastrada no estoque.");
            return;
        }
        for (Peca p : estado.estoque) {
            System.out.println(p);
        }
        System.out.println("Total de peças no estoque: " + estado.estoque.size());
    }

    private void buscarPecas(Scanner scanner) throws RegraNegocioException {
        System.out.println("Filtrar por: 1-Categoria | 2-Tamanho | 3-Status");
        System.out.print("Escolha: ");
        int tipoFiltro = lerInt(scanner);

        System.out.print("Valor do filtro: ");
        String termo = scanner.nextLine().trim().toLowerCase();

        boolean encontrou = false;
        for (Peca p : estado.estoque) {
            boolean match = switch (tipoFiltro) {
                case 1 -> p.getCategoria().toLowerCase().contains(termo);
                case 2 -> p.getTamanho().equalsIgnoreCase(termo);
                case 3 -> p.getStatus().toLowerCase().contains(termo);
                default -> false;
            };
            if (match) {
                System.out.println(p);
                encontrou = true;
            }
        }
        if (!encontrou) {
            System.out.println("Nenhuma peça encontrada com esse filtro.");
        }
    }

    private void listarHistoricoVendas() {
        System.out.println("\n--- HISTÓRICO DE VENDAS ---");
        if (estado.historicoVendas.isEmpty()) {
            System.out.println("Nenhuma venda registrada até o momento.");
            return;
        }
        double total = 0.0;
        for (Peca p : estado.historicoVendas) {
            System.out.println(p);
            total += p.getPrecoVenda();
        }
        System.out.printf("Total acumulado vendido: R$ %.2f%n", total);
    }

    public void salvarAoSair() throws IOException {
        PersistenciaArquivo.salvarSistemaCompleto(estado);
    }

    private Fornecedor buscarFornecedorPorId(int id) throws RegraNegocioException {
        for (Fornecedor f : estado.fornecedores) {
            if (f.getId() == id) return f;
        }
        throw new RegraNegocioException("Fornecedor com ID " + id + " não encontrado.");
    }

    private Peca buscarPecaPorId(int id) throws RegraNegocioException {
        for (Peca p : estado.estoque) {
            if (p.getId() == id) return p;
        }
        throw new RegraNegocioException("Peça com ID " + id + " não encontrada no estoque.");
    }

    private int lerInt(Scanner scanner) throws RegraNegocioException {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Valor inteiro inválido.");
        }
    }

    private double lerDouble(Scanner scanner) throws RegraNegocioException {
        try {
            return Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Valor numérico inválido.");
        }
    }
}