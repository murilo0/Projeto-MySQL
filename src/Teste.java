import java.sql.Connection;

public class Teste {

    public static void main(String[] args) {

        Connection conexao = Conexao.getConexao();

        if (conexao != null) {
            System.out.println("Tudo funcionando!");
        }
    }
}