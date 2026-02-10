# **State Justification**

This section describes how the game state is represented in the implementation and justifies the responsibility assignments using object-oriented design principles.

### **Players**

Players are represented using the Player enumeration (PLAYER1 and PLAYER2). Each Worker stores its owning player using an owner attribute. This design simplifies player identification and avoids the overhead of maintaining separate player objects. Since players in this version of Santorini have no internal mutable state, representing them as an enumeration improves clarity and reduces unnecessary coupling.  
An alternative design would have been to represent players as full objects containing references to their workers. While this could make ownership relationships more explicit, it would introduce additional complexity without significant benefit for the core game logic.

### **Current Player**

The current player is stored in the Game class using the currentPlayer attribute. The Game class acts as the central controller for turn management and user interactions, making it the natural location for this state. This follows the Controller and Information Expert principles.  
An alternative would have been to store the current player within a separate turn-management object. However, this would add indirection and make simple turn switching more complicated.

### **Worker Locations**

Worker positions are stored in the Game class using a Map\<Worker, Position\>. In addition, each Field maintains a reference to the occupying worker through the occupant attribute. The map allows the game engine to efficiently retrieve the position of any worker when validating moves and builds, while the occupant field enables efficient occupancy checks on the grid.  
This design avoids expensive searches over the grid and keeps location management centralized. All position updates are performed through Game methods, ensuring consistency between the two representations.  
An alternative approach would have been to store positions only inside Worker objects. This would tightly couple workers to board structure and complicate occupancy checks.

### **Towers and Domes**

Tower and dome state is stored within the Field class using the attributes level and hasDome. Each field is responsible for maintaining the construction state of its square, following the Information Expert principle.  
A separate Tower class was considered, which would more closely match the domain model. However, since each field can contain at most one tower, representing towers through simple attributes reduces object overhead and improves simplicity.

### **Winner and Game Completion**

The winner of the game is stored in the Game class using the winner attribute. The game phase and finished state are also managed by Game. This ensures that end-of-game conditions are enforced consistently and prevents further actions after a win.  
An alternative design would have been to compute the winner dynamically by scanning the board. This approach was rejected because it would increase runtime complexity and complicate rule enforcement.  
