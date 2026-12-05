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

}