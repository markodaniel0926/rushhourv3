package rush.hour.command;

public interface Command {

    boolean canProcess(String input);

    void process(String input);
}