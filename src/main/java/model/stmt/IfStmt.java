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
import model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt{// S5

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue c = cond.eval(state.getSymTable(),  state.getHeap());
        if (!(c instanceof BoolValue(boolean b)))
            throw new StatementException("condition is not a boolean");
        if (b)
            state.getExeStack().push(thenS);
        else
            state.getExeStack().push(elseS);
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        thenS.typecheck(typeEnv.copy());
        elseS.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override public String toString() { return "if " + cond + " then " + thenS + " else " + elseS; }
}
