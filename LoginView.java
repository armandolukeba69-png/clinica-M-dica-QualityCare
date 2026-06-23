package view;

import controller.LoginController;
import model.Usuario;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtSenha;
    private JButton btnEntrar;
    private JLabel lblStatus;

    public LoginView() {
        setTitle("Clinica Medica  - Acesso ao Sistema");
        setSize(420, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        construirInterface();
    }

    private void construirInterface() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(new Color(0x1A3A5C));
        painel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("CLINICA MEDICA", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setForeground(new Color(0xF5C518));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        painel.add(titulo, gbc);

        JLabel sub = new JLabel("Sistema de Gestao", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 13));
        sub.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1; painel.add(sub, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xF5C518));
        gbc.gridy = 2; gbc.insets = new Insets(12,0,12,0);
        painel.add(sep, gbc);
        gbc.insets = new Insets(6,6,6,6);

        gbc.gridy = 3; gbc.gridwidth = 1;
        JLabel lu = new JLabel("Utilizador:");
        lu.setForeground(Color.WHITE);
        painel.add(lu, gbc);
        txtUsername = new JTextField(15);
        gbc.gridx = 1; painel.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        JLabel ls = new JLabel("Senha:");
        ls.setForeground(Color.WHITE);
        painel.add(ls, gbc);
        txtSenha = new JPasswordField(15);
        gbc.gridx = 1; painel.add(txtSenha, gbc);

        btnEntrar = new JButton("Entrar");
        btnEntrar.setBackground(new Color(0xF5C518));
        btnEntrar.setForeground(new Color(0x1A3A5C));
        btnEntrar.setFont(new Font("Arial", Font.BOLD, 14));
        btnEntrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(16,6,4,6);
        painel.add(btnEntrar, gbc);

        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setForeground(new Color(0xFF6B6B));
        gbc.gridy = 6; gbc.insets = new Insets(4,6,6,6);
        painel.add(lblStatus, gbc);

        add(painel);

        btnEntrar.addActionListener(e -> autenticar());
        txtSenha.addActionListener(e -> autenticar());
        SwingUtilities.invokeLater(() -> txtUsername.requestFocus());
    }

    private void autenticar() {
        String user = txtUsername.getText().trim();
        String senha = new String(txtSenha.getPassword());
        if (user.isEmpty() || senha.isEmpty()) {
            lblStatus.setText("Preencha o utilizador e a senha."); return;
        }
        btnEntrar.setEnabled(false);
        lblStatus.setText("A verificar...");
        LoginController ctrl = new LoginController();
        Usuario u = ctrl.autenticar(user, senha);
        if (u != null) {
            dispose();
            new MenuPrincipalView().setVisible(true);
        } else {
            lblStatus.setText("Credenciais invalidas. Tente novamente.");
            txtSenha.setText("");
            txtSenha.requestFocus();
            btnEntrar.setEnabled(true);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
