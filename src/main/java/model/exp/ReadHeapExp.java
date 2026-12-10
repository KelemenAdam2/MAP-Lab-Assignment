package model.exp;

import exceptions.MyException;
import exceptions.StatementException;
import exceptions.TypeCheckException;
import model.adt.IDictionary;
import model.adt.IHeap;
import model.type.IType;
import model.type.RefType;
import model.value.IValue;
import model.value.RefValue;

public record ReadHeapExp(IExp exp) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(exp.eval(symTable, heap) instanceof RefValue ref))
            throw new StatementException("rH: " + exp + " is not a reference");
        if (!heap.isDefined(ref.address()))
            throw new StatementException("rH: " + exp + " is not a defined address");
        return heap.get(ref.address());
    }

    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (exp.typecheck(typeEnv) instanceof RefType(IType inner))
            return inner;
        throw new TypeCheckException("the argument of " + this + " is not a reference");
    }

    @Override
    public String toString() {return "rH(" + exp + ")";}
}
