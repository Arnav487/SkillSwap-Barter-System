# SkillSwap UML Class Diagram

This diagram uses class boxes with attributes and operations, matching the style of the reference image.

```mermaid
classDiagram
    class User {
        -int id
        -String publicId
        -String name
        -String email
        -String skillOffered
        -String skillNeeded
        -String password
        -String availability
        -String exchangeMethod
        +getId() int
        +getPublicId() String
        +getName() String
        +getEmail() String
        +getSkillOffered() String
        +getSkillNeeded() String
    }

    class UserDAO {
        +insertUser(User) boolean
        +getUserByEmailAndPassword(String, String) User
        +updateUser(User) boolean
        +getAllUsers(int) List~User~
        +getMatchesForUser(User) List~User~
        +searchUsers(String, int) List~User~
        -ensurePublicIdSchema(Connection) void
    }

    class SwapProposal {
        -long id
        -String senderName
        -String senderPublicId
        -String message
        -String createdAt
        +getId() long
        +getSenderName() String
        +getMessage() String
    }

    class SwapConnection {
        -long id
        -String otherUserName
        -boolean currentUserCompleted
        -boolean otherUserCompleted
        +getId() long
        +getOtherUserName() String
        +isCurrentUserCompleted() boolean
        +isOtherUserCompleted() boolean
    }

    class SwapMessage {
        -long id
        -String senderName
        -String message
        -String sentAt
        +getId() long
        +getSenderName() String
        +getMessage() String
    }

    class SwapProposalDAO {
        +sendProposal(User, User, String) boolean
        +getInbox(int) List~SwapProposal~
        +acceptProposal(long, User) boolean
        +declineProposal(long, int) boolean
        +getConnections(int) List~SwapConnection~
        +getMessages(long, int) List~SwapMessage~
        +sendMessage(long, int, String) boolean
        +confirmCompletion(long, int) boolean
        -ensureSchema(Connection) void
    }

    class DBConnection {
        -String URL
        -String USER
        -String PASSWORD
        +getConnection() Connection
    }

    class LoginForm {
        -UserDAO userDAO
        -handleLogin() void
    }

    class UserRegistrationForm {
        -handleRegistration() void
    }

    class Dashboard {
        -User currentUser
        -UserDAO userDAO
        -SwapProposalDAO swapProposalDAO
        -refreshInbox() void
        -refreshConnections() void
        -openChat(SwapConnection) void
        -confirmSwapComplete(SwapConnection) void
    }

    LoginForm ..> UserDAO : authenticates
    UserRegistrationForm ..> UserDAO : creates account
    UserDAO ..> User : loads and saves
    UserDAO ..> DBConnection : database access
    Dashboard --> User : signed-in account
    Dashboard ..> UserDAO : profiles and matches
    Dashboard ..> SwapProposalDAO : proposals and chat
    SwapProposalDAO ..> DBConnection : database access
    SwapProposalDAO ..> User : proposal participants
    SwapProposalDAO ..> SwapProposal : inbox items
    SwapProposalDAO ..> SwapConnection : accepted swaps
    SwapProposalDAO ..> SwapMessage : connection chat
```

The proposal, connection, and message objects are loaded from the database by `SwapProposalDAO`. An accepted proposal creates a connection; messages belong to that connection and are deleted after both participants confirm completion.
