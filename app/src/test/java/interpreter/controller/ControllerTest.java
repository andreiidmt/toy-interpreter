package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.expression.ReadHeapExp;
import interpreter.model.expression.ValueExp;
import interpreter.model.expression.VarExp;
import interpreter.model.statement.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1() throws Exception {
        PrgState state = run(Examples.ex1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2() throws Exception {
        PrgState state = run(Examples.ex2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3() throws Exception {
        PrgState state = run(Examples.ex3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception{
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception{
        run(Examples.ex1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void twoZeroEmptyFile() throws Exception{
        Path in = dir.resolve("test.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
    }

    @Test
    void ex5Prints5() throws Exception{
        PrgState s = run(Examples.ex5);
        assertEquals(new IntValue(5), s.getOut().get(0));
    }

    @Test
    void ex6PrintsBothReferences() throws Exception {
        PrgState s = run(Examples.ex6);
        assertEquals(new RefValue(1, new IntType()), s.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())), s.getOut().get(1));
    }

    @Test
    void ex7ReadsThroughBothReferences() throws Exception {
        PrgState s = run(Examples.ex7);
        assertEquals(new IntValue(20), s.getOut().get(0));
        assertEquals(new IntValue(25), s.getOut().get(1));
    }

    @Test
    void ex8WriteChangesTheHeapValue() throws Exception {
        PrgState s = run(Examples.ex8);
        assertEquals(new IntValue(20), s.getOut().get(0));
        assertEquals(new IntValue(35), s.getOut().get(1));
    }

    @Test
    void ex9PrintsTwentyWithTheSafeCollector() throws Exception {
        PrgState s = run(Examples.ex9);
        assertEquals(new IntValue(20), s.getOut().get(0));
    }

    @Test
    void ex10LoopCountsDownToZero() throws Exception {
        PrgState s = run(Examples.ex10);
        assertEquals(5, s.getOut().size());
        assertEquals(new IntValue(4), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(4));
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws MyException {
        PrgState running = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();
        var controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, completed)));
    }

    @Test
    void ex11RunsCorrectly() throws Exception{
        PrgState s = run(Examples.ex11);
        assertEquals(new IntValue(10), s.getOut().get(0));
        assertEquals(new IntValue(30), s.getOut().get(3));
        assertEquals(new IntValue(10), s.getSymTable().lookup("v"));
        assertEquals(new IntValue(30), s.getHeap().get(1));
    }

    @Test
    void collectorKeepsALocationReachableOnlyFromAChildThread() throws Exception {
        // fork(Ref int b; new(b, 7); print(rH(b))); nop; nop; nop; nop; nop
        IStmt child = new CompStmt(new VarDeclStmt("b", new RefType(new IntType())),
                new CompStmt(new NewStmt("b", new ValueExp(new IntValue(7))),
                        new PrintStmt(new ReadHeapExp(new VarExp("b")))));
        IStmt program = new CompStmt(new ForkStmt(child),
                new CompStmt(new NopStmt(),
                        new CompStmt(new NopStmt(),
                                new CompStmt(new NopStmt(),
                                        new CompStmt(new NopStmt(), new NopStmt())))));
        PrgState s = run(program);                  // the main thread never declares b
        assertEquals(List.of(new IntValue(7)), s.getOut().toList());
    }
}