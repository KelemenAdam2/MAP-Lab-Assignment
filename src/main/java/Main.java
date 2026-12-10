import controller.Controller;
import exceptions.MyException;
import model.PrgState;
import model.adt.MyDictionary;
import model.stmt.IStmt;
import repository.Repository;
import view.Examples;
import view.ExitCommand;
import view.RunExampleCommand;
import view.TextMenu;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4, Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11);
        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));
        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);
            var repo = new Repository(PrgState.of(program), "log" + (i + 1) + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(i + 1),
                    program.toString(), controller));
        }
        menu.show();

        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);
            try {
                program.typecheck(new MyDictionary<>()); // the static check
            } catch (MyException e) {
                System.out.println("Example " + (i + 1) + " rejected by the type checker: "
                        + e.getMessage());
                continue; // not executed
            }
            var repo = new Repository(PrgState.of(program), "log" + (i + 1) + ".txt");
            menu.addCommand(new RunExampleCommand(String.valueOf(i + 1),
                    program.toString(), new Controller(repo, true)));
        }

    }
}