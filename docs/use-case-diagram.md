# SkillSwap Use Case Diagram

This diagram shows the account, swap proposal, inbox, connection, and chat use cases in the SkillSwap application.

```mermaid
flowchart LR
    visitor[Prospective member]
    member[Registered member]

    subgraph skillswap[SkillSwap Barter System]
        register([Create account])
        login([Sign in])
        profile([Manage profile and skills])
        browse([Browse community skills])
        matches([View suggested matches])
        propose([Send swap proposal])
        inbox([Review inbox proposals])
        respond([Accept or decline proposal])
        connections([View active connections])
        chat([Exchange private chat messages])
        zoom([Share a Zoom meeting link])
        confirm([Confirm swap completion])
        close([Close connection after both confirm])
        purge([Delete chat messages])
    end

    visitor --> register
    visitor --> login

    member --> login
    member --> profile
    member --> browse
    member --> matches
    member --> propose
    member --> inbox
    member --> respond
    member --> connections
    member --> chat
    member --> zoom
    member --> confirm

    respond -->|accept creates connection| connections
    chat --> zoom
    confirm -->|both members confirm| close
    close --> purge

    classDef actor fill:#fff,stroke:#344054,stroke-width:1.5px,color:#101828;
    class visitor,member actor;
```

## Completion rule

Either participant may confirm first. The connection remains active while waiting for the other participant. After both confirm, SkillSwap closes the connection and deletes its chat messages.
