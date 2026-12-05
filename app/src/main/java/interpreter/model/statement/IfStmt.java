package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.expression.IExp;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException{
        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean val))){
            throw new StatementException("Condition is not boolean.");
        }

        if (val){
            state.getExeStack().push(thenS);
        }
        else{
            state.getExeStack().push(elseS);
        }
        return Optional.empty();
    }

    @Override
    public String toString(){
        return "if " + cond + " then " + thenS + " else " + elseS;
    }

}
