package rush.hour.command;

import java.util.List;
import java.util.Objects;

public class InputHandler {

    private final List<Command> commands;

    public InputHandler(List<Command> commands) {
        this.commands = List.copyOf(Objects.requireNonNull(commands, "commands must not be null"));
    }

    public void handleInput(String input) {
        if (input == null) {
            return;
        }
        String normalized = input.trim();
        for (Command command : commands) {
            if (command.canProcess(normalized)) {
                command.process(normalized);
                return;
            }
        }
    }
}