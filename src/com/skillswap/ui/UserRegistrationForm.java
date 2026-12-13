package com.skillswap.ui;

import com.skillswap.dao.UserDAO;
import com.skillswap.model.User;
import com.skillswap.ui.components.*;

import javax.swing.*;
import java.awt.*;

/**
 * Modern, card-based User Registration screen for SkillSwap.
 */
public class UserRegistrationForm extends JFrame {

    private ModernTextField nameField;
    private ModernTextField emailField;
    private ModernPasswordField passwordField;
    private ModernPasswordField confirmPasswordField;
    private ModernTextField skillOfferedField;
    private ModernTextField skillNeededField;
    private JComboBox<String> availabilityCombo;
    private JComboBox<String> exchangeMethodCombo;
    private JLabel errorLabel;

    public UserRegistrationForm() {
        setTitle("SkillSwap - Create Account");
        setSize(900, 720);
        setMinimumSize(new Dimension(820, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UITheme.BG_MAIN);

        // Top Navigation / Brand Banner
        rootPanel.add(createHeader(), BorderLayout.NORTH);

        // Centered Scrollable Form Content
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(UITheme.BG_MAIN);
        formContainer.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));

        CardPanel card = createFormCard();
        formContainer.add(card);

        JScrollPane scrollPane = new JScrollPane(formContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(UITheme.BG_MAIN);

        rootPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(rootPanel);
        setVisible(true);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 36, 14, 36)
        ));

        // Brand logo & title
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandRow.setOpaque(false);

        JComponent logoBadge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableAntiAliasing(g2);
                g2.setColor(UITheme.PRIMARY_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                IconPainter.drawSwapArrows(g2, 4, 4, 18, UITheme.PRIMARY);
                g2.dispose();
            }
        };
        logoBadge.setPreferredSize(new Dimension(26, 26));

        JLabel title = new JLabel("SkillSwap");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel tag = new JLabel("• Barter Network");
        tag.setFont(UITheme.FONT_BODY);
        tag.setForeground(UITheme.TEXT_MUTED);

        brandRow.add(logoBadge);
        brandRow.add(title);
        brandRow.add(tag);

        // Right side login link
        JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightRow.setOpaque(false);

        JLabel haveAccountLabel = new JLabel("Already have an account?");
        haveAccountLabel.setFont(UITheme.FONT_BODY);
        haveAccountLabel.setForeground(UITheme.TEXT_MEDIUM);

        JButton signInBtn = new JButton("Sign In");
        signInBtn.setFont(UITheme.FONT_BODY_BOLD);
        signInBtn.setForeground(UITheme.PRIMARY);
        signInBtn.setBorderPainted(false);
        signInBtn.setContentAreaFilled(false);
        signInBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signInBtn.setFocusPainted(false);
        signInBtn.addActionListener(e -> {
            dispose();
            new LoginForm();
        });

        rightRow.add(haveAccountLabel);
        rightRow.add(signInBtn);

        header.add(brandRow, BorderLayout.WEST);
        header.add(rightRow, BorderLayout.EAST);
        return header;
    }

    private CardPanel createFormCard() {
        CardPanel card = new CardPanel(16, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 36, 26, 36));
        card.setPreferredSize(new Dimension(740, 660));
        card.setMaximumSize(new Dimension(740, 660));

        // Form Title & Intro
        JLabel heading = new JLabel("Create your SkillSwap Profile");
        heading.setFont(UITheme.FONT_HERO);
        heading.setForeground(UITheme.TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Join peers to barter your skills, learn something new, and grow your network.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MEDIUM);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(UITheme.FONT_SMALL_BOLD);
        errorLabel.setForeground(UITheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Section 1: Personal Info
        JLabel section1Label = new JLabel("1. Account Credentials");
        section1Label.setFont(UITheme.FONT_SUBTITLE);
        section1Label.setForeground(UITheme.PRIMARY);
        section1Label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        nameField = new ModernTextField("e.g. Alex Rivera");
        emailField = new ModernTextField("e.g. alex@example.com");

        row1.add(createFieldGroup("Full Name", nameField));
        row1.add(createFieldGroup("Email Address", emailField));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        passwordField = new ModernPasswordField("At least 4 characters");
        confirmPasswordField = new ModernPasswordField("Re-enter your password");

        row2.add(createFieldGroup("Password", passwordField));
        row2.add(createFieldGroup("Confirm Password", confirmPasswordField));

        // Section 2: Barter Skills
        JLabel section2Label = new JLabel("2. Skills to Exchange");
        section2Label.setFont(UITheme.FONT_SUBTITLE);
        section2Label.setForeground(UITheme.PRIMARY);
        section2Label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row3 = new JPanel(new GridLayout(1, 2, 16, 0));
        row3.setOpaque(false);
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);
        row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        skillOfferedField = new ModernTextField("e.g. UI/UX Design, Java");
        skillNeededField = new ModernTextField("e.g. Python, Piano, Spanish");

        row3.add(createFieldGroup("Skill You Offer (What you can teach)", skillOfferedField));
        row3.add(createFieldGroup("Skill You Need (What you want to learn)", skillNeededField));

        // Skill suggestion pills row
        JPanel quickChipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickChipsRow.setOpaque(false);
        quickChipsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel suggestLabel = new JLabel("Quick presets:");
        suggestLabel.setFont(UITheme.FONT_SMALL);
        suggestLabel.setForeground(UITheme.TEXT_MUTED);
        quickChipsRow.add(suggestLabel);

        String[] popularSkills = {"Java", "Python", "UI/UX", "Guitar", "Spanish", "Web Dev", "Marketing"};
        for (String skill : popularSkills) {
            JButton chip = createSuggestionChip(skill);
            quickChipsRow.add(chip);
        }

        // Section 3: Preferences
        JLabel section3Label = new JLabel("3. Preferences & Availability");
        section3Label.setFont(UITheme.FONT_SUBTITLE);
        section3Label.setForeground(UITheme.PRIMARY);
        section3Label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel row4 = new JPanel(new GridLayout(1, 2, 16, 0));
        row4.setOpaque(false);
        row4.setAlignmentX(Component.LEFT_ALIGNMENT);
        row4.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        String[] availOptions = {"Flexible Schedule", "Weekdays Only", "Weekends Only", "Evenings (After 6 PM)"};
        availabilityCombo = new JComboBox<>(availOptions);
        styleComboBox(availabilityCombo);

        String[] methodOptions = {"Online / Virtual (Zoom/Discord)", "In-Person (Campus/Local)", "Hybrid (Online or In-Person)"};
        exchangeMethodCombo = new JComboBox<>(methodOptions);
        styleComboBox(exchangeMethodCombo);

        row4.add(createFieldGroup("Your Availability", availabilityCombo));
        row4.add(createFieldGroup("Preferred Exchange Method", exchangeMethodCombo));

        // Submit Button
        ModernButton submitButton = new ModernButton("Create My Account", ModernButton.Style.PRIMARY);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submitButton.addActionListener(e -> handleRegistration());

        // Assembly
        card.add(heading);
        card.add(Box.createVerticalStrut(3));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(8));

        card.add(section1Label);
        card.add(Box.createVerticalStrut(8));
        card.add(row1);
        card.add(Box.createVerticalStrut(10));
        card.add(row2);
        card.add(Box.createVerticalStrut(16));

        card.add(section2Label);
        card.add(Box.createVerticalStrut(8));
        card.add(row3);
        card.add(Box.createVerticalStrut(6));
        card.add(quickChipsRow);
        card.add(Box.createVerticalStrut(16));

        card.add(section3Label);
        card.add(Box.createVerticalStrut(8));
        card.add(row4);
        card.add(Box.createVerticalStrut(20));

        card.add(submitButton);

        return card;
    }

    private JPanel createFieldGroup(String labelText, JComponent input) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_BODY_BOLD);
        label.setForeground(UITheme.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(label);
        group.add(Box.createVerticalStrut(4));
        group.add(input);
        return group;
    }

    private JButton createSuggestionChip(String text) {
        JButton chip = new JButton("+ " + text);
        chip.setFont(UITheme.FONT_SMALL);
        chip.setForeground(UITheme.PRIMARY);
        chip.setBackground(UITheme.PRIMARY_LIGHT);
        chip.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        chip.setFocusPainted(false);
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chip.addActionListener(e -> {
            if (skillOfferedField.getText().isEmpty()) {
                skillOfferedField.setText(text);
            } else if (skillNeededField.getText().isEmpty()) {
                skillNeededField.setText(text);
            } else {
                skillOfferedField.setText(text);
            }
        });
        return chip;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(UITheme.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(UITheme.TEXT_DARK);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 38));
        combo.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
    }

    private void handleRegistration() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String skillOffered = skillOfferedField.getText().trim();
        String skillNeeded = skillNeededField.getText().trim();
        String availability = (String) availabilityCombo.getSelectedItem();
        String exchangeMethod = (String) exchangeMethodCombo.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || skillOffered.isEmpty() || skillNeeded.isEmpty()) {
            errorLabel.setText("Please fill in all required fields (Name, Email, Password, and Skills).");
            return;
        }

        if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            errorLabel.setText("Please enter a valid email address (e.g. user@example.com).");
            return;
        }

        if (password.length() < 4) {
            errorLabel.setText("Password must be at least 4 characters long.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match. Please re-check.");
            return;
        }

        User user = new User(0, name, email, skillOffered, skillNeeded, password, availability, exchangeMethod);
        UserDAO dao = new UserDAO();
        boolean success = dao.insertUser(user);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Account created successfully!\nYour permanent SkillSwap ID is:\n" + user.getPublicId()
                            + "\n\nYou can now sign in to find barter partners.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginForm();
        } else {
            errorLabel.setText("Registration failed. This email might already be registered.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(UserRegistrationForm::new);
    }
}
