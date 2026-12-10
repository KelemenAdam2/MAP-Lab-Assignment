package model.stmt;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.PrgState;
import model.adt.IDictionary;
import model.exp.IExp;
import model.type.BoolType;
import model.type.IType;
import model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt { // S13
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean b)))
            throw new StatementException("cond: " + cond + " is not a boolean");
        if (b)
        {
            state.getExeStack().push(new WhileStmt(cond, body));
            state.getExeStack().push(body);
        }
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        body.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override public String toString() { return "(while (" + cond + ") " + body + ")"; }
}
