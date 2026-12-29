package projetoFinal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PersistenciaArquivo {
    private static final String SEP = ";";
    private static final Path PASTA_DADOS = Path.of("dados");

    private static final String CABECALHO_FORNECEDORES = "id;nome;contato;saldoAReceber";
    private static final String CABECALHO_PECAS =
            "tipo;id;descricao;categoria;tamanho;precoVenda;status;idFornecedor;percentualRepasse;statusRepasse";

    private static final Path ARQ_FORNECEDORES = Path.of("dados", "fornecedores.csv");
    private static final Path ARQ_ESTOQUE = Path.of("dados", "estoque.csv");
    private static final Path ARQ_VENDAS = Path.of("dados", "vendas.csv");

    public static class EstadoSistema {
        public ArrayList<Fornecedor> fornecedores = new ArrayList<>();
        public ArrayList<Peca> estoque = new ArrayList<>();
        public ArrayList<Peca> historicoVendas = new ArrayList<>();
        public int seqFornecedor = 1;
        public int seqPeca = 1;
    }

    private static void prepararPastaDados() {
        try {
            Files.createDirectories(PASTA_DADOS);
        } catch (IOException e) {
            System.out.println("Aviso ao criar pasta 'dados': " + e.getMessage());
        }
    }

    public static void salvarSistemaCompleto(EstadoSistema estado) throws IOException {
        prepararPastaDados();
        escreverFornecedores(ARQ_FORNECEDORES, estado.fornecedores);
        escreverPecas(ARQ_ESTOQUE, estado.estoque);
        escreverPecas(ARQ_VENDAS, estado.historicoVendas);
    }

    public static EstadoSistema carregarSistemaCompleto() {
        EstadoSistema estado = new EstadoSistema();
        prepararPastaDados();
        try {
            if (Files.exists(ARQ_FORNECEDORES)) {
                lerFornecedores(ARQ_FORNECEDORES, estado);
            }
            if (Files.exists(ARQ_ESTOQUE)) {
                estado.estoque = lerPecas(ARQ_ESTOQUE, estado.fornecedores);
            }
            if (Files.exists(ARQ_VENDAS)) {
                estado.historicoVendas = lerPecas(ARQ_VENDAS, estado.fornecedores);
            }
            recalcularSequencias(estado);
        } catch (Exception e) {
            System.out.println("Aviso ao carregar dados: " + e.getMessage());
        }
        return estado;
    }

    private static void escreverFornecedores(Path destino, List<Fornecedor> fornecedores) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO_FORNECEDORES);
        for (Fornecedor f : fornecedores) {
            linhas.add(f.gerarLinha());
        }
        Files.write(destino, linhas, StandardCharsets.UTF_8);
    }

    private static void escreverPecas(Path destino, List<Peca> pecas) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO_PECAS);
        for (Peca p : pecas) {
            linhas.add(p.gerarLinha());
        }
        Files.write(destino, linhas, StandardCharsets.UTF_8);
    }

    private static void lerFornecedores(Path origem, EstadoSistema estado) throws IOException, RegraNegocioException {
        List<String> linhas = Files.readAllLines(origem, StandardCharsets.UTF_8);
        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty()) continue;

            String[] partes = linha.split(SEP, -1);
            int id = Integer.parseInt(partes[0]);
            String nome = partes[1];
            String contato = partes[2];
            double saldo = Double.parseDouble(partes[3]);

            Fornecedor f = new Fornecedor(id, nome, contato);
            if (saldo > 0) {
                f.adicionarSaldo(saldo);
            }
            estado.fornecedores.add(f);
        }
    }

    private static ArrayList<Peca> lerPecas(Path origem, List<Fornecedor> fornecedores)
            throws IOException, RegraNegocioException, RepasseInvalidoException {
        ArrayList<Peca> lista = new ArrayList<>();
        List<String> linhas = Files.readAllLines(origem, StandardCharsets.UTF_8);

        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty()) continue;

            String[] c = linha.split(SEP, -1);
            String tipo = c[0];
            int id = Integer.parseInt(c[1]);
            String descricao = c[2];
            String categoria = c[3];
            String tamanho = c[4];
            double precoVenda = Double.parseDouble(c[5]);
            String status = c[6];

            Peca peca;
            if ("CONSIGNADA".equalsIgnoreCase(tipo)) {
                int idFornecedor = Integer.parseInt(c[7]);
                double percentualRepasse = Double.parseDouble(c[8]);
                String statusRepasse = c[9];

                Fornecedor fornecedor = buscarFornecedorPorId(fornecedores, idFornecedor);
                if (fornecedor == null) {
                    throw new RegraNegocioException("Fornecedor ID " + idFornecedor + " não encontrado para a peça " + id);
                }

                PecaConsignada pc = new PecaConsignada(id, descricao, categoria, tamanho, precoVenda, fornecedor, percentualRepasse);
                if ("Vendida".equalsIgnoreCase(status)) {
                    restaurarEstadoVendaConsignada(pc, statusRepasse);
                }
                peca = pc;
            } else {
                PecaPropria pp = new PecaPropria(id, descricao, categoria, tamanho, precoVenda);
                if ("Vendida".equalsIgnoreCase(status)) {
                    pp.registrarVenda();
                }
                peca = pp;
            }
            lista.add(peca);
        }
        return lista;
    }

    private static Fornecedor buscarFornecedorPorId(List<Fornecedor> fornecedores, int id) {
        for (Fornecedor f : fornecedores) {
            if (f.getId() == id) {
                return f;
            }
        }
        return null;
    }

    private static void restaurarEstadoVendaConsignada(PecaConsignada pc, String statusRepasse) throws RegraNegocioException, RepasseInvalidoException {
        pc.registrarVenda();
        pc.getFornecedor().abaterSaldo(pc.calcularValorFornecedor());
        if ("Pago ao Fornecedor".equalsIgnoreCase(statusRepasse)) {
            pc.quitarRepasse();
        } else {
            pc.getFornecedor().adicionarSaldo(pc.calcularValorFornecedor());
        }
    }

    private static void recalcularSequencias(EstadoSistema estado) {
        int maxForn = 0;
        for (Fornecedor f : estado.fornecedores) {
            if (f.getId() > maxForn) maxForn = f.getId();
        }
        estado.seqFornecedor = maxForn + 1;

        int maxPeca = 0;
        for (Peca p : estado.estoque) {
            if (p.getId() > maxPeca) maxPeca = p.getId();
        }
        for (Peca p : estado.historicoVendas) {
            if (p.getId() > maxPeca) maxPeca = p.getId();
        }
        estado.seqPeca = maxPeca + 1;
    }
}