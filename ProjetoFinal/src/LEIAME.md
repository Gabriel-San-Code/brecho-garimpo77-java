# Brechó Garimpo 77 — Sistema de Gestão

Sistema de CMD em Java para gestão de estoque, fornecedores, vendas e repasses de consignação do **Brechó Garimpo 77**, desenvolvido com foco em Programação Orientada a Objetos (POO).

## Funcionalidades do Programa

O menu principal é organizado por categorias para facilitar a navegação:

### 1. Cadastrar
* **Fornecedor:** Cadastra fornecedores com nome e contato, gerando ID sequencial e controlando saldo a receber.
* **Peça:** Cadastra peças com descrição, categoria, tamanho e preço de venda. A pergunta **"Peça consignada? (S/N)"** define se a instância será:
  * **Peça Própria (`PecaPropria`):** 100% do valor da venda fica para o brechó.
  * **Peça Consignada (`PecaConsignada`):** Vincula um fornecedor cadastrado e um percentual de repasse, calculando automaticamente o valor do fornecedor e a comissão do brechó na venda.

### 2. Operações
* **Registrar Venda:** Lista peças disponíveis, valida o status da peça, marca como vendida, adiciona ao histórico de vendas e atualiza o saldo a receber do fornecedor (somente peças consignadas).
* **Extrato e Repasses de Fornecedor:** Exibe as peças consignadas vendidas do fornecedor selecionado, o status de cada repasse (`Pendente` ou `Pago ao Fornecedor`), o saldo pendente total e permite quitar repasses pendentes.

### 3. Consultas
* **Listar Todo o Estoque:** Mostra todas as peças cadastradas no estoque e o total de itens.
* **Buscar / Filtrar Peças:** Filtra peças por **categoria**, **tamanho** ou **status**.
* **Histórico de Vendas:** Lista todas as vendas registradas e calcula o valor total acumulado.

### 4. Persistência em Arquivos (`dados/`)
* Ao iniciar e ao sair (opção `0. Salvar e Sair`), o sistema cria automaticamente a pasta `dados/` (caso ainda não exista) e lê/grava os arquivos:
  * `dados/fornecedores.csv`
  * `dados/estoque.csv`
  * `dados/vendas.csv`

## Uso Responsável de IA Generativa
* A inteligência artificial generativa foi utilizada como **ferramenta de apoio acadêmico** ao longo do desenvolvimento deste projeto, auxiliando na discussão de estrutura de classes, revisão de regras de negócio, simplificação da persistência em arquivos e organização do código. `Todas as decisões, adaptações e testes do sistema foram revisados e validados` para garantir alinhamento com os requisitos da disciplina e domínio do código entregue.

## Como Compilar e Executar

Importar arquivos .java para a IDE **(Preferencialmente Eclipse IDE)** e executar o `Main.java`.

*Ou*

Na pasta dos arquivos-fonte `.java`:

```bash
javac projetoFinal/*.java
java projetoFinal.Main