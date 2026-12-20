```mermaid
classDiagram
    class GameObject
    class Entity
    class Enemy
    class Player
    class Hydra
    class Damageable { <<interface>> }
    class Interactable { <<interface>> }
    class World { <<interface>> }
    class HydraPhase { <<abstract>> }
    GameObject <|-- Entity
    Entity <|-- Player
    Entity <|-- Enemy
    Enemy <|-- Orc
    Enemy <|-- Crank
    Enemy <|-- Lurker
    Enemy <|-- Hydra
    Entity ..|> Damageable
    GameObject <|-- Chest
    GameObject <|-- Altar
    GameObject <|-- GoldenGate
    Interactable <|.. Chest
    Interactable <|.. Altar
    Interactable <|.. GoldenGate
    HydraPhase <|-- PrimeHydraState
    HydraPhase <|-- RageHydraState
    HydraPhase <|-- WeakHydraState
    Hydra o-- HydraPhase
    World <|.. GameWorld
    GameWorld o-- Player
    GameWorld o-- Enemy
    EnemyFactory ..> Enemy
    AppController --> GameWorld
    AppController --> GameLoop
    AppController ..> Repositories
    Repositories --> PlayerDao
    Repositories --> ScoreDao
    PlayerDao <|.. MySqlRepository
    PlayerDao <|.. LocalRepository
```
