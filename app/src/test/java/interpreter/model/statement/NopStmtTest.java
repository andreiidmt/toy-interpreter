package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NopStmtTest {
    @Test
    void nopCreatesNoThread() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(new NopStmt().execute(state).isEmpty());
    }
}
