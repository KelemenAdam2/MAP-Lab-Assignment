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

public record PrintStmt(IExp exp) implements IStmt { // S4
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        state.getOut().add(exp.eval(state.getSymTable(),  state.getHeap()));
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        exp.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override public String toString() { return "print(" + exp +")"; }
}
