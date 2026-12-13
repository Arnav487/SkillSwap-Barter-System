package com.skillswap.ui;

import com.skillswap.dao.UserDAO;
import com.skillswap.dao.SwapProposalDAO;
import com.skillswap.model.SwapConnection;
import com.skillswap.model.SwapMessage;
import com.skillswap.model.SwapProposal;
import com.skillswap.model.User;
import com.skillswap.ui.components.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

/**
 * Modern, responsive Dashboard for the SkillSwap Barter System.
 */
public class Dashboard extends JFrame {

    private User currentUser;
    private UserDAO userDAO;
    private final SwapProposalDAO swapProposalDAO = new SwapProposalDAO();

    // Stat card labels to refresh on edit
    private Badge offeredBadge;
    private Badge neededBadge;
    private Badge availabilityBadge;
    private Badge methodBadge;
    private JLabel matchCountLabel;

    // Views
    private JPanel matchesListPanel;
    private JPanel exploreListPanel;
    private JPanel inboxListPanel;
    private JPanel connectionsListPanel;
    private ModernTextField searchField;
    private JComboBox<String> filterModeCombo;

    public Dashboard(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();

        setTitle("SkillSwap - Barter Dashboard (" + user.getName() + ")");
        setSize(1100, 740);
        setMinimumSize(new Dimension(980, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG_MAIN);

        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        // Content Area with Stats & Tabs
        JPanel contentArea = new JPanel(new BorderLayout(0, 16));
        contentArea.setBackground(UITheme.BG_MAIN);
        contentArea.setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        // Stats Ribbon
        contentArea.add(createStatsRibbon(), BorderLayout.NORTH);

        // Tabbed Panel
        contentArea.add(createTabbedContent(), BorderLayout.CENTER);

        mainPanel.add(contentArea, BorderLayout.CENTER);

        setContentPane(mainPanel);
        setVisible(true);

        // Initial data load
        refreshMatches();
        refreshExplore();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        // Left brand & slogan
        JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBrand.setOpaque(false);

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

        JLabel logoText = new JLabel("SkillSwap");
        logoText.setFont(UITheme.FONT_TITLE);
        logoText.setForeground(UITheme.TEXT_DARK);

        Badge hubBadge = new Badge("Barter Community", Badge.Type.PRIMARY);

        leftBrand.add(logoBadge);
        leftBrand.add(logoText);
        leftBrand.add(hubBadge);

        // Right user info & logout
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightInfo.setOpaque(false);

        AvatarComponent avatar = new AvatarComponent(currentUser.getName(), 38);

        JPanel nameCol = new JPanel();
        nameCol.setLayout(new BoxLayout(nameCol, BoxLayout.Y_AXIS));
        nameCol.setOpaque(false);

        JLabel userName = new JLabel(currentUser.getName());
        userName.setFont(UITheme.FONT_BODY_BOLD);
        userName.setForeground(UITheme.TEXT_DARK);

        JLabel userId = new JLabel("Permanent User ID: " + currentUser.getPublicId());
        userId.setFont(UITheme.FONT_SMALL);
        userId.setForeground(UITheme.TEXT_MUTED);

        nameCol.add(userName);
        nameCol.add(userId);

        ModernButton logoutBtn = new ModernButton("Sign Out", ModernButton.Style.SECONDARY);
        logoutBtn.setMargin(new Insets(6, 14, 6, 14));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to sign out?",
                    "Sign Out",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm();
            }
        });

        rightInfo.add(avatar);
        rightInfo.add(nameCol);
        rightInfo.add(logoutBtn);

        header.add(leftBrand, BorderLayout.WEST);
        header.add(rightInfo, BorderLayout.EAST);
        return header;
    }

    private JPanel createStatsRibbon() {
        JPanel ribbon = new JPanel(new GridLayout(1, 4, 14, 0));
        ribbon.setOpaque(false);
        ribbon.setPreferredSize(new Dimension(1000, 84));

        // Card 1: Skill Offered
        CardPanel card1 = new CardPanel(12, Color.WHITE);
        card1.setLayout(new BoxLayout(card1, BoxLayout.Y_AXIS));
        JLabel title1 = new JLabel("YOU ARE OFFERING");
        title1.setFont(UITheme.FONT_SMALL_BOLD);
        title1.setForeground(UITheme.TEXT_MUTED);
        offeredBadge = new Badge(currentUser.getSkillOffered(), Badge.Type.SUCCESS);
        card1.add(title1);
        card1.add(Box.createVerticalStrut(8));
        card1.add(offeredBadge);

        // Card 2: Skill Needed
        CardPanel card2 = new CardPanel(12, Color.WHITE);
        card2.setLayout(new BoxLayout(card2, BoxLayout.Y_AXIS));
        JLabel title2 = new JLabel("YOU WANT TO LEARN");
        title2.setFont(UITheme.FONT_SMALL_BOLD);
        title2.setForeground(UITheme.TEXT_MUTED);
        neededBadge = new Badge(currentUser.getSkillNeeded(), Badge.Type.PRIMARY);
        card2.add(title2);
        card2.add(Box.createVerticalStrut(8));
        card2.add(neededBadge);

        // Card 3: Matches Found
        CardPanel card3 = new CardPanel(12, Color.WHITE);
        card3.setLayout(new BoxLayout(card3, BoxLayout.Y_AXIS));
        JLabel title3 = new JLabel("BARTER PARTNERS");
        title3.setFont(UITheme.FONT_SMALL_BOLD);
        title3.setForeground(UITheme.TEXT_MUTED);
        List<User> matches = userDAO.getMatchesForUser(currentUser);
        matchCountLabel = new JLabel(matches.size() + " Matches Found");
        matchCountLabel.setFont(UITheme.FONT_BODY_BOLD);
        matchCountLabel.setForeground(UITheme.SUCCESS_TEXT);
        card3.add(title3);
        card3.add(Box.createVerticalStrut(8));
        card3.add(matchCountLabel);

        // Card 4: Exchange Mode & Availability
        CardPanel card4 = new CardPanel(12, Color.WHITE);
        card4.setLayout(new BoxLayout(card4, BoxLayout.Y_AXIS));
        JLabel title4 = new JLabel("PREFERENCES");
        title4.setFont(UITheme.FONT_SMALL_BOLD);
        title4.setForeground(UITheme.TEXT_MUTED);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        badgeRow.setOpaque(false);
        availabilityBadge = new Badge(currentUser.getAvailability() != null && !currentUser.getAvailability().isEmpty() ? currentUser.getAvailability() : "Flexible", Badge.Type.WARNING);
        methodBadge = new Badge(currentUser.getExchangeMethod() != null && !currentUser.getExchangeMethod().isEmpty() ? currentUser.getExchangeMethod() : "Any Mode", Badge.Type.INFO);
        badgeRow.add(availabilityBadge);
        badgeRow.add(methodBadge);

        card4.add(title4);
        card4.add(Box.createVerticalStrut(8));
        card4.add(badgeRow);

        ribbon.add(card1);
        ribbon.add(card2);
        ribbon.add(card3);
        ribbon.add(card4);
        return ribbon;
    }

    private JTabbedPane createTabbedContent() {
        JTabbedPane tabPane = new JTabbedPane();
        tabPane.setFont(UITheme.FONT_BODY_BOLD);
        tabPane.setBackground(Color.WHITE);

        // Tab 1: Smart Matches
        tabPane.addTab("Smart Barter Matches", createMatchesTab());

        // Tab 2: Explore Community
        tabPane.addTab("Explore Community Skills", createExploreTab());

        // Tab 3: My Profile & Settings
        tabPane.addTab("My Profile & Skills", createProfileTab());
        tabPane.addTab("Inbox", createInboxTab());
        tabPane.addTab("Connections", createConnectionsTab());
        tabPane.addChangeListener(e -> {
            if ("Inbox".equals(tabPane.getTitleAt(tabPane.getSelectedIndex()))) refreshInbox();
            if ("Connections".equals(tabPane.getTitleAt(tabPane.getSelectedIndex()))) refreshConnections();
        });

        return tabPane;
    }

    private JPanel createMatchesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));

        // Subtitle bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);
        JLabel title = new JLabel("Recommended Peers for Reciprocal Exchange");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel info = new JLabel("Peers whose skills complement what you offer and want to learn");
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(UITheme.TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(info);

        ModernButton refreshBtn = new ModernButton("Refresh Matches", ModernButton.Style.SECONDARY);
        refreshBtn.setMargin(new Insets(5, 12, 5, 12));
        refreshBtn.addActionListener(e -> refreshMatches());

        headerBar.add(titleBox, BorderLayout.WEST);
        headerBar.add(refreshBtn, BorderLayout.EAST);
        panel.add(headerBar, BorderLayout.NORTH);

        // Scrollable cards list
        matchesListPanel = new JPanel();
        matchesListPanel.setLayout(new BoxLayout(matchesListPanel, BoxLayout.Y_AXIS));
        matchesListPanel.setBackground(UITheme.BG_MAIN);

        JScrollPane scrollPane = new JScrollPane(matchesListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(UITheme.BG_MAIN);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshMatches() {
        matchesListPanel.removeAll();
        List<User> matches = userDAO.getMatchesForUser(currentUser);

        if (matches.isEmpty()) {
            JPanel emptyBox = new JPanel();
            emptyBox.setOpaque(false);
            emptyBox.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
            JLabel emptyLabel = new JLabel("No direct matches found yet. Try browsing community skills!");
            emptyLabel.setFont(UITheme.FONT_SUBTITLE);
            emptyLabel.setForeground(UITheme.TEXT_MUTED);
            emptyBox.add(emptyLabel);
            matchesListPanel.add(emptyBox);
        } else {
            for (User peer : matches) {
                matchesListPanel.add(createPeerCard(peer, true));
                matchesListPanel.add(Box.createVerticalStrut(10));
            }
        }

        matchCountLabel.setText(matches.size() + " Matches Found");
        matchesListPanel.revalidate();
        matchesListPanel.repaint();
    }

    private JPanel createExploreTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));

        // Filter / Search Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        searchField = new ModernTextField("Search skills (e.g. Python, UI/UX, Guitar) or member name...");
        searchField.setPreferredSize(new Dimension(380, 40));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshExplore(); }
            public void removeUpdate(DocumentEvent e) { refreshExplore(); }
            public void changedUpdate(DocumentEvent e) { refreshExplore(); }
        });

        String[] modes = {"All Exchange Modes", "Online / Virtual", "In-Person", "Hybrid"};
        filterModeCombo = new JComboBox<>(modes);
        filterModeCombo.setPreferredSize(new Dimension(180, 40));
        filterModeCombo.setBackground(Color.WHITE);
        filterModeCombo.setFont(UITheme.FONT_BODY);
        filterModeCombo.addActionListener(e -> refreshExplore());

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(filterModeCombo, BorderLayout.EAST);

        panel.add(toolbar, BorderLayout.NORTH);

        // List container
        exploreListPanel = new JPanel();
        exploreListPanel.setLayout(new BoxLayout(exploreListPanel, BoxLayout.Y_AXIS));
        exploreListPanel.setBackground(UITheme.BG_MAIN);

        JScrollPane scrollPane = new JScrollPane(exploreListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(UITheme.BG_MAIN);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshExplore() {
        exploreListPanel.removeAll();
        String query = searchField != null ? searchField.getText().trim() : "";
        List<User> results = userDAO.searchUsers(query, currentUser.getId());

        String selectedMode = filterModeCombo != null ? (String) filterModeCombo.getSelectedItem() : "All Exchange Modes";

        int count = 0;
        for (User peer : results) {
            if (!"All Exchange Modes".equals(selectedMode)) {
                if (peer.getExchangeMethod() == null || !peer.getExchangeMethod().toLowerCase().contains(selectedMode.toLowerCase())) {
                    continue;
                }
            }
            exploreListPanel.add(createPeerCard(peer, false));
            exploreListPanel.add(Box.createVerticalStrut(10));
            count++;
        }

        if (count == 0) {
            JPanel emptyBox = new JPanel();
            emptyBox.setOpaque(false);
            emptyBox.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
            JLabel emptyLabel = new JLabel("No community members match your search filter.");
            emptyLabel.setFont(UITheme.FONT_SUBTITLE);
            emptyLabel.setForeground(UITheme.TEXT_MUTED);
            emptyBox.add(emptyLabel);
            exploreListPanel.add(emptyBox);
        }

        exploreListPanel.revalidate();
        exploreListPanel.repaint();
    }

    private JPanel createInboxTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Swap Proposal Inbox");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_DARK);
        JLabel sub = new JLabel("Proposals sent to your SkillSwap account appear here.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        JPanel headings = new JPanel();
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        headings.setOpaque(false);
        headings.add(title);
        headings.add(sub);
        ModernButton refreshButton = new ModernButton("Refresh Inbox", ModernButton.Style.SECONDARY);
        refreshButton.addActionListener(e -> refreshInbox());
        header.add(headings, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        inboxListPanel = new JPanel();
        inboxListPanel.setLayout(new BoxLayout(inboxListPanel, BoxLayout.Y_AXIS));
        inboxListPanel.setBackground(UITheme.BG_MAIN);
        JScrollPane scrollPane = new JScrollPane(inboxListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scrollPane, BorderLayout.CENTER);
        refreshInbox();
        return panel;
    }

    private void refreshInbox() {
        if (inboxListPanel == null) return;
        inboxListPanel.removeAll();
        List<SwapProposal> proposals = swapProposalDAO.getInbox(currentUser.getId());
        if (proposals.isEmpty()) {
            JLabel empty = new JLabel("No swap proposals yet.");
            empty.setFont(UITheme.FONT_SUBTITLE);
            empty.setForeground(UITheme.TEXT_MUTED);
            JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
            emptyBox.setOpaque(false);
            emptyBox.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
            emptyBox.add(empty);
            inboxListPanel.add(emptyBox);
        } else {
            for (SwapProposal proposal : proposals) {
                CardPanel card = new CardPanel(12, Color.WHITE);
                card.setLayout(new BorderLayout(8, 8));
                card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

                JPanel titleRow = new JPanel(new BorderLayout());
                titleRow.setOpaque(false);
                JLabel sender = new JLabel("Swap proposal from " + proposal.getSenderName());
                sender.setFont(UITheme.FONT_BODY_BOLD);
                sender.setForeground(UITheme.TEXT_DARK);
                JLabel date = new JLabel(proposal.getCreatedAt());
                date.setFont(UITheme.FONT_SMALL);
                date.setForeground(UITheme.TEXT_MUTED);
                titleRow.add(sender, BorderLayout.WEST);
                titleRow.add(date, BorderLayout.EAST);

                JTextArea message = new JTextArea(proposal.getMessage());
                message.setFont(UITheme.FONT_BODY);
                message.setForeground(UITheme.TEXT_DARK);
                message.setLineWrap(true);
                message.setWrapStyleWord(true);
                message.setEditable(false);
                message.setOpaque(false);

                JLabel senderId = new JLabel("Sender ID: " + proposal.getSenderPublicId());
                senderId.setFont(UITheme.FONT_SMALL);
                senderId.setForeground(UITheme.TEXT_MUTED);

                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                actions.setOpaque(false);
                ModernButton decline = new ModernButton("Decline", ModernButton.Style.SECONDARY);
                decline.addActionListener(e -> {
                    if (swapProposalDAO.declineProposal(proposal.getId(), currentUser.getId())) refreshInbox();
                });
                ModernButton accept = new ModernButton("Accept Swap", ModernButton.Style.PRIMARY);
                accept.addActionListener(e -> {
                    if (swapProposalDAO.acceptProposal(proposal.getId(), currentUser)) {
                        refreshInbox();
                        refreshConnections();
                        JOptionPane.showMessageDialog(this,
                                "Swap accepted. You can now chat in the Connections tab.",
                                "Connection Created", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Could not accept this proposal. Please refresh and try again.",
                                "Could Not Accept", JOptionPane.ERROR_MESSAGE);
                    }
                });
                actions.add(decline);
                actions.add(accept);
                card.add(titleRow, BorderLayout.NORTH);
                card.add(message, BorderLayout.CENTER);
                JPanel footer = new JPanel(new BorderLayout());
                footer.setOpaque(false);
                footer.add(senderId, BorderLayout.WEST);
                footer.add(actions, BorderLayout.EAST);
                card.add(footer, BorderLayout.SOUTH);
                inboxListPanel.add(card);
                inboxListPanel.add(Box.createVerticalStrut(10));
            }
        }
        inboxListPanel.revalidate();
        inboxListPanel.repaint();
    }

    private JPanel createConnectionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Active Swap Connections");
        title.setFont(UITheme.FONT_SUBTITLE);
        title.setForeground(UITheme.TEXT_DARK);
        JLabel sub = new JLabel("Chat privately, share meeting links, and confirm completion together.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        JPanel headings = new JPanel();
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        headings.setOpaque(false);
        headings.add(title);
        headings.add(sub);
        ModernButton refresh = new ModernButton("Refresh Connections", ModernButton.Style.SECONDARY);
        refresh.addActionListener(e -> refreshConnections());
        header.add(headings, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        connectionsListPanel = new JPanel();
        connectionsListPanel.setLayout(new BoxLayout(connectionsListPanel, BoxLayout.Y_AXIS));
        connectionsListPanel.setBackground(UITheme.BG_MAIN);
        JScrollPane scrollPane = new JScrollPane(connectionsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scrollPane, BorderLayout.CENTER);
        refreshConnections();
        return panel;
    }

    private void refreshConnections() {
        if (connectionsListPanel == null) return;
        connectionsListPanel.removeAll();
        List<SwapConnection> connections = swapProposalDAO.getConnections(currentUser.getId());
        if (connections.isEmpty()) {
            JLabel empty = new JLabel("No accepted swap connections yet. Accept a proposal from your inbox to start chatting.");
            empty.setFont(UITheme.FONT_SUBTITLE);
            empty.setForeground(UITheme.TEXT_MUTED);
            JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
            emptyBox.setOpaque(false);
            emptyBox.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
            emptyBox.add(empty);
            connectionsListPanel.add(emptyBox);
        } else {
            for (SwapConnection connection : connections) {
                CardPanel card = new CardPanel(12, Color.WHITE);
                card.setLayout(new BorderLayout(12, 0));
                card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
                JLabel name = new JLabel(connection.getOtherUserName());
                name.setFont(UITheme.FONT_TITLE);
                name.setForeground(UITheme.TEXT_DARK);
                String completionStatus = connection.isCurrentUserCompleted()
                        ? "You confirmed completion; waiting for the other member."
                        : (connection.isOtherUserCompleted()
                            ? "The other member confirmed; please confirm to close this connection."
                            : "Swap in progress");
                JLabel status = new JLabel(completionStatus);
                status.setFont(UITheme.FONT_SMALL);
                status.setForeground(UITheme.TEXT_MUTED);
                JPanel text = new JPanel();
                text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
                text.setOpaque(false);
                text.add(name);
                text.add(status);

                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                actions.setOpaque(false);
                ModernButton chat = new ModernButton("Open Chat", ModernButton.Style.PRIMARY);
                chat.addActionListener(e -> openChat(connection));
                actions.add(chat);
                if (!connection.isCurrentUserCompleted()) {
                    ModernButton complete = new ModernButton("Confirm Complete", ModernButton.Style.SECONDARY);
                    complete.addActionListener(e -> confirmSwapComplete(connection));
                    actions.add(complete);
                }
                card.add(text, BorderLayout.CENTER);
                card.add(actions, BorderLayout.EAST);
                connectionsListPanel.add(card);
                connectionsListPanel.add(Box.createVerticalStrut(10));
            }
        }
        connectionsListPanel.revalidate();
        connectionsListPanel.repaint();
    }

    private void confirmSwapComplete(SwapConnection connection) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Confirm that your swap with " + connection.getOtherUserName() + " is complete? "
                        + "The chat will be deleted after both of you confirm.",
                "Confirm Swap Completion", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        if (swapProposalDAO.confirmCompletion(connection.getId(), currentUser.getId())) {
            if (connection.isOtherUserCompleted()) {
                JOptionPane.showMessageDialog(this,
                        "Both members confirmed. The connection is closed and its chat messages were deleted.",
                        "Swap Completed", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Your confirmation is saved. The connection will close after the other member confirms.",
                        "Waiting for Confirmation", JOptionPane.INFORMATION_MESSAGE);
            }
            refreshConnections();
        } else {
            JOptionPane.showMessageDialog(this, "Could not save your completion confirmation.",
                    "Update Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openChat(SwapConnection connection) {
        JDialog dialog = new JDialog(this, "Chat with " + connection.getOtherUserName(), false);
        dialog.setSize(560, 520);
        dialog.setLocationRelativeTo(this);
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.setBackground(Color.WHITE);

        JTextArea transcript = new JTextArea();
        transcript.setEditable(false);
        transcript.setLineWrap(true);
        transcript.setWrapStyleWord(true);
        transcript.setFont(UITheme.FONT_BODY);
        JScrollPane transcriptScroll = new JScrollPane(transcript);
        JLabel hint = new JLabel("Messages are private to this swap. Paste a Zoom meeting link to share it.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_MUTED);
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(hint, BorderLayout.NORTH);
        center.add(transcriptScroll, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        JTextField messageField = new JTextField();
        messageField.setFont(UITheme.FONT_BODY);
        messageField.setToolTipText("Type a message or paste a meeting link");
        ModernButton send = new ModernButton("Send", ModernButton.Style.PRIMARY);
        JPanel composer = new JPanel(new BorderLayout(8, 0));
        composer.setOpaque(false);
        composer.add(messageField, BorderLayout.CENTER);
        composer.add(send, BorderLayout.EAST);
        content.add(composer, BorderLayout.SOUTH);

        final long[] lastMessageId = {0};
        Runnable loadMessages = () -> {
            List<SwapMessage> messages = swapProposalDAO.getMessages(connection.getId(), currentUser.getId());
            for (SwapMessage message : messages) {
                if (message.getId() > lastMessageId[0]) {
                    transcript.append("[" + message.getSentAt() + "] " + message.getSenderName() + ":\n"
                            + message.getMessage() + "\n\n");
                    lastMessageId[0] = message.getId();
                }
            }
            transcript.setCaretPosition(transcript.getDocument().getLength());
        };
        loadMessages.run();
        javax.swing.Timer pollTimer = new javax.swing.Timer(2500, e -> loadMessages.run());
        pollTimer.start();
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { pollTimer.stop(); }
            @Override public void windowClosing(java.awt.event.WindowEvent e) { pollTimer.stop(); }
        });
        Runnable sendMessage = () -> {
            String value = messageField.getText().trim();
            if (value.isEmpty()) return;
            send.setEnabled(false);
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() {
                    return swapProposalDAO.sendMessage(connection.getId(), currentUser.getId(), value);
                }
                @Override protected void done() {
                    send.setEnabled(true);
                    try {
                        if (get()) {
                            messageField.setText("");
                            loadMessages.run();
                        } else {
                            JOptionPane.showMessageDialog(dialog,
                                    "Message could not be sent. The connection may have been closed.",
                                    "Message Not Sent", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Message could not be sent: " + ex.getMessage(),
                                "Message Not Sent", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        };
        send.addActionListener(e -> sendMessage.run());
        messageField.addActionListener(e -> sendMessage.run());
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private CardPanel createPeerCard(User peer, boolean isMatchTab) {
        CardPanel card = new CardPanel(12, Color.WHITE);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));

        // Left Avatar & User Info
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);

        AvatarComponent avatar = new AvatarComponent(peer.getName(), 46);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel nameLabel = new JLabel(peer.getName());
        nameLabel.setFont(UITheme.FONT_TITLE);
        nameLabel.setForeground(UITheme.TEXT_DARK);

        JLabel emailLabel = new JLabel(peer.getEmail());
        emailLabel.setFont(UITheme.FONT_SMALL);
        emailLabel.setForeground(UITheme.TEXT_MUTED);

        textCol.add(nameLabel);
        textCol.add(emailLabel);

        left.add(avatar);
        left.add(textCol);

        // Center Skills & Match Badges
        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        center.setOpaque(false);

        Badge offerBadge = new Badge("Teaches: " + peer.getSkillOffered(), Badge.Type.SUCCESS);
        Badge needBadge = new Badge("Learns: " + peer.getSkillNeeded(), Badge.Type.PRIMARY);
        center.add(offerBadge);
        center.add(needBadge);

        if (peer.getAvailability() != null && !peer.getAvailability().isEmpty()) {
            center.add(new Badge(peer.getAvailability(), Badge.Type.WARNING));
        }
        if (peer.getExchangeMethod() != null && !peer.getExchangeMethod().isEmpty()) {
            center.add(new Badge(peer.getExchangeMethod(), Badge.Type.INFO));
        }

        // Reciprocal highlight
        String myOffered = currentUser.getSkillOffered().toLowerCase();
        String myNeeded = currentUser.getSkillNeeded().toLowerCase();
        String theirOffered = peer.getSkillOffered().toLowerCase();
        String theirNeeded = peer.getSkillNeeded().toLowerCase();

        boolean reciprocal = (theirOffered.contains(myNeeded) || myNeeded.contains(theirOffered))
                && (theirNeeded.contains(myOffered) || myOffered.contains(theirNeeded));

        if (reciprocal) {
            Badge recBadge = new Badge("100% Reciprocal Match", Badge.Type.SUCCESS);
            center.add(recBadge);
        }

        // Right Action Button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        right.setOpaque(false);

        ModernButton proposeBtn = new ModernButton("Propose Swap", ModernButton.Style.PRIMARY);
        proposeBtn.setMargin(new Insets(8, 16, 8, 16));
        proposeBtn.addActionListener(e -> showSwapProposalDialog(peer));

        right.add(proposeBtn);

        card.add(left, BorderLayout.WEST);
        card.add(center, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel createProfileTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_MAIN);

        CardPanel card = new CardPanel(14, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        card.setPreferredSize(new Dimension(650, 480));
        card.setMaximumSize(new Dimension(650, 480));

        JLabel title = new JLabel("Edit Your Barter Profile");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Keep your skills and availability updated to receive better barter matches.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MEDIUM);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernTextField nameEdit = new ModernTextField(currentUser.getName(), "Full Name");
        ModernTextField offerEdit = new ModernTextField(currentUser.getSkillOffered(), "Skill Offered");
        ModernTextField needEdit = new ModernTextField(currentUser.getSkillNeeded(), "Skill Needed");
        ModernTextField availEdit = new ModernTextField(currentUser.getAvailability() != null ? currentUser.getAvailability() : "", "e.g. Weekends");
        ModernTextField methodEdit = new ModernTextField(currentUser.getExchangeMethod() != null ? currentUser.getExchangeMethod() : "", "e.g. Online / In-Person");

        ModernButton saveBtn = new ModernButton("Save Profile Changes", ModernButton.Style.PRIMARY);
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        saveBtn.addActionListener(e -> {
            currentUser.setName(nameEdit.getText().trim());
            currentUser.setSkillOffered(offerEdit.getText().trim());
            currentUser.setSkillNeeded(needEdit.getText().trim());
            currentUser.setAvailability(availEdit.getText().trim());
            currentUser.setExchangeMethod(methodEdit.getText().trim());

            boolean ok = userDAO.updateUser(currentUser);
            if (ok) {
                // Update UI badges
                offeredBadge.setText(currentUser.getSkillOffered());
                neededBadge.setText(currentUser.getSkillNeeded());
                availabilityBadge.setText(currentUser.getAvailability());
                methodBadge.setText(currentUser.getExchangeMethod());
                refreshMatches();
                refreshExplore();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Could not update profile in database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(18));

        card.add(createFieldGroup("Full Name", nameEdit));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Skill You Offer (Teach)", offerEdit));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Skill You Need (Learn)", needEdit));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Availability", availEdit));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Exchange Method", methodEdit));
        card.add(Box.createVerticalStrut(18));
        card.add(saveBtn);

        panel.add(card);
        return panel;
    }

    private JPanel createFieldGroup(String labelText, JComponent input) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_SMALL_BOLD);
        label.setForeground(UITheme.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        group.add(label);
        group.add(Box.createVerticalStrut(4));
        group.add(input);
        return group;
    }

    private void showSwapProposalDialog(User peer) {
        JDialog dialog = new JDialog(this, "Propose Skill Swap with " + peer.getName(), true);
        dialog.setSize(520, 470);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Propose Barter Exchange");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);

        JLabel sub = new JLabel("Send a swap proposal directly to this member's inbox.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(sub);
        head.add(titles, BorderLayout.CENTER);
        content.add(head, BorderLayout.NORTH);

        // Swap Summary Box
        CardPanel summaryBox = new CardPanel(10, UITheme.BG_SUBTLE);
        summaryBox.setLayout(new GridLayout(2, 2, 8, 8));
        summaryBox.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        summaryBox.add(new JLabel("<html><b>You will teach:</b><br>" + currentUser.getSkillOffered() + "</html>"));
        summaryBox.add(new JLabel("<html><b>Peer will teach:</b><br>" + peer.getSkillOffered() + "</html>"));
        summaryBox.add(new JLabel("<html><b>Your permanent user ID:</b><br>" + currentUser.getPublicId() + "</html>"));
        summaryBox.add(new JLabel("<html><b>Mode:</b><br>" + peer.getExchangeMethod() + "</html>"));

        JTextArea messageArea = new JTextArea(
                "Hi " + peer.getName() + ",\n\n"
                        + "I can offer " + currentUser.getSkillOffered() + " in exchange for learning "
                        + peer.getSkillOffered() + ". Let's connect and plan a session!\n\n"
                        + "- " + currentUser.getName());
        messageArea.setFont(UITheme.FONT_BODY);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(summaryBox, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);
        content.add(centerPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Style.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());

        ModernButton sendButton = new ModernButton("Send Proposal to Inbox", ModernButton.Style.PRIMARY);
        sendButton.addActionListener(e -> {
            sendButton.setEnabled(false);
            sendButton.setText("Sending...");
            String proposalMessage = messageArea.getText().trim();
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return swapProposalDAO.sendProposal(currentUser, peer, proposalMessage);
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            dialog.dispose();
                            JOptionPane.showMessageDialog(Dashboard.this,
                                    "Your proposal was delivered to " + peer.getName() + "'s inbox.",
                                    "Proposal Sent", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            sendButton.setEnabled(true);
                            sendButton.setText("Send Proposal to Inbox");
                            JOptionPane.showMessageDialog(dialog,
                                    "The proposal could not be saved. Check the database connection and try again.",
                                    "Proposal Not Sent", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        sendButton.setEnabled(true);
                        sendButton.setText("Send Proposal to Inbox");
                        JOptionPane.showMessageDialog(dialog,
                                "The proposal could not be saved: " + ex.getMessage(),
                                "Proposal Not Sent", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        btnRow.add(cancelBtn);
        btnRow.add(sendButton);
        content.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }
}
