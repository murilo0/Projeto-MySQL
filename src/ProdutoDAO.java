
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // Insere um novo produto no banco de dados
    public void inserir(Produto p) throws SQLException {

        // Comando SQL para cadastrar um produto
        String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) VALUES (?, ?, ?, ?)";

        // Abre a conexão e prepara o comando SQL
        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Preenche os valores dos campos do comando SQL
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getEstoque());

            // Executa o cadastro no banco de dados
            ps.executeUpdate();
        }
    }

    // Retorna todos os produtos cadastrados
    public List<Produto> listar() throws SQLException {
        List<Produto> lista = new ArrayList<>();

        // Consulta os produtos ordenados pelo código
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto ORDER BY codigo";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Percorre os resultados da consulta
            while (rs.next()) {

                // Cria um objeto Produto com os dados encontrados
                Produto p = new Produto(
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("descricao"),
                    rs.getDouble("preco"),
                    rs.getInt("estoque")
                );

                // Adiciona o produto à lista
                lista.add(p);
            }
        }

        // Retorna a lista de produtos
        return lista;
    }

    // Busca um produto pelo código exato
    public Produto buscarPorCodigo(String codigo) throws SQLException {

        // Consulta o produto que possui o código informado
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto WHERE codigo = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Define o código que será pesquisado
            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                // Verifica se encontrou algum produto
                if (rs.next()) {

                    // Retorna o produto encontrado
                    return new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                    );
                }
            }
        }

        // Retorna null quando nenhum produto é encontrado
        return null;
    }

    // Busca produtos que possuem parte do texto na descrição
    public List<Produto> buscarPorDescricao(String trecho) throws SQLException {
        List<Produto> lista = new ArrayList<>();

        // LIKE permite pesquisar uma parte da descrição
        String sql = "SELECT id, codigo, descricao, preco, estoque FROM produto WHERE descricao LIKE ? ORDER BY codigo";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Os sinais % permitem encontrar o texto em qualquer posição
            ps.setString(1, "%" + trecho + "%");

            try (ResultSet rs = ps.executeQuery()) {

                // Percorre todos os produtos encontrados
                while (rs.next()) {

                    // Cria um objeto com os dados do produto
                    Produto p = new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                    );

                    // Adiciona o produto à lista
                    lista.add(p);
                }
            }
        }

        return lista;
    }

    // Lista os produtos que possuem estoque abaixo do limite informado
    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {
        List<Produto> lista = new ArrayList<>();

        // Consulta os produtos com estoque menor que o limite
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                   + "FROM produto WHERE estoque < ? ORDER BY estoque";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Define o limite de estoque da pesquisa
            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {

                // Percorre os produtos encontrados
                while (rs.next()) {

                    // Cria um objeto Produto com os dados do banco
                    Produto p = new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                    );

                    lista.add(p);
                }
            }
        }

        return lista;
    }

    // Calcula o valor total de todos os produtos em estoque
    public double valorTotalEstoque() throws SQLException {

        // Multiplica o preço pela quantidade de cada produto e soma os resultados
        String sql = "SELECT SUM(preco * estoque) AS total FROM produto";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Retorna o valor total calculado pelo MySQL
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }

        // Retorna zero caso não exista resultado
        return 0;
    }

    // Atualiza a descrição, o preço e o estoque de um produto
    public int atualizar(Produto p) throws SQLException {

        // Atualiza os dados do produto que possui o ID informado
        String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ? WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Define os novos valores
            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getId());

            // Executa a alteração e retorna a quantidade de linhas afetadas
            return ps.executeUpdate();
        }
    }

    // Exclui um produto pelo seu ID
    public int excluir(int id) throws SQLException {

        // Comando SQL para remover o produto
        String sql = "DELETE FROM produto WHERE id = ?";

        try (Connection con = Conexao.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // Define o ID do produto que será excluído
            ps.setInt(1, id);

            // Executa a exclusão e retorna a quantidade de linhas afetadas
            return ps.executeUpdate();
        }
    }
}
