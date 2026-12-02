import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {

    public static Connection getConexao() {

        try {
            String url = "jdbc:mysql://localhost:3306/empresa_a";
            String usuario = "root";
            String senha = "root";

            Connection conexao = DriverManager.getConnection(url, usuario, senha);

            System.out.println("Conectado ao MySQL!");

            return conexao;

        } catch (SQLException erro) {

            System.out.println("Erro ao conectar: " + erro.getMessage());

            return null;
        }
    }
}
