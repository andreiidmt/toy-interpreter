package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.expression.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void firstEndsUpOnTopOfSecond() throws MyException {
        IStmt first = new VarDeclStmt("a", new IntType());
        IStmt second = new PrintStmt(new ValueExp(new IntValue(1)));
        new CompStmt(first, second).execute(state);
        assertEquals(first, state.getExeStack().pop());
        assertEquals(second, state.getExeStack().pop());
    }

    @Test
    void compCreatesNoThread() throws MyException {
        var stmt = new CompStmt(new NopStmt(), new NopStmt());
        assertTrue(stmt.execute(state).isEmpty());
    }

}