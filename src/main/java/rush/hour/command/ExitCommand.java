package rush.hour.command;

import java.util.Locale;

public class ExitCommand implements Command {

    private final Runnable exitAction;

    public ExitCommand(Runnable exitAction) {
        this.exitAction = exitAction;
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null) {
            return false;
        }
        String lower = input.trim().toLowerCase(Locale.ROOT);
        return "exit".equals(lower) || "quit".equals(lower);
    }

    @Override
    public void process(String input) {
        if (exitAction != null) {
            exitAction.run();
        }
    }
}