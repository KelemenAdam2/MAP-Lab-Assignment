package model.stmt;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.PrgState;
import model.adt.IDictionary;
import model.exp.IExp;
import model.type.IType;
import model.type.IntType;
import model.type.RefType;
import model.type.StringType;
import model.value.IntValue;
import model.value.StringValue;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {// S9
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(),  state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("ReadFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();

        if (!fileTable.isDefined(fileName))
            throw new StatementException("ReadFile: " + fileName + " is not open");

        if (!state.getSymTable().isDefined(varName))
            throw new StatementException("ReadFile: " + varName + " is not defined");

        if (!(state.getSymTable().lookup(varName) instanceof IntValue))
            throw new StatementException("ReadFile: " + varName + " is not a int");

        try {
            String line = fileTable.lookup(fileName).readLine();
            if (line == null) state.getSymTable().update(varName, new IntValue(0));
            else state.getSymTable().update(varName, new IntValue(Integer.parseInt(line.strip())));
        } catch (IOException e) {
            throw new StatementException("ReadFile: cannot open " + fileName + ": " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new StatementException("ReadFile: " + fileName + " is not a number");
        }
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("the expression of " + this + " is not a string");
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("read file: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        if (!typeVar.equals(new IntType()))
            throw new TypeCheckException("the variable of" + this + " is not a int");
        return typeEnv;
    }

    @Override public String toString() { return "ReadFile(" + exp + ")"; }
}
