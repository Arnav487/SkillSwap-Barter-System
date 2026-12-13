package com.skillswap.ui;

import com.skillswap.dao.UserDAO;
import com.skillswap.model.User;
import com.skillswap.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Modern, responsive Login screen for SkillSwap.
 */
public class LoginForm extends JFrame {

    private ModernTextField emailField;
    private ModernPasswordField passwordField;
    private JCheckBox showPasswordCheckBox;
    private JLabel errorLabel;

    public LoginForm() {
        setTitle("SkillSwap - Sign In");
        setSize(960, 590);
        setMinimumSize(new Dimension(860, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main split container
        JPanel mainContainer = new JPanel(new GridLayout(1, 2));
        mainContainer.setBackground(UITheme.BG_MAIN);

        // Left Branding Panel
        mainContainer.add(createBrandingPanel());

        // Right Login Form Panel
        mainContainer.add(createLoginFormPanel());

        setContentPane(mainContainer);
        setVisible(true);
    }

    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableAntiAliasing(g2);
                // Gradient background from Indigo to Deep Violet
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(79, 70, 229),
                        getWidth(), getHeight(), new Color(49, 46, 129)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Subtle decorative background circles
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(-60, -60, 260, 260);
                g2.fillOval(getWidth() - 140, getHeight() - 140, 280, 280);

                g2.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(44, 38, 44, 38));

        // App Icon / Logo Badge
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        JComponent logoBadge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableAntiAliasing(g2);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(255, 255, 255, 90));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                // Draw clean vector arrows
                IconPainter.drawSwapArrows(g2, 13, 14, 22, Color.WHITE);
                g2.dispose();
            }
        };
        logoBadge.setPreferredSize(new Dimension(50, 50));
        logoRow.add(logoBadge);

        // App Title
        JLabel appTitle = new JLabel("SkillSwap");
        appTitle.setFont(UITheme.FONT_HERO);
        appTitle.setForeground(Color.WHITE);

        // Tagline
        JLabel tagline = new JLabel("Peer-to-Peer Skill Barter System");
        tagline.setFont(UITheme.FONT_SUBTITLE);
        tagline.setForeground(new Color(224, 231, 255));

        // Description
        JLabel desc = new JLabel("<html><body style='width: 310px;'>Trade knowledge without money. Connect with peers who need what you know and teach what you want to learn.</body></html>");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(new Color(199, 210, 254));

        // Features list
        JPanel featureList = new JPanel();
        featureList.setLayout(new BoxLayout(featureList, BoxLayout.Y_AXIS));
        featureList.setOpaque(false);
        featureList.add(createFeatureItem("Reciprocal skill matching"));
        featureList.add(Box.createVerticalStrut(12));
        featureList.add(createFeatureItem("Community skill directory"));
        featureList.add(Box.createVerticalStrut(12));
        featureList.add(createFeatureItem("In-Person, Hybrid & Online swaps"));

        panel.add(logoRow);
        panel.add(Box.createVerticalStrut(16));
        panel.add(appTitle);
        panel.add(Box.createVerticalStrut(6));
        panel.add(tagline);
        panel.add(Box.createVerticalStrut(12));
        panel.add(desc);
        panel.add(Box.createVerticalStrut(24));
        panel.add(featureList);
        panel.add(Box.createVerticalGlue());

        JLabel footerNote = new JLabel("Academic Lab Edition • SET Project");
        footerNote.setFont(UITheme.FONT_SMALL);
        footerNote.setForeground(new Color(165, 180, 252));
        panel.add(footerNote);

        return panel;
    }

    private JPanel createFeatureItem(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent checkIcon = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableAntiAliasing(g2);
                IconPainter.drawCheckmark(g2, 2, 2, 12, UITheme.SUCCESS);
                g2.dispose();
            }
        };
        checkIcon.setPreferredSize(new Dimension(16, 16));

        JLabel textLabel = new JLabel("<html><body style='width: 290px;'>" + text + "</body></html>");
        textLabel.setFont(UITheme.FONT_BODY);
        textLabel.setForeground(Color.WHITE);

        row.add(checkIcon);
        row.add(textLabel);
        return row;
    }

    private JPanel createLoginFormPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(45, 45, 45, 45));

        // Header
        JLabel welcomeLabel = new JLabel("Welcome back");
        welcomeLabel.setFont(UITheme.FONT_TITLE);
        welcomeLabel.setForeground(UITheme.TEXT_DARK);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel("<html><body style='width: 320px;'>Please enter your account details to sign in</body></html>");
        subLabel.setFont(UITheme.FONT_BODY);
        subLabel.setForeground(UITheme.TEXT_MEDIUM);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Error message banner
        errorLabel = new JLabel(" ");
        errorLabel.setFont(UITheme.FONT_SMALL_BOLD);
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email field
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(UITheme.FONT_BODY_BOLD);
        emailLabel.setForeground(UITheme.TEXT_DARK);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new ModernTextField("yourname@example.com");
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        // Password field
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(UITheme.FONT_BODY_BOLD);
        passwordLabel.setForeground(UITheme.TEXT_DARK);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new ModernPasswordField("Enter your password");
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        // Show password checkbox
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(UITheme.FONT_SMALL);
        showPasswordCheckBox.setForeground(UITheme.TEXT_MEDIUM);
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheckBox.addActionListener(e -> passwordField.toggleShowPassword(showPasswordCheckBox.isSelected()));

        // Sign In button
        ModernButton loginButton = new ModernButton("Sign In", ModernButton.Style.PRIMARY);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.addActionListener(e -> handleLogin());

        // Quick demo login button
        ModernButton demoButton = new ModernButton("Demo Sign-In (Marcus Vance)", ModernButton.Style.OUTLINE);
        demoButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        demoButton.addActionListener(e -> {
            emailField.setText("marcus@example.com");
            passwordField.setText("pass123");
            handleLogin();
        });

        // Key listeners for Enter key submission
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        emailField.addKeyListener(enterListener);
        passwordField.addKeyListener(enterListener);

        // Registration footer row
        JPanel footerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        footerRow.setOpaque(false);
        footerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(UITheme.FONT_BODY);
        noAccountLabel.setForeground(UITheme.TEXT_MEDIUM);

        JButton registerLink = new JButton("Create an account");
        registerLink.setFont(UITheme.FONT_BODY_BOLD);
        registerLink.setForeground(UITheme.PRIMARY);
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.setFocusPainted(false);
        registerLink.addActionListener(e -> {
            dispose();
            new UserRegistrationForm();
        });

        footerRow.add(noAccountLabel);
        footerRow.add(registerLink);

        // Assemble right panel
        panel.add(welcomeLabel);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(emailLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(emailField);
        panel.add(Box.createVerticalStrut(14));
        panel.add(passwordLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(6));
        panel.add(showPasswordCheckBox);
        panel.add(Box.createVerticalStrut(20));
        panel.add(loginButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(demoButton);
        panel.add(Box.createVerticalGlue());
        panel.add(footerRow);

        return panel;
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both email and password.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserByEmailAndPassword(email, password);
        if (user != null) {
            dispose();
            new Dashboard(user);
        } else {
            errorLabel.setText("Invalid email or password. Try demo login or register.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
