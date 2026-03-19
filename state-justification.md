# State Justification

This section explains how the game state is represented and justifies the assignment of responsibilities using object oriented design principles.

### Players

Players are represented as Player objects. Each Player maintains a collection of its two Worker instances. This follows the Information Expert principle, as the player is the natural owner of its workers.  
An alternative would be to represent players as simple identifiers (e.g., an enumeration). While this would simplify representation, it would make ownership relationships less explicit and reduce clarity in modeling associations. Using objects improves extensibility and better reflects the domain.

### Current Player

The current player is stored in the Game class using the currentPlayer attribute. The Game class coordinates all game actions and turn transitions, making it the appropriate place to manage turn state. This follows the Controller pattern.  
An alternative design would introduce a separate turn management class. However, this would add unnecessary complexity and indirection for a relatively simple turn structure.

### Worker Locations

Worker locations are represented through the relationship between Worker and Cell. Each Cell maintains a reference to its current occupant (occupant), and each worker is always located on exactly one cell.  
This assigns responsibility to Cell as the Information Expert for occupancy, allowing efficient checks for whether a space is occupied and avoiding duplication of state.  
An alternative design would store a worker’s position inside the Worker (e.g., coordinates or a reference to a cell). While this could simplify accessing a worker’s location, it would require additional logic to determine whether a cell is occupied and could introduce inconsistencies if multiple representations of location are not kept synchronized. Using Cell as the single source of truth avoids this issue.

### Towers and Domes

Tower state is encapsulated in the Tower class, which is associated with a Cell. Each Tower stores its height and whether it has a dome.  
This follows the Information Expert principle, as the Tower is responsible for managing its own structure (e.g., increasing height and placing domes). Separating tower logic into its own class improves modularity and keeps Cell focused on board related responsibilities.  
An alternative would store tower data directly in Cell using primitive attributes. While simpler, this would mix responsibilities and make it harder to encapsulate tower specific behavior.

### Winner and Game State

The winner is stored in the Game class using the winner attribute. The Game class is responsible for detecting win conditions (e.g., reaching level 3\) and ensuring that no further actions occur after the game ends.  
This follows the Controller principle, as the Game manages overall system state and flow.  
An alternative would compute the winner dynamically by scanning the board after each move. However, storing the winner directly simplifies control flow and avoids repeated computation.

### Summary

The design assigns responsibilities using the Information Expert and Controller principles. The Game class manages global state and control flow, while Player, Worker, Cell, and Tower each manage their own relevant data. This results in a clear separation of concerns and a design that aligns with the object model.

