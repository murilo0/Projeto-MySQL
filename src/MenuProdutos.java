
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.text.NumberFormat;
import java.util.Locale;

public class MenuProdutos {

    // Scanner para ler os dados digitados pelo usuário
    static Scanner teclado = new Scanner(System.in);

    // Objeto responsável por acessar o banco de dados
    static ProdutoDAO dao = new ProdutoDAO();

    public static void main(String[] args) {
        int opcao;

        // Repete o menu até o usuário escolher sair
        do {
            System.out.println();
            System.out.println("=== PRODUTOS — EMPRESA A ===");
            System.out.println("1-Cadastrar 2-Listar 3-Alterar 4-Excluir");
            System.out.println("5-Buscar por código 6-Estoque baixo 7-Valor do estoque 0-Sair");

            // Lê a opção escolhida
            opcao = lerInteiro("Opção: ");

            try {
                // Executa a função de acordo com a opção escolhida
                switch (opcao) {
                    case 1:
                        cadastrar();
                        break;
                    case 2:
                        listar();
                        break;
                    case 3:
                        alterar();
                        break;
                    case 4:
                        excluir();
                        break;
                    case 5:
                        buscarPorCodigo();
                        break;
                    case 6:
                        estoqueBaixo();
                        break;
                    case 7:
                        valorTotalEstoque();
                        break;
                    case 0:
                        System.out.println("Fim do programa.");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                // Mostra o erro caso aconteça algum problema com o banco
                System.out.println("Erro no banco de dados: " + e.getMessage());
            }

        } while (opcao != 0);
    }

    // Cadastra um novo produto no banco de dados
    static void cadastrar() throws SQLException {
        String codigo = lerTexto("Código: ");
        String descricao = lerTexto("Descrição: ");
        double preco = lerDecimal("Preço (R$): ");
        int estoque = lerInteiro("Estoque: ");

        // Cria o objeto Produto com os dados informados
        Produto p = new Produto(0, codigo, descricao, preco, estoque);

        // Envia o produto para o banco de dados
        dao.inserir(p);

        System.out.println("Produto cadastrado!");
    }

    // Lista todos os produtos cadastrados
    static void listar() throws SQLException {
        List<Produto> produtos = dao.listar();

        // Mostra o cabeçalho da tabela
        System.out.printf("%-4s %-9s %-28s %10s %8s%n",
                "ID", "Código", "Descrição", "Preço", "Estoque");

        // Percorre a lista e mostra cada produto
        for (Produto p : produtos) {
            System.out.printf("%-4d %-9s %-28s %10.2f %8d%n",
                    p.getId(), p.getCodigo(), p.getDescricao(),
                    p.getPreco(), p.getEstoque());
        }

        System.out.println(produtos.size() + " produto(s).");
    }

    // Busca um produto usando seu código
    static void buscarPorCodigo() throws SQLException {
        String codigo = lerTexto("Digite o código do produto: ");

        // Procura o produto no banco de dados
        Produto p = dao.buscarPorCodigo(codigo);

        // Verifica se o produto foi encontrado
        if (p == null) {
            System.out.println("Produto não encontrado.");
        } else {
            System.out.println();
            System.out.println("=== PRODUTO ENCONTRADO ===");

            // Mostra os dados do produto encontrado
            System.out.println("ID: " + p.getId());
            System.out.println("Código: " + p.getCodigo());
            System.out.println("Descrição: " + p.getDescricao());
            System.out.printf("Preço: R$ %.2f%n", p.getPreco());
            System.out.println("Estoque: " + p.getEstoque());
        }
    }

    // Altera os dados de um produto existente
    static void alterar() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String descricao = lerTexto("Nova descrição: ");
        double preco = lerDecimal("Novo preço (R$): ");
        int estoque = lerInteiro("Novo estoque: ");

        // Cria um objeto com os novos dados do produto
        Produto p = new Produto(id, "", descricao, preco, estoque);

        // Atualiza o produto e verifica se ele foi encontrado
        if (dao.atualizar(p) > 0) {
            System.out.println("Produto alterado!");
        } else {
            System.out.println("Nenhum produto com o ID " + id + ".");
        }
    }

    // Exclui um produto pelo seu ID
    static void excluir() throws SQLException {
        int id = lerInteiro("ID do produto: ");
        String resposta = lerTexto("Confirma a exclusão (S/N)? ");

        // Só exclui se o usuário confirmar
        if (resposta.equalsIgnoreCase("S")) {
            if (dao.excluir(id) > 0) {
                System.out.println("Produto excluído!");
            } else {
                System.out.println("Nenhum produto com o ID " + id + ".");
            }
        }
    }

    // Mostra os produtos que possuem estoque abaixo de um limite
    static void estoqueBaixo() throws SQLException {
        int limite = lerInteiro("Mostrar produtos com estoque abaixo de: ");

        // Busca os produtos que estão abaixo do limite informado
        List<Produto> produtos = dao.listarEstoqueBaixo(limite);

        System.out.println();
        System.out.println("=== PRODUTOS COM ESTOQUE BAIXO ===");

        // Verifica se a lista está vazia
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado abaixo desse limite.");
            return;
        }

        // Percorre e mostra os produtos encontrados
        for (Produto p : produtos) {
            System.out.printf("%-9s %-28s Estoque: %d%n",
                    p.getCodigo(), p.getDescricao(), p.getEstoque());
        }

        System.out.println(produtos.size() + " produto(s) encontrado(s).");
    }

    // Calcula e mostra o valor total dos produtos em estoque
    static void valorTotalEstoque() throws SQLException {
        double total = dao.valorTotalEstoque();

        // Formata o valor para o padrão de moeda brasileira
        NumberFormat formato = NumberFormat.getCurrencyInstance(
                new Locale("pt", "BR"));

        System.out.println("Valor total do estoque: " + formato.format(total));
    }

    // Lê um texto digitado e remove espaços do começo e do final
    static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return teclado.nextLine().trim();
    }

    // Lê um número inteiro e repete caso o usuário digite algo inválido
    static int lerInteiro(String pergunta) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(pergunta));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // Lê um número decimal aceitando vírgula ou ponto
    static double lerDecimal(String pergunta) {
        while (true) {
            try {
                return Double.parseDouble(
                        lerTexto(pergunta).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número, por exemplo 37,50.");
            }
        }
    }
}
