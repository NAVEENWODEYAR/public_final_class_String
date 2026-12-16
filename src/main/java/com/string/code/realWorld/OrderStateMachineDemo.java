/**
 * @author Naveen K Wodeyar
 * @date 16-Dec-2026
 */
package com.string.code.realWorld;

import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Demonstrates a finite state machine (FSM) for modeling an order lifecycle.
 *
 * <p>A state machine transitions between a finite set of {@link OrderState} values
 * in response to discrete {@link OrderEvent} triggers, rejecting invalid or
 * post-terminal events.</p>
 */
public class OrderStateMachineDemo {

    /**
     * Represents all valid lifecycle states of an order.
     */
    public enum OrderState {
        /** Initial state after checkout begins; payment has not yet completed. */
        CREATED,
        /** Payment succeeded; order is eligible for fulfillment or cancellation. */
        PAID,
        /** Handed off to a carrier; cancellation is no longer permitted. */
        SHIPPED,
        /** Terminal state indicating the customer received the order. */
        DELIVERED,
        /** Terminal state indicating the order was aborted before delivery. */
        CANCELLED
    }

    /**
     * Represents external stimuli or commands that may cause a state transition.
     */
    public enum OrderEvent {
        /** Customer payment succeeded. */
        PAY,
        /** Warehouse dispatched the package. */
        SHIP,
        /** Carrier confirmed delivery. */
        DELIVER,
        /** Order cancellation requested. */
        CANCEL
    }

    /**
     * Immutable lookup key pairing a source state with an incoming event.
     *
     * @param from  the state before the transition
     * @param event the event being evaluated
     */
    public record TransitionKey(OrderState from, OrderEvent event) {}

    /**
     * Encapsulates current state, allowed transitions, and transition side effects.
     */
    public static class OrderStateMachine {

        // Terminal states cannot transition to any other state once reached.
        private static final Set<OrderState> TERMINAL_STATES =
                EnumSet.of(OrderState.DELIVERED, OrderState.CANCELLED);

        // Central transition table defining every permitted (currentState, event) -> nextState rule.
        private static final Map<TransitionKey, OrderState> TRANSITIONS = Map.ofEntries(
                Map.entry(new TransitionKey(OrderState.CREATED, OrderEvent.PAY), OrderState.PAID),
                Map.entry(new TransitionKey(OrderState.CREATED, OrderEvent.CANCEL), OrderState.CANCELLED),
                Map.entry(new TransitionKey(OrderState.PAID, OrderEvent.SHIP), OrderState.SHIPPED),
                Map.entry(new TransitionKey(OrderState.PAID, OrderEvent.CANCEL), OrderState.CANCELLED),
                Map.entry(new TransitionKey(OrderState.SHIPPED, OrderEvent.DELIVER), OrderState.DELIVERED)
        );

        private OrderState currentState;

        /**
         * Creates a new state machine starting in the given initial state.
         *
         * @param initialState the starting {@link OrderState}; must not be {@code null}
         */
        public OrderStateMachine(OrderState initialState) {
            this.currentState = Objects.requireNonNull(initialState, "initialState must not be null");
        }

        /**
         * Returns the state the order is currently in.
         *
         * @return current {@link OrderState}
         */
        public OrderState getCurrentState() {
            return currentState;
        }

        /**
         * Checks whether the current state is terminal and no longer accepts transitions.
         *
         * @return {@code true} if in a terminal state, {@code false} otherwise
         */
        public boolean isTerminal() {
            return TERMINAL_STATES.contains(currentState);
        }

        /**
         * Attempts to advance the state machine using the supplied event.
         *
         * @param event incoming {@link OrderEvent}; must not be {@code null}
         * @return {@code true} if a valid transition occurred, {@code false} if ignored or rejected
         */
        public boolean trigger(OrderEvent event) {
            Objects.requireNonNull(event, "event must not be null");

            // Ignore further events once the lifecycle has reached a final outcome.
            if (isTerminal()) {
                System.out.printf("Ignored %-7s -> Order is already in terminal state %s.%n",
                        event, currentState);
                return false;
            }

            // Look up whether this event is allowed from the current state.
            OrderState nextState = TRANSITIONS.get(new TransitionKey(currentState, event));
            if (nextState == null) {
                System.out.printf("Rejected %-7s -> Invalid transition from %s.%n",
                        event, currentState);
                return false;
            }

            // Execute exit logic before mutating state, then update and run entry logic.
            onExit(currentState, event, nextState);
            OrderState previousState = currentState;
            currentState = nextState;
            onEnter(previousState, event, currentState);
            return true;
        }

        /**
         * Runs cleanup or release logic when leaving a specific state for a target state.
         *
         * @param from previous state being exited
         * @param event event triggering the transition
         * @param to target state being entered
         */
        private void onExit(OrderState from, OrderEvent event, OrderState to) {
            if (from == OrderState.CREATED && to == OrderState.PAID) {
                System.out.println("  [Action] Releasing temporary item reservation.");
            }
        }

        /**
         * Logs the transition and runs side effects associated with entering {@code to}.
         *
         * @param from previous state before the transition
         * @param event event that caused the transition
         * @param to newly active state
         */
        private void onEnter(OrderState from, OrderEvent event, OrderState to) {
            System.out.printf("Transition: %s --(%s)--> %s%n", from, event, to);
            switch (to) {
                case PAID -> System.out.println("  [Action] Payment confirmed; queuing for warehouse.");
                case SHIPPED -> System.out.println("  [Action] Carrier label generated; notifying buyer.");
                case DELIVERED -> System.out.println("  [Action] Order complete; enabling review prompt.");
                case CANCELLED -> System.out.println("  [Action] Restoring inventory and refunding if paid.");
                case CREATED -> {}
            }
        }
    }

    /**
     * Runs sample scenarios covering a normal fulfillment flow and invalid/cancelled paths.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("--- Happy Path ---");
        OrderStateMachine order1 = new OrderStateMachine(OrderState.CREATED);
        order1.trigger(OrderEvent.PAY);
        order1.trigger(OrderEvent.SHIP);
        order1.trigger(OrderEvent.DELIVER);
        order1.trigger(OrderEvent.CANCEL); // Rejected: DELIVERED is terminal

        System.out.println("\n--- Invalid Transition & Cancellation ---");
        OrderStateMachine order2 = new OrderStateMachine(OrderState.CREATED);
        order2.trigger(OrderEvent.SHIP);   // Rejected: unpaid order cannot ship
        order2.trigger(OrderEvent.PAY);
        order2.trigger(OrderEvent.CANCEL); // Allowed: paid order can still cancel before shipping
        order2.trigger(OrderEvent.SHIP);   // Ignored: CANCELLED is terminal
    }
}