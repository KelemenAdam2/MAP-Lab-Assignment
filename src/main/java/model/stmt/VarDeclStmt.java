package model.stmt;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.PrgState;
import model.adt.IDictionary;
import model.type.IType;
import model.value.BoolValue;
import model.value.IValue;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt { // S3

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (state.getSymTable().isDefined(name))
            throw new StatementException(name + " already declared");

        state.getSymTable().put(name,type.defaultValue());
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (typeEnv.isDefined(name))
            throw new TypeCheckException("variable " + name + " is already declared");
        typeEnv.put(name, type);
        return typeEnv;
    }

    @Override public String toString() { return type + " " + name; }
}
