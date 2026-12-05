package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.statement.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void oneStepOnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void idsAreDistinct() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void isNotCompleted() throws MyException{
        PrgState first = PrgState.of(new NopStmt());
        assertTrue(first.isNotCompleted());
        first.oneStep();
        assertFalse(first.isNotCompleted());
    }

}
