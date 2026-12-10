package model.exp;

import exceptions.ExpressionException;
import exceptions.MyException;
import exceptions.TypeCheckException;
import model.adt.IDictionary;
import model.adt.IHeap;
import model.type.BoolType;
import model.type.IType;
import model.type.IntType;
import model.value.BoolValue;
import model.value.IValue;

public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!(left.eval(symTable, heap) instanceof BoolValue(boolean b1)))
            throw new ExpressionException("first operand is not a boolean");
        if (!(right.eval(symTable, heap) instanceof BoolValue(boolean b2)))
            throw new ExpressionException("second operand is not a boolean");
        return switch (op) {
            case AND -> new BoolValue(b1 && b2);
            case OR -> new BoolValue(b1 || b2);
        };
    }

    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typecheck(typeEnv);
        IType t2 = right.typecheck(typeEnv);
        if (!t1.equals(new BoolType()))
            throw new TypeCheckException("first operand of " + this + " is not an boolean");
        if (!t2.equals(new BoolType()))
            throw new TypeCheckException("second operand of " + this + " is not an boolean");
        return new BoolType();
    }

    @Override
    public String toString() { return "(" + left + " " + op + "  " + right + ")"; }
}
