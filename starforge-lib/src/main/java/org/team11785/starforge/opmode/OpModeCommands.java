package org.team11785.starforge.opmode;

import java.util.HashMap;
import java.util.Map;
import org.wpilib.command2.Command;

/**
 * The commands of one robot mode, picked by name on the Driver Station. When nothing is picked, or
 * what is picked belongs to another mode, the default runs.
 */
public class OpModeCommands {
  private static final String NO_GROUP = "";

  private final OpModeRegistry registry;
  private final Map<Long, Command> commandsById = new HashMap<>();
  private final Command defaultCommand;

  /** The default is listed too, so a drive team can see and pick it. */
  public OpModeCommands(OpModeRegistry registry, String defaultName, Command defaultCommand) {
    this.registry = registry;
    this.defaultCommand = defaultCommand;
    add(defaultName, defaultCommand);
  }

  public void add(String name, Command command) {
    add(name, NO_GROUP, command);
  }

  public void add(String name, String group, Command command) {
    commandsById.put(registry.add(name, group), command);
  }

  public Command selected() {
    return commandsById.getOrDefault(registry.selectedId(), defaultCommand);
  }
}
