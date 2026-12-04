
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaProdutos extends JFrame {

    JLabel lblTitulo = new JLabel("Cadastro de Produtos — Empresa A");

    JLabel lblCodigo = new JLabel("Código:");
    JTextField txtCodigo = new JTextField();

    JLabel lblDescricao = new JLabel("Descrição:");
    JTextField txtDescricao = new JTextField();

    JLabel lblPreco = new JLabel("Preço (R$):");
    JTextField txtPreco = new JTextField();

    JLabel lblEstoque = new JLabel("Estoque:");
    JTextField txtEstoque = new JTextField();

    JLabel lblPesquisa = new JLabel("Pesquisar:");
    JTextField txtPesquisa = new JTextField();

    JButton btnPesquisar = new JButton("Pesquisar");
    JButton btnSalvar = new JButton("Salvar");
    JButton btnAlterar = new JButton("Alterar");
    JButton btnExcluir = new JButton("Excluir");
    JButton btnLimpar = new JButton("Limpar");

    String[] colunas = {"ID", "Código", "Descrição", "Preço", "Estoque"};

    DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };

    JTable tabela = new JTable(modelo);
    JScrollPane rolagem = new JScrollPane(tabela);

    ProdutoDAO dao = new ProdutoDAO();
    int idSelecionado = 0;

    public TelaProdutos() {

        setTitle("Cadastro de Produtos");
        setSize(640, 450);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        lblTitulo.setBounds(20, 15, 590, 25);
        lblCodigo.setBounds(20, 55, 90, 25);
        txtCodigo.setBounds(110, 55, 120, 25);
        lblDescricao.setBounds(250, 55, 80, 25);
        txtDescricao.setBounds(330, 55, 270, 25);
        lblPreco.setBounds(20, 90, 90, 25);
        txtPreco.setBounds(110, 90, 120, 25);
        lblEstoque.setBounds(250, 90, 80, 25);
        txtEstoque.setBounds(330, 90, 120, 25);

        btnSalvar.setBounds(20, 130, 100, 30);
        btnAlterar.setBounds(130, 130, 100, 30);
        btnExcluir.setBounds(240, 130, 100, 30);
        btnLimpar.setBounds(350, 130, 100, 30);

        lblPesquisa.setBounds(20, 175, 80, 25);
        txtPesquisa.setBounds(100, 175, 350, 25);
        btnPesquisar.setBounds(460, 175, 120, 25);

        rolagem.setBounds(20, 215, 580, 165);

        add(lblTitulo);
        add(lblCodigo);
        add(txtCodigo);
        add(lblDescricao);
        add(txtDescricao);
        add(lblPreco);
        add(txtPreco);
        add(lblEstoque);
        add(txtEstoque);
        add(btnSalvar);
        add(btnAlterar);
        add(btnExcluir);
        add(btnLimpar);
        add(lblPesquisa);
        add(txtPesquisa);
        add(btnPesquisar);
        add(rolagem);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(270);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);

        btnSalvar.addActionListener(e -> salvar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        btnPesquisar.addActionListener(e -> pesquisar());

        txtPesquisa.addActionListener(e -> pesquisar());

        tabela.getSelectionModel().addListSelectionListener(e -> selecionar());

        carregarTabela();
    }

    private void carregarTabela() {
        try {
            mostrarProdutos(dao.listar());
        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void mostrarProdutos(List<Produto> produtos) {
        modelo.setRowCount(0);

        for (Produto p : produtos) {
            modelo.addRow(new Object[] {
                p.getId(),
                p.getCodigo(),
                p.getDescricao(),
                String.format("%.2f", p.getPreco()),
                p.getEstoque()
            });
        }
    }

    private void pesquisar() {
        try {
            String trecho = txtPesquisa.getText().trim();

            if (trecho.isEmpty()) {
                carregarTabela();
                return;
            }

            idSelecionado = 0;
            txtCodigo.setEditable(true);
            tabela.clearSelection();

            txtCodigo.setText("");
            txtDescricao.setText("");
            txtPreco.setText("");
            txtEstoque.setText("");

            List<Produto> produtos = dao.buscarPorDescricao(trecho);

            mostrarProdutos(produtos);

            if (produtos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum produto encontrado.");
            }

        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void selecionar() {
        int linha = tabela.getSelectedRow();

        if (linha >= 0) {
            idSelecionado = (int) modelo.getValueAt(linha, 0);

            txtCodigo.setText(modelo.getValueAt(linha, 1).toString());
            txtCodigo.setEditable(false);

            txtDescricao.setText(modelo.getValueAt(linha, 2).toString());
            txtPreco.setText(modelo.getValueAt(linha, 3).toString());
            txtEstoque.setText(modelo.getValueAt(linha, 4).toString());
        }
    }

    private Produto lerCampos() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descricao = txtDescricao.getText().trim();

            double preco = Double.parseDouble(
                txtPreco.getText().replace(",", ".")
            );

            int estoque = Integer.parseInt(txtEstoque.getText().trim());

            if (codigo.isEmpty() || descricao.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Preencha o código e a descrição."
                );

                return null;
            }

            return new Produto(idSelecionado, codigo, descricao, preco, estoque);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Preço e estoque devem ser números."
            );

            return null;
        }
    }

    private void salvar() {
        Produto p = lerCampos();

        if (p == null) return;

        try {
            dao.inserir(p);
            carregarTabela();
            limpar();

        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void alterar() {
        if (idSelecionado == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Selecione um produto na tabela."
            );

            return;
        }

        Produto p = lerCampos();

        if (p == null) return;

        try {
            dao.atualizar(p);
            carregarTabela();
            limpar();

        } catch (SQLException e) {
            mostrarErro(e);
        }
    }

    private void excluir() {
        if (idSelecionado == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Selecione um produto na tabela."
            );

            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
            this,
            "Excluir o produto " + txtCodigo.getText() + "?",
            "Confirmar",
            JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            try {
                dao.excluir(idSelecionado);
                carregarTabela();
                limpar();

            } catch (SQLException e) {
                mostrarErro(e);
            }
        }
    }

    private void limpar() {
        idSelecionado = 0;

        txtCodigo.setEditable(true);
        txtCodigo.setText("");
        txtDescricao.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtPesquisa.setText("");

        tabela.clearSelection();

        carregarTabela();

        txtCodigo.requestFocus();
    }

    private void mostrarErro(SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Erro no banco de dados:\n" + e.getMessage()
        );
    }

    public static void main(String[] args) {
        TelaProdutos tela = new TelaProdutos();
        tela.setVisible(true);
    }
}
