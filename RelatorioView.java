package view;

import controller.ConsultaController;
import model.Consulta;
import util.DataUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioView extends JPanel {

    private final ConsultaController ctrl = new ConsultaController();
    private JPanel painelRelatorio;

    public RelatorioView() {
        setLayout(new BorderLayout());
        setBackground(new Color(0xF4F6F8));
        construir();
    }

    private void construir() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Color.WHITE);
        topo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10,16,10,16)));
        JLabel titulo = new JLabel("Relatorios Gerenciais");
        titulo.setFont(new Font("Arial",Font.BOLD,16));
        titulo.setForeground(new Color(0x1A3A5C));
        topo.add(titulo, BorderLayout.WEST);
        add(topo, BorderLayout.NORTH);

        // Botoes de seleccao de relatorio
        JPanel botoesRelatorio = new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));
        botoesRelatorio.setBackground(new Color(0xFFFFFF));
        botoesRelatorio.setBorder(BorderFactory.createTitledBorder("Seleccionar Relatorio"));

        JButton btnConsultasMedico  = criarBotao("Consultas por Medico",  new Color(0x2980B9), Color.blue);
        JButton btnPacientesAtivos  = criarBotao("Pacientes Activos",     new Color(0x27AE60), Color.blue);
        JButton btnResumoDiario     = criarBotao("Resumo Diario",         new Color(0x8E44AD), Color.blue);
        JButton btnReceitas         = criarBotao("Receitas (Kz)",         new Color(0xE67E22), Color.blue);

        botoesRelatorio.add(btnConsultasMedico);
        botoesRelatorio.add(btnPacientesAtivos);
        botoesRelatorio.add(btnResumoDiario);
        botoesRelatorio.add(btnReceitas);
        add(botoesRelatorio, BorderLayout.NORTH);

        // area onde o relatorio e mostrado
        painelRelatorio = new JPanel(new BorderLayout());
        painelRelatorio.setBackground(Color.WHITE);
        painelRelatorio.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        add(painelRelatorio, BorderLayout.CENTER);

        // instrucao inicial
        JLabel lblInstrucao = new JLabel("Seleccione um relatorio acima para visualizar.", SwingConstants.CENTER);
        lblInstrucao.setFont(new Font("Arial",Font.PLAIN,14));
        lblInstrucao.setForeground(Color.GRAY);
        painelRelatorio.add(lblInstrucao, BorderLayout.CENTER);

        btnConsultasMedico.addActionListener(e -> relatorioConsultasPorMedico());
        btnPacientesAtivos.addActionListener(e -> relatorioPacientesAtivos());
        btnResumoDiario.addActionListener(e -> relatorioResumoDiario());
        btnReceitas.addActionListener(e -> relatorioReceitas());
    }

    private void relatorioConsultasPorMedico() {
        List<Consulta> todas = ctrl.listarTodas();
        Map<String, Long> porMedico = todas.stream()
            .collect(Collectors.groupingBy(c -> c.getNomeMedico() != null ? c.getNomeMedico() : "Desconhecido",
                     Collectors.counting()));

        String[] cols = {"Medico","Total de Consultas"};
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        porMedico.forEach((med, total) -> modelo.addRow(new Object[]{med, total}));
        mostrarTabela("Consultas por Medico", modelo);
    }

    private void relatorioPacientesAtivos() {
        // Conta pacientes com pelo menos uma consulta
        List<Consulta> todas = ctrl.listarTodas();
        long total = todas.stream()
            .map(Consulta::getNomePaciente)
            .distinct().count();
        mostrarMensagem("Pacientes com consultas registadas: " + total);
    }

    private void relatorioResumoDiario() {
        List<Consulta> todas = ctrl.listarTodas();
        long agendadas  = todas.stream().filter(c->"AGENDADA".equals(c.getStatus())).count();
        long confirmadas= todas.stream().filter(c->"CONFIRMADA".equals(c.getStatus())).count();
        long realizadas = todas.stream().filter(c->"REALIZADA".equals(c.getStatus())).count();
        long canceladas = todas.stream().filter(c->"CANCELADA".equals(c.getStatus())).count();
        mostrarMensagem("<html><b>Resumo Geral de Consultas</b><br><br>" +
            "Agendadas: " + agendadas + "<br>" +
            "Confirmadas: " + confirmadas + "<br>" +
            "Realizadas: " + realizadas + "<br>" +
            "Canceladas: " + canceladas + "<br><br>" +
            "<b>Total: " + todas.size() + "</b></html>");
    }

    private void relatorioReceitas() {
        List<Consulta> todas = ctrl.listarTodas();
        double totalKz = todas.stream()
            .filter(c -> "REALIZADA".equals(c.getStatus()))
            .mapToDouble(Consulta::getValorKz).sum();
        mostrarMensagem("<html><b>Total de Receitas (consultas realizadas)</b><br><br>" +
            "<span style='font-size:18px'>" + DataUtil.formatarKwanza(totalKz) + "</span></html>");
    }

    private void mostrarTabela(String titulo, DefaultTableModel modelo) {
        painelRelatorio.removeAll();
        JTable t = new JTable(modelo);
        t.setRowHeight(28); t.setFont(new Font("Arial",Font.PLAIN,13));
        t.getTableHeader().setFont(new Font("Arial",Font.BOLD,13));
        t.getTableHeader().setBackground(new Color(0x1A3A5C));
        t.getTableHeader().setForeground(Color.WHITE);
        JLabel lbl = new JLabel(titulo, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial",Font.BOLD,15));
        lbl.setForeground(new Color(0x1A3A5C));
        lbl.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        painelRelatorio.add(lbl, BorderLayout.NORTH);
        painelRelatorio.add(new JScrollPane(t), BorderLayout.CENTER);
        painelRelatorio.revalidate(); painelRelatorio.repaint();
    }

    private void mostrarMensagem(String html) {
        painelRelatorio.removeAll();
        JLabel lbl = new JLabel("<html>" + html + "</html>", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial",Font.PLAIN,15));
        lbl.setForeground(new Color(0x1A3A5C));
        painelRelatorio.add(lbl, BorderLayout.CENTER);
        painelRelatorio.revalidate(); painelRelatorio.repaint();
    }

    private JButton criarBotao(String t, Color bg, Color fg) {
        JButton b=new JButton(t); b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Arial",Font.BOLD,13)); b.setCursor(new Cursor(Cursor.HAND_CURSOR)); b.setFocusPainted(false); return b;
    }
}
