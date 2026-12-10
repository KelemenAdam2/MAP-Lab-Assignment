package model.stmt;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.PrgState;
import model.adt.IDictionary;
import model.exp.IExp;
import model.type.IType;
import model.type.RefType;
import model.value.IValue;
import model.value.RefValue;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp) implements IStmt { // S12
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        if (!symTable.isDefined(varName))
            throw new StatementException("new: " + varName + " is not declared");
        if (!(symTable.lookup(varName) instanceof RefValue ref))
            throw new StatementException("new: " + varName + " is not a reference");
        IValue value = exp.eval(symTable, heap);
        if (!value.getType().equals(ref.locationType()))
            throw new StatementException("new: " + exp + " has type " + value.getType()
                    + ", expected " + ref.locationType());
        if (!heap.isDefined(ref.address()))
            throw new StatementException("rH: " + exp + " is not a defined address");
        heap.update(ref.address(), value);
        return Optional.empty();
    }

    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException {
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("write heap: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);
        if (!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("write heap: the variable has type " + typeVar
                    + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override public String toString() { return "wH(" + varName + ", " + exp + ")"; }
}
