package interpreter;

import exceptions.MyException;
import exceptions.TypeCheckException;
import model.adt.IDictionary;
import model.adt.MyDictionary;
import model.exp.*;
import model.stmt.*;
import model.type.*;
import model.value.*;
import org.junit.jupiter.api.Test;
import view.Examples;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    // --- Expressions ---

    @Test
    void valueExpressionsReturnTheirValueTypes() throws MyException {
        var env = emptyEnv();
        assertEquals(new IntType(), new ValueExp(new IntValue(5)).typecheck(env));
        assertEquals(new BoolType(), new ValueExp(new BoolValue(true)).typecheck(env));
        assertEquals(new StringType(), new ValueExp(new StringValue("hi")).typecheck(env));
        assertEquals(new RefType(new IntType()),
                new ValueExp(new RefValue(1, new IntType())).typecheck(env));
    }

    @Test
    void variableExpressionReturnsDeclaredTypeAndRejectsUndeclared() throws MyException {
        var env = emptyEnv();
        env.put("x", new IntType());
        assertEquals(new IntType(), new VarExp("x").typecheck(env));

        assertThrows(TypeCheckException.class, () -> new VarExp("y").typecheck(env));
    }

    @Test
    void arithmeticExpressionReturnsIntAndRejectsNonIntOperands() throws MyException {
        var env = emptyEnv();
        IExp valid = new ArithExp(ArithOp.ADD,
                new ValueExp(new IntValue(1)),
                new ValueExp(new IntValue(2)));
        assertEquals(new IntType(), valid.typecheck(env));

        IExp badLeft = new ArithExp(ArithOp.SUB,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(2)));
        assertThrows(TypeCheckException.class, () -> badLeft.typecheck(env));

        IExp badRight = new ArithExp(ArithOp.MUL,
                new ValueExp(new IntValue(1)),
                new ValueExp(new StringValue("a")));
        assertThrows(TypeCheckException.class, () -> badRight.typecheck(env));
    }

    @Test
    void logicExpressionReturnsBoolAndRejectsNonBoolOperands() throws MyException {
        var env = emptyEnv();
        IExp valid = new LogicExp(LogicOp.AND,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new BoolValue(false)));
        assertEquals(new BoolType(), valid.typecheck(env));

        IExp badLeft = new LogicExp(LogicOp.OR,
                new ValueExp(new IntValue(1)),
                new ValueExp(new BoolValue(false)));
        assertThrows(TypeCheckException.class, () -> badLeft.typecheck(env));

        IExp badRight = new LogicExp(LogicOp.AND,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(0)));
        assertThrows(TypeCheckException.class, () -> badRight.typecheck(env));
    }

    @Test
    void relationalExpressionReturnsBoolAndRejectsNonIntOperands() throws MyException {
        var env = emptyEnv();
        IExp valid = new RelationalExp(RelOp.LT,
                new ValueExp(new IntValue(1)),
                new ValueExp(new IntValue(2)));
        assertEquals(new BoolType(), valid.typecheck(env));

        IExp badLeft = new RelationalExp(RelOp.EQ,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(2)));
        assertThrows(TypeCheckException.class, () -> badLeft.typecheck(env));

        IExp badRight = new RelationalExp(RelOp.GE,
                new ValueExp(new IntValue(1)),
                new ValueExp(new BoolValue(false)));
        assertThrows(TypeCheckException.class, () -> badRight.typecheck(env));
    }

    @Test
    void readHeapReturnsReferencedTypeAndRejectsNonReference() throws MyException {
        var env = emptyEnv();
        env.put("r", new RefType(new RefType(new IntType())));
        env.put("n", new IntType());

        assertEquals(new RefType(new IntType()), new ReadHeapExp(new VarExp("r")).typecheck(env));
        assertEquals(new IntType(), new ReadHeapExp(new ReadHeapExp(new VarExp("r"))).typecheck(env));

        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(new VarExp("n")).typecheck(env));
    }

    // --- Declarations and assignment ---

    @Test
    void declarationAddsVariableToTypeEnv() throws MyException {
        var env = new VarDeclStmt("v", new IntType()).typecheck(emptyEnv());
        assertTrue(env.isDefined("v"));
        assertEquals(new IntType(), env.lookup("v"));
    }

    @Test
    void duplicateDeclarationIsRejected() {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new VarDeclStmt("v", new BoolType()));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void assignmentToUndeclaredVariableIsRejected() {
        IStmt program = new AssignStmt("v", new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    // --- Scope and control statements ---

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new IfStmt(new VarExp("c"),
                        new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void ifConditionMustBeBool() {
        IStmt program = new IfStmt(
                new ValueExp(new IntValue(1)),
                new NopStmt(),
                new NopStmt());
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInWhileBodyIsUnknownAfterTheWhile() {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new WhileStmt(new VarExp("c"),
                        new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void whileConditionMustBeBool() {
        IStmt program = new WhileStmt(
                new ValueExp(new IntValue(1)),
                new NopStmt());
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInForkIsUnknownAfterTheFork() {
        IStmt program = new CompStmt(
                new ForkStmt(new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    // --- Heap and file statements ---

    @Test
    void newStmtRejectsWrongTypeOrNonReference() {
        IStmt wrongType = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> wrongType.typecheck(emptyEnv()));

        IStmt nonRef = new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new NewStmt("a", new ValueExp(new IntValue(1))));
        assertThrows(TypeCheckException.class, () -> nonRef.typecheck(emptyEnv()));
    }

    @Test
    void writeHeapRejectsWrongTypeOrNonReference() {
        IStmt wrongType = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new WriteHeapStmt("a", new ValueExp(new BoolValue(false))));
        assertThrows(TypeCheckException.class, () -> wrongType.typecheck(emptyEnv()));

        IStmt nonRef = new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new WriteHeapStmt("a", new ValueExp(new IntValue(1))));
        assertThrows(TypeCheckException.class, () -> nonRef.typecheck(emptyEnv()));
    }

    @Test
    void openRFileRejectsNonString() {
        IStmt program = new OpenRFileStmt(new ValueExp(new IntValue(5)));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void readFileRejectsNonIntVariableAndNonStringPath() {
        IStmt nonIntVar = new CompStmt(
                new VarDeclStmt("f", new StringType()),
                new CompStmt(new VarDeclStmt("v", new BoolType()),
                        new ReadFileStmt(new VarExp("f"), "v")));
        assertThrows(TypeCheckException.class, () -> nonIntVar.typecheck(emptyEnv()));

        IStmt nonStringPath = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new ReadFileStmt(new ValueExp(new IntValue(1)), "v"));
        assertThrows(TypeCheckException.class, () -> nonStringPath.typecheck(emptyEnv()));
    }

    @Test
    void closeRFileRejectsNonString() {
        IStmt program = new CloseRFileStmt(new ValueExp(new BoolValue(true)));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    // --- Examples ---

    @Test
    void allExamplesAreWellTyped() throws MyException {
        var programs = List.of(
                Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8,
                Examples.EX9, Examples.EX10, Examples.EX11
        );
        for (IStmt program : programs) {
            program.typecheck(emptyEnv()); // must not throw
        }
    }

    @Test
    void illTypedExamplesAreRejected() {
        var illTyped = List.of(
                Examples.EX12, Examples.EX13, Examples.EX14, Examples.EX15,
                Examples.EX16, Examples.EX17, Examples.EX18
        );
        for (IStmt program : illTyped) {
            assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
        }
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new IfStmt(new RelationalExp(RelOp.LT, new VarExp("v"),
                        new ValueExp(new IntValue(1))),
                        new PrintStmt(new VarExp("v")),
                        new PrintStmt(new ArithExp(ArithOp.ADD,
                                new ValueExp(new BoolValue(true)),
                                new ValueExp(new IntValue(1))))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }
}
