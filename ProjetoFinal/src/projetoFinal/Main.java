package projetoFinal;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SistemaBrecho sistema = new SistemaBrecho();
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n=== BRECHÓ GARIMPO 77 ===");
            System.out.println("1. Cadastrar");
            System.out.println("2. Operações");
            System.out.println("3. Consultas");
            System.out.println("0. Salvar e Sair");
            System.out.print("Opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
                switch (opcao) {
                    case 1:
                    	sistema.menuCadastro(scanner);
                    	break;
                    case 2:
                    	sistema.menuOperacoes(scanner);
                    	break;
                    case 3:
                    	sistema.menuConsultas(scanner);
                    	break;
                    case 0:
                    	sistema.salvarAoSair();
                    	break;
                    default:
                    	System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Informe um número válido.");
            } catch (RegraNegocioException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Erro de arquivo: " + e.getMessage());
            } catch (RepasseInvalidoException e) {
				System.out.println("Repasse inválido: " + e.getMessage());
			}
        }

        scanner.close();
        System.out.println("Sistema encerrado.");
    }
}