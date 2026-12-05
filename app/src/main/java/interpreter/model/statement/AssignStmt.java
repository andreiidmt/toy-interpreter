package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.expression.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(id)){
            throw new StatementException("Variable " + id + " isn't declared.");
        }
        IValue val = exp.eval(symTable, state.getHeap());
        if (!val.getType().equals(symTable.lookup(id).getType())){
            throw new StatementException("Declared type of variable " + id + " and type of " +
                    " the assigned variable does not match.");
        }
        symTable.update(id, val);
        return Optional.empty();
    }

    @Override
    public String toString(){
        return id + " = " + exp;
    }
}
