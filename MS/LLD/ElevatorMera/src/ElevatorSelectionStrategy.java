import java.util.List;

/**
 * Strategy interface for elevator selection algorithms.
 * Allows swapping different scheduling strategies without changing the controller.
 */
public interface ElevatorSelectionStrategy {

    /**
     * Select the most suitable elevator for the given request.
     *
     * @param request   The request containing floor and direction
     * @param elevators List of available elevators
     * @return The selected elevator, or null if none available
     */
    ElevatorCar selectElevator(Request request, List<ElevatorCar> elevators);
}
