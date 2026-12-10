package model.stmt;

import exceptions.MyException;
import model.PrgState;
import model.adt.IDictionary;
import model.type.IType;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt second) implements IStmt { // S1

    @Override
    public Optional<PrgState> execute(PrgState state) {
        state.getExeStack().push(second);
        state.getExeStack().push(first);
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        return second.typecheck(first.typecheck(typeEnv));
    }

    @Override public String toString() { return "(" + first + "; " + second + ")"; }
}
