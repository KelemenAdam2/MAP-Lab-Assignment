package model.exp;

import exceptions.ExpressionException;
import exceptions.MyException;
import exceptions.TypeCheckException;
import model.adt.IDictionary;
import model.adt.IHeap;
import model.type.IType;
import model.value.IValue;

public record VarExp(String str) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException{
        if (symTable.isDefined(str)) return symTable.lookup(str);
        else throw new ExpressionException("variable " + str + " is not defined");
    }

    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(str))
            throw new TypeCheckException("variable " + str + " is not declared");
        return typeEnv.lookup(str);
    }

    @Override
    public String toString() {
        return str;
    }
}
