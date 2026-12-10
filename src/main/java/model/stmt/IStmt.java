package model.stmt;

import exceptions.MyException;
import model.PrgState;
import model.adt.IDictionary;
import model.type.IType;

import java.util.Optional;

public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
    IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv)
            throws MyException;
}
