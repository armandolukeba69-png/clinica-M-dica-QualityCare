package view;

import controller.LoginController;
import model.Usuario;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal do sistema — aparece apos o login.
 * Exibe um menu lateral com os modulos disponiveis
 * conforme o perfil do utilizador logado.
 */
public class MenuPrincipalView extends JFrame {

    private JPanel painelConteudo;

    public MenuPrincipalView() {
        Usuario u = LoginController.getUsuarioLogado();
        setTitle("Clinica Medica  — " + u.getNome() + " [" + u.getPerfil() + "]");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        construirInterface();
    }

    private void construirInterface() {
        setLayout(new BorderLayout());

        // ---- CABEÇALHO ----
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(new Color(0x1A3A5C));
        cabecalho.setPreferredSize(new Dimension(0, 55));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitulo = new JLabel("CLINICA MEDICA ");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(0xF5C518));
        cabecalho.add(lblTitulo, BorderLayout.WEST);

        Usuario u = LoginController.getUsuarioLogado();
        JLabel lblUser = new JLabel("Bem-vindo(a), " + u.getNome());
        lblUser.setForeground(Color.WHITE);
        cabecalho.add(lblUser, BorderLayout.EAST);
        add(cabecalho, BorderLayout.NORTH);

        // ---- MENU LATERAL ----
        JPanel menuLateral = new JPanel();
        menuLateral.setLayout(new BoxLayout(menuLateral, BoxLayout.Y_AXIS));
        menuLateral.setBackground(new Color(0x2C4F7C));
        menuLateral.setPreferredSize(new Dimension(200, 0));
        menuLateral.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        adicionarBotaoMenu(menuLateral, "Inicio",          () -> mostrarInicio());
        adicionarBotaoMenu(menuLateral, "Pacientes",       () -> mostrarPainel(new PacienteView()));
        adicionarBotaoMenu(menuLateral, "Medicos",         () -> mostrarPainel(new MedicoView()));
        adicionarBotaoMenu(menuLateral, "Agendamentos",    () -> mostrarPainel(new ConsultaView()));

        // Prontuario apenas para Medicos e Admins
        if (!LoginController.isRecepcao()) {
            adicionarBotaoMenu(menuLateral, "Prontuarios", () -> mostrarPainel(new ProntuarioView()));
        }

        adicionarBotaoMenu(menuLateral, "Relatorios",      () -> mostrarPainel(new RelatorioView()));

        menuLateral.add(Box.createVerticalGlue());
        adicionarBotaoMenu(menuLateral, "Terminar Sessao", () -> terminarSessao());
        add(menuLateral, BorderLayout.WEST);

        // ---- CONTEUDO CENTRAL ----
        painelConteudo = new JPanel(new BorderLayout());
        painelConteudo.setBackground(new Color(0x000000));
        add(painelConteudo, BorderLayout.CENTER);

        mostrarInicio();
    }

    private void adicionarBotaoMenu(JPanel painel, String texto, Runnable acao) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0x2C4F7C));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(0x1A3A5C));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(0x2C4F7C));
            }
        });
        btn.addActionListener(e -> acao.run());
        painel.add(btn);
        painel.add(Box.createRigidArea(new Dimension(0, 4)));
    }

    private void mostrarPainel(JPanel painel) {
        painelConteudo.removeAll();
        painelConteudo.add(painel, BorderLayout.CENTER);
        painelConteudo.revalidate();
        painelConteudo.repaint();
    }

    private void mostrarInicio() {
        JPanel inicio = new JPanel(new GridBagLayout());
        inicio.setBackground(new Color(0xF4F6F8));
        JLabel msg = new JLabel("<html><center><b>Sistema de Gestao de Clinica Medica</b><br>" +
                "Universidade Kimpa Vita<br><br>Seleccione um modulo no menu lateral.</center></html>",
                SwingConstants.CENTER);
        msg.setFont(new Font("Arial", Font.PLAIN, 16));
        msg.setForeground(new Color(0x1A3A5C));
        inicio.add(msg);
        mostrarPainel(inicio);
    }

    private void terminarSessao() {
        if (JOptionPane.showConfirmDialog(this, "Pretende terminar a sessao?",
                "Confirmacao", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            LoginController.logout();
            dispose();
            new LoginView().setVisible(true);
        }
    }
}
