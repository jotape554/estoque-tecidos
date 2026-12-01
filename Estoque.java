import java.io.File;
import java.io.FileNotFoundException;
import java.util.Formatter;
import java.util.FormatterClosedException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/*
 * Controle de Estoque de Tecidos - Casa Popular Tecidos
 * Projeto AED (Algoritmos)
 * Aluno: Joao Pedro Dias
 *
 * O programa cadastra, lista, busca e remove tecidos do estoque.
 * A loja vende por metro, entao o estoque e guardado em metros.
 * Quando um tecido tem menos de 30 metros, o programa avisa estoque baixo.
 *
 * Os dados ficam guardados no arquivo estoque.txt, uma linha por tecido:
 * codigo tipo metros preco_por_metro
 * Exemplo: 1 Algodao 85,50 12,90
 */
public class Estoque {
    private static Formatter arqSaida;
    private static Scanner arqEnt;
    private static Scanner teclado = new Scanner(System.in);

    private static String[] tiposTecido = {"Algodao", "Malha", "Viscose"};

    private static double limiteBaixo = 30;

    private static int max = 100;
    private static int[] codigos = new int[max];
    private static String[] tipos = new String[max];
    private static double[] metros = new double[max];
    private static double[] precos = new double[max];
    private static int total = 0;

    public static void main(String[] args) {
        abreArqLeitura();
        leRegistros();
        fechaArqLeit();

        menu();

        abreArqEscrita();
        gravaRegistros();
        fechaArqEsc();

        teclado.close();
    }

    public static void abreArqEscrita() {
        try {
            arqSaida = new Formatter("estoque.txt");
        }
        catch (SecurityException securityException) {
            System.err.println("Permissao de Escrita Negado. Fechando...");
            System.exit(1);
        }
        catch (FileNotFoundException fileNotFoundException) {
            System.err.println("Erro ao abrir o arquivo. Fechando...");
            System.exit(1);
        }
    }

    public static void abreArqLeitura() {
        try {
            arqEnt = new Scanner(new File("estoque.txt"));
        }
        catch (FileNotFoundException fileNotFoundException) {
            System.out.println("Arquivo estoque.txt ainda nao existe. Comecando com estoque vazio.");
        }
    }

    public static void leRegistros() {
        if (arqEnt != null) {
            try {
                while (arqEnt.hasNext() && total < max) {
                    codigos[total] = arqEnt.nextInt();
                    tipos[total] = arqEnt.next();
                    metros[total] = arqEnt.nextDouble();
                    precos[total] = arqEnt.nextDouble();
                    total++;
                }
            }
            catch (NoSuchElementException elementException) {
                System.err.println("Arquivo corrompido");
                arqEnt.close();
                System.exit(1);
            }
            catch (IllegalStateException stateException) {
                System.err.println("Erro na leitura do arquivo");
                System.exit(1);
            }
        }
    }

    public static void gravaRegistros() {
        try {
            for (int i = 0; i < total; i++) {
                arqSaida.format("%d %s %.2f %.2f\n", codigos[i], tipos[i], metros[i], precos[i]);
            }
        }
        catch (FormatterClosedException formatterClosedException) {
            System.err.println("Erro de escrita no arquivo.");
        }
    }

    public static void fechaArqEsc() {
        if (arqSaida != null)
            arqSaida.close();
    }

    public static void fechaArqLeit() {
        if (arqEnt != null) {
            arqEnt.close();
        }
    }

    public static void menu() {
        int opcao = -1;

        do {
            System.out.println();
            System.out.println("===== ESTOQUE DE TECIDOS =====");
            System.out.println("1 - Cadastrar tecido");
            System.out.println("2 - Listar estoque");
            System.out.println("3 - Buscar por tipo de tecido");
            System.out.println("4 - Remover tecido");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opcao: ");

            try {
                opcao = teclado.nextInt();
                teclado.nextLine();

                switch (opcao) {
                    case 1:
                        cadastraTecido();
                        break;
                    case 2:
                        listaEstoque();
                        break;
                    case 3:
                        buscaTecido();
                        break;
                    case 4:
                        removeTecido();
                        break;
                    case 0:
                        System.out.println("Salvando e saindo...");
                        break;
                    default:
                        System.out.println("Opcao invalida. Escolha de 0 a 4.");
                }
            }
            catch (NoSuchElementException elementException) {
                System.err.println("Entrada invalida. Digite novamente.");
                teclado.nextLine();
            }
        } while (opcao != 0);
    }

    public static int procuraCodigo(int codigo) {
        int posicao = -1;
        for (int i = 0; i < total; i++) {
            if (codigos[i] == codigo) {
                posicao = i;
            }
        }
        return posicao;
    }

    public static void mostraTipos() {
        for (int i = 0; i < tiposTecido.length; i++) {
            System.out.println((i + 1) + " - " + tiposTecido[i]);
        }
    }

    public static void cadastraTecido() {
        if (total == max) {
            System.out.println("Estoque cheio! Nao cabe mais nenhum tecido.");
        } else {
            System.out.print("Codigo do tecido: ");
            int codigo = teclado.nextInt();

            if (procuraCodigo(codigo) != -1) {
                teclado.nextLine();
                System.out.println("Ja existe um tecido com esse codigo.");
            } else {
                mostraTipos();
                System.out.print("Escolha o tipo de tecido: ");
                int escolha = teclado.nextInt();

                if (escolha < 1 || escolha > tiposTecido.length) {
                    teclado.nextLine();
                    System.out.println("Tipo invalido. Escolha de 1 a " + tiposTecido.length + ".");
                } else {
                    System.out.print("Metros em estoque (ex: 45,5): ");
                    double qtdMetros = teclado.nextDouble();
                    System.out.print("Preco por metro (ex: 12,90): ");
                    double preco = teclado.nextDouble();
                    teclado.nextLine();

                    if (qtdMetros < 0 || preco < 0) {
                        System.out.println("Metros e preco nao podem ser negativos.");
                    } else {
                        codigos[total] = codigo;
                        tipos[total] = tiposTecido[escolha - 1];
                        metros[total] = qtdMetros;
                        precos[total] = preco;
                        total++;
                        System.out.println("Tecido cadastrado com sucesso!");
                        if (qtdMetros < limiteBaixo) {
                            System.out.println("Atencao: esse tecido ja entrou com estoque baixo.");
                        }
                    }
                }
            }
        }
    }

    public static void listaEstoque() {
        if (total == 0) {
            System.out.println("Nenhum tecido cadastrado.");
        } else {
            double valorTotal = 0;
            int qtdBaixo = 0;
            System.out.printf("%-8s %-10s %10s %14s  %s\n", "Codigo", "Tipo", "Metros", "Preco/metro", "Situacao");
            for (int i = 0; i < total; i++) {
                String situacao;
                if (metros[i] < limiteBaixo) {
                    situacao = "ESTOQUE BAIXO";
                    qtdBaixo++;
                } else {
                    situacao = "ok";
                }
                System.out.printf("%-8d %-10s %10.2f %14.2f  %s\n", codigos[i], tipos[i], metros[i], precos[i], situacao);
                valorTotal = valorTotal + metros[i] * precos[i];
            }
            System.out.printf("Valor total do estoque: R$ %.2f\n", valorTotal);
            if (qtdBaixo > 0) {
                System.out.printf("ATENCAO: %d tecido(s) com menos de %.0f metros.\n", qtdBaixo, limiteBaixo);
            }
        }
    }

    public static void buscaTecido() {
        mostraTipos();
        System.out.print("Escolha o tipo que deseja buscar: ");
        int escolha = teclado.nextInt();
        teclado.nextLine();

        if (escolha < 1 || escolha > tiposTecido.length) {
            System.out.println("Tipo invalido. Escolha de 1 a " + tiposTecido.length + ".");
        } else {
            String tipoBuscado = tiposTecido[escolha - 1];
            double somaMetros = 0;
            boolean achou = false;

            for (int i = 0; i < total; i++) {
                if (tipos[i].equals(tipoBuscado)) {
                    if (!achou) {
                        System.out.printf("%-8s %-10s %10s %14s\n", "Codigo", "Tipo", "Metros", "Preco/metro");
                    }
                    System.out.printf("%-8d %-10s %10.2f %14.2f\n", codigos[i], tipos[i], metros[i], precos[i]);
                    somaMetros = somaMetros + metros[i];
                    achou = true;
                }
            }

            if (!achou) {
                System.out.println("Nenhum tecido desse tipo no estoque.");
            } else {
                System.out.printf("Total de %s em estoque: %.2f metros\n", tipoBuscado, somaMetros);
            }
        }
    }

    public static void removeTecido() {
        System.out.print("Codigo do tecido que deseja remover: ");
        int codigo = teclado.nextInt();
        teclado.nextLine();

        int posicao = procuraCodigo(codigo);
        if (posicao == -1) {
            System.out.println("Tecido nao encontrado.");
        } else {
            for (int i = posicao; i < total - 1; i++) {
                codigos[i] = codigos[i + 1];
                tipos[i] = tipos[i + 1];
                metros[i] = metros[i + 1];
                precos[i] = precos[i + 1];
            }
            total--;
            System.out.println("Tecido removido com sucesso!");
        }
    }
}
