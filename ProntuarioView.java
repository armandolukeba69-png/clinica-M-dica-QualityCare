package view;

import controller.ProntuarioController;
import controller.ConsultaController;
import model.Consulta;
import model.Prontuario;
import util.DataUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProntuarioView extends JPanel {

    private final ProntuarioController ctrl     = new ProntuarioController();
    private final ConsultaController   ctrlCon  = new ConsultaController();
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public ProntuarioView() {
        setLayout(new BorderLayout());
        setBackground(new Color(0xF4F6F8));
        construir();
        carregarTabela();
    }

    private void construir() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Color.WHITE);
        topo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10,16,10,16)));
        JLabel titulo = new JLabel("Prontuarios Electronicos");
        titulo.setFont(new Font("Arial",Font.BOLD,16));
        titulo.setForeground(new Color(0x1A3A5C));
        topo.add(titulo, BorderLayout.WEST);
        JButton btnNovo = criarBotao("+ Novo Prontuario", new Color(0x1A3A5C), Color.WHITE);
        topo.add(btnNovo, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        String[] cols = {"ID","Paciente","Medico","Data Consulta","Diagnostico"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("Arial",Font.PLAIN,13));
        tabela.getTableHeader().setFont(new Font("Arial",Font.BOLD,13));
        tabela.getTableHeader().setBackground(new Color(0x1A3A5C));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionBackground(new Color(0xD6E4F0));
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton btnVer = criarBotao("Ver Detalhe", new Color(0x2980B9), Color.WHITE);
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,8));
        rodape.setBackground(Color.WHITE);
        rodape.add(btnVer);
        add(rodape, BorderLayout.SOUTH);

        btnNovo.addActionListener(e -> abrirFormulario());
        btnVer.addActionListener(e -> verDetalhe());
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        // Carrega prontuarios de todas as consultas realizadas (simplificado)
        for (Consulta c : ctrlCon.listarTodas()) {
            if ("REALIZADA".equals(c.getStatus())) {
                Prontuario p = ctrl.buscarPorConsulta(c.getId());
                if (p != null) {
                    String diag = p.getDiagnostico();
                    if (diag != null && diag.length() > 40) diag = diag.substring(0,40) + "...";
                    modeloTabela.addRow(new Object[]{
                        p.getId(), c.getNomePaciente(), c.getNomeMedico(),
                        DataUtil.formatar(c.getDataHora()), diag
                    });
                }
            }
        }
    }

    private void abrirFormulario() {
        // Busca consultas realizadas sem prontuario
        List<Consulta> realizadas = ctrlCon.listarTodas().stream()
            .filter(c -> "REALIZADA".equals(c.getStatus()))
            .filter(c -> ctrl.buscarPorConsulta(c.getId()) == null)
            .toList();

        if (realizadas.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Nao ha consultas realizadas sem prontuario.");
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Novo Prontuario", true);
        dlg.setSize(520, 420);
        dlg.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16,24,16,24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(7,5,7,5); g.fill=GridBagConstraints.HORIZONTAL;

        JComboBox<Consulta> cbCon = new JComboBox<>(realizadas.toArray(new Consulta[0]));
        JTextArea fDiag = new JTextArea(4,20);
        JTextArea fPresc = new JTextArea(4,20);
        JTextArea fObs  = new JTextArea(3,20);

        int linha=0;
        adicionarCampo(form,g,linha++,"Consulta (Realizada) *", cbCon);
        adicionarCampo(form,g,linha++,"Diagnostico *", new JScrollPane(fDiag));
        adicionarCampo(form,g,linha++,"Prescricao / Medicamentos", new JScrollPane(fPresc));
        adicionarCampo(form,g,linha++,"Observacoes Clinicas", new JScrollPane(fObs));

        JButton btnSalvar = criarBotao("Salvar Prontuario", new Color(0x1A3A5C), Color.WHITE);
        g.gridx=0; g.gridy=linha; g.gridwidth=2; g.insets=new Insets(14,5,5,5);
        form.add(btnSalvar,g);

        dlg.add(new JScrollPane(form));
        btnSalvar.addActionListener(e -> {
            Consulta sel = (Consulta) cbCon.getSelectedItem();
            if (sel == null) return;
            Prontuario p = new Prontuario(sel.getId(), fDiag.getText().trim(),
                    fPresc.getText().trim(), fObs.getText().trim());
            if (ctrl.salvar(p)) { dlg.dispose(); carregarTabela(); }
        });
        dlg.setVisible(true);
    }

    private void verDetalhe() {
        int l = tabela.getSelectedRow();
        if (l < 0) { JOptionPane.showMessageDialog(this,"Seleccione um prontuario."); return; }
        // Mostra detalhes numa janela de texto simples
        String paciente = (String) modeloTabela.getValueAt(l,1);
        String medico   = (String) modeloTabela.getValueAt(l,2);
        String data     = (String) modeloTabela.getValueAt(l,3);
        String diag     = (String) modeloTabela.getValueAt(l,4);
        JOptionPane.showMessageDialog(this,
            "Paciente: " + paciente + "\nMedico: " + medico +
            "\nData: " + data + "\nDiagnostico: " + diag,
            "Detalhe do Prontuario", JOptionPane.INFORMATION_MESSAGE);
    }

    private void adicionarCampo(JPanel p, GridBagConstraints g, int linha, String label, Component comp) {
        g.gridx=0; g.gridy=linha; g.gridwidth=1; g.weightx=0; p.add(new JLabel(label+":"),g);
        g.gridx=1; g.weightx=1; p.add(comp,g);
    }
    private JButton criarBotao(String t, Color bg, Color fg) {
        JButton b=new JButton(t); b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Arial",Font.BOLD,13)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setFocusPainted(false); return b;
    }
}
