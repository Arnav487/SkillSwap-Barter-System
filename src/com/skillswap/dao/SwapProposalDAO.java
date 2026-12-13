package com.skillswap.dao;

import com.skillswap.model.SwapConnection;
import com.skillswap.model.SwapMessage;
import com.skillswap.model.SwapProposal;
import com.skillswap.model.User;
import com.skillswap.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class SwapProposalDAO {
    private static final List<InboxEntry> OFFLINE_INBOX = new ArrayList<>();
    private static final List<OfflineConnection> OFFLINE_CONNECTIONS = new ArrayList<>();
    private static final AtomicLong OFFLINE_IDS = new AtomicLong(1);
    private static boolean schemaReady;

    public boolean sendProposal(User sender, User recipient, String message) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                synchronized (OFFLINE_INBOX) {
                    long id = OFFLINE_IDS.getAndIncrement();
                    OFFLINE_INBOX.add(new InboxEntry(sender.getId(), recipient.getId(),
                            new SwapProposal(id, sender.getName(), sender.getPublicId(), message, LocalDateTime.now().toString())));
                }
                return true;
            }
            ensureSchema(connection);
            String sql = "INSERT INTO swap_proposals (sender_user_id, recipient_user_id, message) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, sender.getId());
                statement.setInt(2, recipient.getId());
                statement.setString(3, message);
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SwapProposal> getInbox(int recipientUserId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection != null) {
                ensureSchema(connection);
                String sql = "SELECT p.id, u.name, u.public_id, p.message, p.created_at "
                        + "FROM swap_proposals p JOIN users u ON p.sender_user_id = u.id "
                        + "LEFT JOIN swap_connections c ON c.proposal_id = p.id "
                        + "WHERE p.recipient_user_id = ? AND c.id IS NULL ORDER BY p.created_at DESC";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, recipientUserId);
                    try (ResultSet rows = statement.executeQuery()) {
                        List<SwapProposal> inbox = new ArrayList<>();
                        while (rows.next()) {
                            Timestamp createdAt = rows.getTimestamp("created_at");
                            inbox.add(new SwapProposal(rows.getLong("id"), rows.getString("name"),
                                    rows.getString("public_id"), rows.getString("message"),
                                    createdAt == null ? "" : createdAt.toString()));
                        }
                        return inbox;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        synchronized (OFFLINE_INBOX) {
            List<SwapProposal> inbox = new ArrayList<>();
            for (InboxEntry entry : OFFLINE_INBOX) {
                if (entry.recipientUserId == recipientUserId) inbox.add(entry.proposal);
            }
            Collections.reverse(inbox);
            return inbox;
        }
    }

    public boolean acceptProposal(long proposalId, User recipient) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                synchronized (OFFLINE_INBOX) {
                    for (int i = 0; i < OFFLINE_INBOX.size(); i++) {
                        InboxEntry entry = OFFLINE_INBOX.get(i);
                        if (entry.proposal.getId() == proposalId && entry.recipientUserId == recipient.getId()) {
                            OFFLINE_CONNECTIONS.add(new OfflineConnection(OFFLINE_IDS.getAndIncrement(),
                                    entry.senderUserId, entry.recipientUserId,
                                    entry.proposal.getSenderName(), recipient.getName()));
                            OFFLINE_INBOX.remove(i);
                            return true;
                        }
                    }
                }
                return false;
            }
            ensureSchema(connection);
            String sql = "INSERT INTO swap_connections (proposal_id, sender_user_id, recipient_user_id) "
                    + "SELECT id, sender_user_id, recipient_user_id FROM swap_proposals "
                    + "WHERE id = ? AND recipient_user_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, proposalId);
                statement.setInt(2, recipient.getId());
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean declineProposal(long proposalId, int recipientUserId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                synchronized (OFFLINE_INBOX) {
                    return OFFLINE_INBOX.removeIf(entry -> entry.proposal.getId() == proposalId
                            && entry.recipientUserId == recipientUserId);
                }
            }
            ensureSchema(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM swap_proposals WHERE id = ? AND recipient_user_id = ?")) {
                statement.setLong(1, proposalId);
                statement.setInt(2, recipientUserId);
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SwapConnection> getConnections(int userId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection != null) {
                ensureSchema(connection);
                String sql = "SELECT c.id, "
                        + "CASE WHEN c.sender_user_id = ? THEN recipient.name ELSE sender.name END AS other_name, "
                        + "CASE WHEN c.sender_user_id = ? THEN c.sender_completed ELSE c.recipient_completed END AS my_completed, "
                        + "CASE WHEN c.sender_user_id = ? THEN c.recipient_completed ELSE c.sender_completed END AS other_completed "
                        + "FROM swap_connections c JOIN users sender ON sender.id = c.sender_user_id "
                        + "JOIN users recipient ON recipient.id = c.recipient_user_id "
                        + "WHERE (c.sender_user_id = ? OR c.recipient_user_id = ?) AND c.status = 'ACTIVE' "
                        + "ORDER BY c.created_at DESC";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    for (int i = 1; i <= 5; i++) statement.setInt(i, userId);
                    try (ResultSet rows = statement.executeQuery()) {
                        List<SwapConnection> connections = new ArrayList<>();
                        while (rows.next()) {
                            connections.add(new SwapConnection(rows.getLong("id"), rows.getString("other_name"),
                                    rows.getBoolean("my_completed"), rows.getBoolean("other_completed")));
                        }
                        return connections;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        synchronized (OFFLINE_INBOX) {
            List<SwapConnection> result = new ArrayList<>();
            for (OfflineConnection connection : OFFLINE_CONNECTIONS) {
                if (!connection.active) continue;
                if (connection.senderUserId == userId) {
                    result.add(new SwapConnection(connection.id, connection.recipientName,
                            connection.senderCompleted, connection.recipientCompleted));
                } else if (connection.recipientUserId == userId) {
                    result.add(new SwapConnection(connection.id, connection.senderName,
                            connection.recipientCompleted, connection.senderCompleted));
                }
            }
            return result;
        }
    }

    public List<SwapMessage> getMessages(long connectionId, int userId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection != null) {
                ensureSchema(connection);
                String sql = "SELECT m.id, u.name, m.message, m.sent_at FROM swap_messages m "
                        + "JOIN users u ON u.id = m.sender_user_id JOIN swap_connections c ON c.id = m.connection_id "
                        + "WHERE c.id = ? AND (c.sender_user_id = ? OR c.recipient_user_id = ?) "
                        + "AND c.status = 'ACTIVE' ORDER BY m.id";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, connectionId);
                    statement.setInt(2, userId);
                    statement.setInt(3, userId);
                    try (ResultSet rows = statement.executeQuery()) {
                        List<SwapMessage> messages = new ArrayList<>();
                        while (rows.next()) {
                            Timestamp sentAt = rows.getTimestamp("sent_at");
                            messages.add(new SwapMessage(rows.getLong("id"), rows.getString("name"),
                                    rows.getString("message"), sentAt == null ? "" : sentAt.toString()));
                        }
                        return messages;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        synchronized (OFFLINE_INBOX) {
            for (OfflineConnection connection : OFFLINE_CONNECTIONS) {
                if (connection.id == connectionId && connection.active
                        && (connection.senderUserId == userId || connection.recipientUserId == userId)) {
                    return new ArrayList<>(connection.messages);
                }
            }
            return new ArrayList<>();
        }
    }

    public boolean sendMessage(long connectionId, int senderUserId, String message) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                synchronized (OFFLINE_INBOX) {
                    for (OfflineConnection chat : OFFLINE_CONNECTIONS) {
                        if (chat.id == connectionId && chat.active
                                && (chat.senderUserId == senderUserId || chat.recipientUserId == senderUserId)) {
                            User sender = findFallbackUser(senderUserId);
                            chat.messages.add(new SwapMessage(OFFLINE_IDS.getAndIncrement(),
                                    sender == null ? "SkillSwap member" : sender.getName(),
                                    message, LocalDateTime.now().toString()));
                            return true;
                        }
                    }
                }
                return false;
            }
            ensureSchema(connection);
            String sql = "INSERT INTO swap_messages (connection_id, sender_user_id, message) "
                    + "SELECT id, ?, ? FROM swap_connections WHERE id = ? AND status = 'ACTIVE' "
                    + "AND (sender_user_id = ? OR recipient_user_id = ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, senderUserId);
                statement.setString(2, message);
                statement.setLong(3, connectionId);
                statement.setInt(4, senderUserId);
                statement.setInt(5, senderUserId);
                return statement.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean confirmCompletion(long connectionId, int userId) {
        try (Connection connection = DBConnection.getConnection()) {
            if (connection == null) {
                synchronized (OFFLINE_INBOX) {
                    for (OfflineConnection chat : OFFLINE_CONNECTIONS) {
                        if (chat.id == connectionId && chat.active) {
                            if (chat.senderUserId == userId) chat.senderCompleted = true;
                            else if (chat.recipientUserId == userId) chat.recipientCompleted = true;
                            else return false;
                            if (chat.senderCompleted && chat.recipientCompleted) {
                                chat.messages.clear();
                                chat.active = false;
                            }
                            return true;
                        }
                    }
                    return false;
                }
            }
            ensureSchema(connection);
            connection.setAutoCommit(false);
            try {
                String column = "";
                try (PreparedStatement find = connection.prepareStatement(
                        "SELECT sender_user_id FROM swap_connections WHERE id = ? AND status = 'ACTIVE' AND (sender_user_id = ? OR recipient_user_id = ?)")) {
                    find.setLong(1, connectionId);
                    find.setInt(2, userId);
                    find.setInt(3, userId);
                    try (ResultSet row = find.executeQuery()) {
                        if (!row.next()) {
                            connection.rollback();
                            return false;
                        }
                        column = row.getInt(1) == userId ? "sender_completed" : "recipient_completed";
                    }
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE swap_connections SET " + column + " = TRUE WHERE id = ?")) {
                    update.setLong(1, connectionId);
                    update.executeUpdate();
                }
                boolean bothCompleted;
                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT sender_completed, recipient_completed FROM swap_connections WHERE id = ?")) {
                    check.setLong(1, connectionId);
                    try (ResultSet row = check.executeQuery()) {
                        bothCompleted = row.next() && row.getBoolean(1) && row.getBoolean(2);
                    }
                }
                if (bothCompleted) {
                    try (PreparedStatement delete = connection.prepareStatement(
                            "DELETE FROM swap_messages WHERE connection_id = ?")) {
                        delete.setLong(1, connectionId);
                        delete.executeUpdate();
                    }
                    try (PreparedStatement complete = connection.prepareStatement(
                            "UPDATE swap_connections SET status = 'COMPLETED', completed_at = CURRENT_TIMESTAMP WHERE id = ?")) {
                        complete.setLong(1, connectionId);
                        complete.executeUpdate();
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private User findFallbackUser(int id) {
        for (User user : UserDAO.getFallbackUsers()) if (user.getId() == id) return user;
        return null;
    }

    private void ensureSchema(Connection connection) throws SQLException {
        if (schemaReady) return;
        synchronized (SwapProposalDAO.class) {
            if (schemaReady) return;
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS swap_proposals ("
                        + "id BIGINT PRIMARY KEY AUTO_INCREMENT, sender_user_id INT NOT NULL, recipient_user_id INT NOT NULL, "
                        + "message TEXT NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "INDEX idx_swap_proposals_recipient (recipient_user_id), "
                        + "CONSTRAINT fk_swap_proposal_sender FOREIGN KEY (sender_user_id) REFERENCES users(id) ON DELETE CASCADE, "
                        + "CONSTRAINT fk_swap_proposal_recipient FOREIGN KEY (recipient_user_id) REFERENCES users(id) ON DELETE CASCADE)");
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS swap_connections ("
                        + "id BIGINT PRIMARY KEY AUTO_INCREMENT, proposal_id BIGINT NOT NULL UNIQUE, "
                        + "sender_user_id INT NOT NULL, recipient_user_id INT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', "
                        + "sender_completed BOOLEAN NOT NULL DEFAULT FALSE, recipient_completed BOOLEAN NOT NULL DEFAULT FALSE, "
                        + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, completed_at TIMESTAMP NULL, "
                        + "CONSTRAINT fk_swap_connection_proposal FOREIGN KEY (proposal_id) REFERENCES swap_proposals(id) ON DELETE CASCADE, "
                        + "CONSTRAINT fk_swap_connection_sender FOREIGN KEY (sender_user_id) REFERENCES users(id) ON DELETE CASCADE, "
                        + "CONSTRAINT fk_swap_connection_recipient FOREIGN KEY (recipient_user_id) REFERENCES users(id) ON DELETE CASCADE)");
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS swap_messages ("
                        + "id BIGINT PRIMARY KEY AUTO_INCREMENT, connection_id BIGINT NOT NULL, sender_user_id INT NOT NULL, "
                        + "message TEXT NOT NULL, sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "INDEX idx_swap_messages_connection (connection_id), "
                        + "CONSTRAINT fk_swap_message_connection FOREIGN KEY (connection_id) REFERENCES swap_connections(id) ON DELETE CASCADE, "
                        + "CONSTRAINT fk_swap_message_sender FOREIGN KEY (sender_user_id) REFERENCES users(id) ON DELETE CASCADE)");
            }
            schemaReady = true;
        }
    }

    private static final class InboxEntry {
        private final int senderUserId;
        private final int recipientUserId;
        private final SwapProposal proposal;

        private InboxEntry(int senderUserId, int recipientUserId, SwapProposal proposal) {
            this.senderUserId = senderUserId;
            this.recipientUserId = recipientUserId;
            this.proposal = proposal;
        }
    }

    private static final class OfflineConnection {
        private final long id;
        private final int senderUserId;
        private final int recipientUserId;
        private final String senderName;
        private final String recipientName;
        private final List<SwapMessage> messages = new ArrayList<>();
        private boolean senderCompleted;
        private boolean recipientCompleted;
        private boolean active = true;

        private OfflineConnection(long id, int senderUserId, int recipientUserId, String senderName, String recipientName) {
            this.id = id;
            this.senderUserId = senderUserId;
            this.recipientUserId = recipientUserId;
            this.senderName = senderName;
            this.recipientName = recipientName;
        }
    }
}
