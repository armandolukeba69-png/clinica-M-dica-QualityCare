package view;

import controller.PacienteController;
import model.Paciente;
import util.DataUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PacienteView extends JPanel {

    private final PacienteController ctrl = new PacienteController();
    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private JTextField txtPesquisa;

    private static final String[] PROVINCIAS = {
        "Bengo","Benguela","Bie","Cabinda","Cunene","Cuando Cubango",
        "Cuanza Norte","Cuanza Sul","Huambo","Huila","Kwanza Norte",
        "Kwanza Sul","Luanda","Lunda Norte","Lunda Sul","Malanje",
        "Moxico","Namibe","Uige","Zaire"
    };

    private static final String[] TIPOS_SANGUINEOS = {"A+","A-","B+","B-","AB+","AB-","O+","O-"};

    public PacienteView() {
        setLayout(new BorderLayout());
        setBackground(new Color(0xF4F6F8));
        construir();
        carregarTabela("");
    }

    private void construir() {
        // ---- CABECALHO ----
        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.setBackground(Color.WHITE);
        topo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10,16,10,16)));

        JLabel titulo = new JLabel("Gestao de Pacientes");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(new Color(0x1A3A5C));
        topo.add(titulo, BorderLayout.WEST);

        JPanel barraDir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraDir.setBackground(Color.WHITE);
        txtPesquisa = new JTextField(18);
        txtPesquisa.putClientProperty("JTextField.placeholderText", "Pesquisar por nome ou BI...");
        JButton btnPesquisar = new JButton("Pesquisar");
        JButton btnNovo = criarBotao("+ Novo Paciente", new Color(0x1A3A5C), Color.WHITE);
        barraDir.add(new JLabel("Pesquisar:"));
        barraDir.add(txtPesquisa);
        barraDir.add(btnPesquisar);
        barraDir.add(Box.createHorizontalStrut(10));
        barraDir.add(btnNovo);
        topo.add(barraDir, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        // ---- TABELA ----
        String[] colunas = {"ID","Nome","BI","Sexo","Telefone","Provincia","Tipo Sang."};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setBackground(new Color(0x1A3A5C));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionBackground(new Color(0xD6E4F0));
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // ---- RODAPE ----
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        rodape.setBackground(Color.WHITE);
        rodape.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY));
        JButton btnEditar   = criarBotao("Editar",    new Color(0x2980B9), Color.WHITE);
        JButton btnInativar = criarBotao("Inactivar", new Color(0xC0392B), Color.WHITE);
        rodape.add(btnEditar);
        rodape.add(btnInativar);
        add(rodape, BorderLayout.SOUTH);

        // ---- ACOES ----
        btnNovo.addActionListener(e -> abrirFormulario(null));
        btnPesquisar.addActionListener(e -> carregarTabela(txtPesquisa.getText()));
        txtPesquisa.addActionListener(e -> carregarTabela(txtPesquisa.getText()));
        btnEditar.addActionListener(e -> editarSelecionado());
        btnInativar.addActionListener(e -> inativarSelecionado());
    }

    private void carregarTabela(String termo) {
        modeloTabela.setRowCount(0);
        List<Paciente> lista = ctrl.pesquisar(termo);
        for (Paciente p : lista) {
            modeloTabela.addRow(new Object[]{
                p.getId(), p.getNome(), p.getBi(), p.getSexo(),
                p.getTelefone(), p.getProvincia(), p.getTipoSanguineo()
            });
        }
    }

    private void editarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this,"Seleccione um paciente."); return; }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        abrirFormulario(ctrl.buscarPorId(id));
    }

    private void inativarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) { JOptionPane.showMessageDialog(this,"Seleccione um paciente."); return; }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        if (ctrl.inativar(id)) carregarTabela(txtPesquisa.getText());
    }

    private void abrirFormulario(Paciente p) {
        boolean novo = (p == null);
        if (novo) p = new Paciente();
        final Paciente pac = p;

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                novo ? "Novo Paciente" : "Editar Paciente", true);
        dlg.setSize(520, 560);
        dlg.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16,24,16,24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5,5,5,5);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField fNome      = campo(pac.getNome());
        JTextField fBI        = campo(pac.getBi());
        JTextField fDataNasc  = campo(DataUtil.formatar(pac.getDataNascimento()));
        JComboBox<String> fSexo = new JComboBox<>(new String[]{"M","F"});
        if (pac.getSexo() != null) fSexo.setSelectedItem(pac.getSexo());
        JTextField fTelefone  = campo(pac.getTelefone());
        JTextField fEmail     = campo(pac.getEmail());
        JComboBox<String> fProv = new JComboBox<>(PROVINCIAS);
        if (pac.getProvincia() != null) fProv.setSelectedItem(pac.getProvincia());
        JTextField fMunicipio = campo(pac.getMunicipio());
        JTextField fBairro    = campo(pac.getBairro());
        JComboBox<String> fSang = new JComboBox<>(TIPOS_SANGUINEOS);
        if (pac.getTipoSanguineo() != null) fSang.setSelectedItem(pac.getTipoSanguineo());
        JTextArea fAlergias   = new JTextArea(2, 20);
        if (pac.getAlergias() != null) fAlergias.setText(pac.getAlergias());

        int linha = 0;
        adicionarCampo(form, g, linha++, "Nome completo *", fNome);
        adicionarCampo(form, g, linha++, "Bilhete de Identidade", fBI);
        adicionarCampo(form, g, linha++, "Data nasc. (dd/MM/yyyy)", fDataNasc);
        adicionarCampo(form, g, linha++, "Sexo *", fSexo);
        adicionarCampo(form, g, linha++, "Telefone (+244...)", fTelefone);
        adicionarCampo(form, g, linha++, "E-mail", fEmail);
        adicionarCampo(form, g, linha++, "Provincia *", fProv);
        adicionarCampo(form, g, linha++, "Municipio", fMunicipio);
        adicionarCampo(form, g, linha++, "Bairro", fBairro);
        adicionarCampo(form, g, linha++, "Tipo sanguineo", fSang);
        adicionarCampo(form, g, linha++, "Alergias conhecidas", new JScrollPane(fAlergias));

        JButton btnSalvar = criarBotao("Salvar", new Color(0x1A3A5C), Color.WHITE);
        g.gridx = 0; g.gridy = linha; g.gridwidth = 2;
        g.insets = new Insets(14,5,5,5);
        form.add(btnSalvar, g);

        dlg.add(new JScrollPane(form));
        btnSalvar.addActionListener(e -> {
            pac.setNome(fNome.getText().trim());
            pac.setBi(fBI.getText().trim());
            pac.setDataNascimento(DataUtil.parseData(fDataNasc.getText()));
            pac.setSexo((String) fSexo.getSelectedItem());
            pac.setTelefone(fTelefone.getText().trim());
            pac.setEmail(fEmail.getText().trim());
            pac.setProvincia((String) fProv.getSelectedItem());
            pac.setMunicipio(fMunicipio.getText().trim());
            pac.setBairro(fBairro.getText().trim());
            pac.setTipoSanguineo((String) fSang.getSelectedItem());
            pac.setAlergias(fAlergias.getText().trim());

            boolean ok = novo ? ctrl.salvar(pac) : ctrl.atualizar(pac);
            if (ok) { dlg.dispose(); carregarTabela(txtPesquisa.getText()); }
        });
        dlg.setVisible(true);
    }

    // ---- Auxiliares ----
    private JTextField campo(String valor) {
        JTextField f = new JTextField(20);
        if (valor != null) f.setText(valor);
        return f;
    }

    private void adicionarCampo(JPanel p, GridBagConstraints g, int linha, String label, Component comp) {
        g.gridx = 0; g.gridy = linha; g.gridwidth = 1; g.weightx = 0;
        p.add(new JLabel(label + ":"), g);
        g.gridx = 1; g.weightx = 1;
        p.add(comp, g);
    }

    private JButton criarBotao(String texto, Color bg, Color fg) {
        JButton b = new JButton(texto);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        return b;
    }
}
