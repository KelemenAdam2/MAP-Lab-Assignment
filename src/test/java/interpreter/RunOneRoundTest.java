package interpreter;

import controller.Controller;
import exceptions.MyException;
import model.PrgState;
import model.exp.ArithExp;
import model.exp.ArithOp;
import model.exp.ValueExp;
import model.stmt.IStmt;
import model.stmt.PrintStmt;
import model.value.IntValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.Repository;
import view.Examples;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RunOneRoundTest {
    @TempDir
    Path tempDir;

    private Controller controllerFor(IStmt program) {
        return new Controller(
                new Repository(PrgState.of(program), tempDir.resolve("test-log.txt").toString()),
                false
        );
    }

    @Test
    void forkCreatesASecondProgramStateInTheSameRound() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        int maxStates = 0;
        while (controller.runOneRound())
            maxStates = Math.max(maxStates, controller.getPrgList().size());
        assertEquals(2, maxStates);
        assertTrue(controller.isFinished());
    }

    @Test
    void roundByRoundGivesTheSameOutputAsAllStep() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        while (controller.runOneRound()) { }
        List<String> output = controller.getPrgList().getFirst().getOut().toList()
                .stream().map(Object::toString).toList();
        assertEquals(List.of("10", "30", "32", "30"), output);
    }

    @Test
    void aFinishedProgramIsNotExecutedAgain() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        while (controller.runOneRound()) { }
        assertFalse(controller.runOneRound()); // no exception, nothing happens
    }

    @Test
    void isFinishedReflectsExecutionLifecycle() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        assertFalse(controller.isFinished());
        assertEquals(1, controller.getPrgList().size());

        while (!controller.isFinished()) {
            assertTrue(controller.runOneRound());
        }

        assertTrue(controller.isFinished());
        // Completed state remains in repository after its final step so the GUI can display final Out/SymTable
        assertFalse(controller.getPrgList().isEmpty());
        assertEquals(List.of(new IntValue(2)), controller.getPrgList().getFirst().getOut().toList());
        assertFalse(controller.runOneRound());
    }

    @Test
    void shutdownIsSafeBeforeAndAfterExecution() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        assertDoesNotThrow(controller::shutdown);

        assertTrue(controller.runOneRound());
        assertDoesNotThrow(controller::shutdown);
        assertDoesNotThrow(controller::shutdown);
    }

    @Test
    void executionErrorThrowsMyException() {
        IStmt divisionByZero = new PrintStmt(
                new ArithExp(ArithOp.DIV, new ValueExp(new IntValue(1)), new ValueExp(new IntValue(0)))
        );
        Controller controller = controllerFor(divisionByZero);

        assertThrows(MyException.class, controller::runOneRound);
    }

    @Test
    void roundByRoundCollectsGarbageLikeAllStep() throws Exception {
        Controller controller = controllerFor(Examples.EX9);
        while (controller.runOneRound()) { }
        List<String> output = controller.getPrgList().getFirst().getOut().toList()
                .stream().map(Object::toString).toList();
        assertEquals(List.of("20"), output);
    }
}
