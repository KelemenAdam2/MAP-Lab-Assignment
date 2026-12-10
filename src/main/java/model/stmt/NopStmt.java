package model.stmt;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.PrgState;
import model.adt.IDictionary;
import model.type.BoolType;
import model.type.IType;
import model.value.BoolValue;
import model.value.IValue;

import java.util.Optional;

public record NopStmt() implements IStmt{ // S6

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        return typeEnv;
    }

    @Override public String toString() { return "nop"; }
}
