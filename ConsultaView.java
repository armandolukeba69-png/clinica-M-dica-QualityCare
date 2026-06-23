package view;

import controller.ConsultaController;
import controller.MedicoController;
import controller.PacienteController;
import model.Consulta;
import model.Medico;
import model.Paciente;
import util.DataUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class ConsultaView extends JPanel {

    private final ConsultaController ctrl    = new ConsultaController();
    private final PacienteController ctrlPac = new PacienteController();
    private final MedicoController   ctrlMed = new MedicoController();
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    public ConsultaView() {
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
        JLabel titulo = new JLabel("Agendamentos de Consultas");
        titulo.setFont(new Font("Arial",Font.BOLD,16));
        titulo.setForeground(new Color(0x1A3A5C));
        topo.add(titulo, BorderLayout.WEST);
        JButton btnNovo = criarBotao("+ Nova Consulta", new Color(0x1A3A5C), Color.WHITE);
        topo.add(btnNovo, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);

        String[] cols = {"ID","Paciente","Medico","Data/Hora","Motivo","Status","Valor (Kz)"};
        modeloTabela = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("Arial",Font.PLAIN,13));
        tabela.getTableHeader().setFont(new Font("Arial",Font.BOLD,13));
        tabela.getTableHeader().setBackground(new Color(0x1A3A5C));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionBackground(new Color(0xFFF4EB));
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,8));
        rodape.setBackground(Color.WHITE);
        rodape.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Color.LIGHT_GRAY));
        JButton btnCancelar  = criarBotao("Cancelar Consulta",  new Color(0xC0392B), Color.WHITE);
        JButton btnRealizada = criarBotao("Marcar Realizada",   new Color(0x27AE60), Color.WHITE);
        rodape.add(btnCancelar); rodape.add(btnRealizada);
        add(rodape, BorderLayout.SOUTH);

        btnNovo.addActionListener(e -> abrirFormulario(null));
        btnCancelar.addActionListener(e -> cancelarSelecionada());
        btnRealizada.addActionListener(e -> marcarRealizadaSelecionada());
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Consulta c : ctrl.listarTodas()) {
            modeloTabela.addRow(new Object[]{
                c.getId(), c.getNomePaciente(), c.getNomeMedico(),
                DataUtil.formatar(c.getDataHora()), c.getMotivo(),
                c.getStatus(), DataUtil.formatarKwanza(c.getValorKz())
            });
        }
    }

    private void cancelarSelecionada() {
        int l = tabela.getSelectedRow();
        if (l < 0) { JOptionPane.showMessageDialog(this,"Seleccione uma consulta."); return; }
        if (ctrl.cancelar((int) modeloTabela.getValueAt(l,0))) carregarTabela();
    }

    private void marcarRealizadaSelecionada() {
        int l = tabela.getSelectedRow();
        if (l < 0) { JOptionPane.showMessageDialog(this,"Seleccione uma consulta."); return; }
        if (ctrl.marcarRealizada((int) modeloTabela.getValueAt(l,0))) {
            JOptionPane.showMessageDialog(this,"Consulta marcada como realizada!");
            carregarTabela();
        }
    }

    private void abrirFormulario(Consulta c) {
        boolean novo = (c == null);
        if (novo) c = new Consulta();
        final Consulta con = c;

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Agendar Consulta", true);
        dlg.setSize(480, 380);
        dlg.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16,24,16,24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets=new Insets(6,5,6,5); g.fill=GridBagConstraints.HORIZONTAL;

        // ComboBox de pacientes
        List<Paciente> pacientes = ctrlPac.listarTodos();
        JComboBox<Paciente> cbPac = new JComboBox<>(pacientes.toArray(new Paciente[0]));

        // ComboBox de medicos
        List<Medico> medicos = ctrlMed.listarTodos();
        JComboBox<Medico> cbMed = new JComboBox<>(medicos.toArray(new Medico[0]));

        JTextField fData   = campo("dd/MM/yyyy HH:mm");
        JTextField fMotivo = campo(con.getMotivo());
        JTextField fValor  = campo(con.getValorKz() > 0 ? String.valueOf(con.getValorKz()) : "5000");

        int linha = 0;
        adicionarCampo(form, g, linha++, "Paciente *", cbPac);
        adicionarCampo(form, g, linha++, "Medico *", cbMed);
        adicionarCampo(form, g, linha++, "Data/Hora *  (dd/MM/yyyy HH:mm)", fData);
        adicionarCampo(form, g, linha++, "Motivo da consulta", fMotivo);
        adicionarCampo(form, g, linha++, "Valor (Kz)", fValor);

        JLabel lblInfo = new JLabel("<html><small>Horario de funcionamento: 07:00 - 20:00</small></html>");
        lblInfo.setForeground(Color.GRAY);
        g.gridx=0; g.gridy=linha++; g.gridwidth=2; form.add(lblInfo,g);

        JButton btnSalvar = criarBotao("Agendar", new Color(0x1A3A5C), Color.WHITE);
        g.gridy=linha; g.insets=new Insets(14,5,5,5); form.add(btnSalvar,g);

        dlg.add(new JScrollPane(form));
        btnSalvar.addActionListener(e -> {
            Paciente pac = (Paciente) cbPac.getSelectedItem();
            Medico   med = (Medico)   cbMed.getSelectedItem();
            if (pac == null || med == null) { JOptionPane.showMessageDialog(dlg,"Seleccione paciente e medico."); return; }
            LocalDateTime dt = DataUtil.parseDateTime(fData.getText());
            if (dt == null) { JOptionPane.showMessageDialog(dlg,"Data/hora invalida. Use o formato dd/MM/yyyy HH:mm"); return; }
            con.setPacienteId(pac.getId());
            con.setMedicoId(med.getId());
            con.setDataHora(dt);
            con.setMotivo(fMotivo.getText().trim());
            try { con.setValorKz(Double.parseDouble(fValor.getText().trim())); } catch(NumberFormatException ex){ con.setValorKz(5000); }
            boolean ok = novo ? ctrl.agendar(con) : ctrl.atualizar(con);
            if (ok) { dlg.dispose(); carregarTabela(); }
        });
        dlg.setVisible(true);
    }

    private JTextField campo(String v) { JTextField f=new JTextField(20); if(v!=null) f.setText(v); return f; }
    private void adicionarCampo(JPanel p, GridBagConstraints g, int linha, String label, Component comp) {
        g.gridx=0; g.gridy=linha; g.gridwidth=1; g.weightx=0; p.add(new JLabel(label+":"),g);
        g.gridx=1; g.weightx=1; p.add(comp,g);
    }
    private JButton criarBotao(String t, Color bg, Color fg) {
        JButton b=new JButton(t); b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Arial",Font.BOLD,13)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setFocusPainted(false); return b;
    }
}
