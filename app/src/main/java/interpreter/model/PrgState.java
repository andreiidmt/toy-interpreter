package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.statement.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.TreeMap;

public class PrgState {
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private IHeap heap;
    private IStmt originalProgram;

    private final int id;
    private static int nextId = 1;

    private static synchronized int newId() {return nextId++;}

    public PrgState(IStack<IStmt> stack, IDictionary<String, IValue> sym,
                    IList<IValue> out, IDictionary<StringValue, BufferedReader> fileTable,
                    IHeap heap, IStmt program){
        this.exeStack = stack;
        this.symTable = sym;
        this.out = out;
        this.fileTable = fileTable;
        this.originalProgram = program;
        this.heap = heap;
        this.exeStack.push(originalProgram);
        this.id = newId();
    }

    public static PrgState of(IStmt program){
        return new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new MyDictionary<>(), new MyHeap(),
                    program);
    }

    public IStack<IStmt> getExeStack(){
        return this.exeStack;
    }

    public IDictionary<String, IValue> getSymTable(){
        return this.symTable;
    }

    public IList<IValue> getOut(){
        return this.out;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable(){return this.fileTable;}

    public IHeap getHeap() {return this.heap;}

    public IStmt getOriginalProgram(){
        return this.originalProgram;
    }

    public void setExeStack(IStack<IStmt> stack){
        this.exeStack = stack;
    }

    public void setSymTable(IDictionary<String, IValue> sym){
        this.symTable = sym;
    }

    public void setOut(IList<IValue> out){
        this.out = out;
    }

    public void setFileTable(IDictionary<StringValue, BufferedReader> fileTable){
        this.fileTable = fileTable;
    }

    public void setHeap(IHeap heap){this.heap = heap;}

    public void setOriginalProgram(IStmt program){
        this.originalProgram = program;
    }

    @Override
    public String toString(){
        return "Id: " + id + '\n' + "ExeStack: " + exeStack + "\n" + "SymTable: " + symTable + "\n" + "Out: " + out + "\n";
    }

    public String toLogString(){
        var sb = new StringBuilder();
        sb.append("Id: ").append(id).append('\n');
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append("\n"));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k,v)->sb.append(k).append(" --> ").append(v).append("\n"));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append("\n"));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append("\n"));
        sb.append("Heap:\n");
        new TreeMap<>(heap.getContent()).forEach((a, v) -> sb.append(a).append(" --> ").append(v).append("\n"));
        return sb.toString();
    }

    public int getId(){return id;}

    public boolean isNotCompleted(){ return !exeStack.isEmpty();}

    public Optional<PrgState> oneStep() throws MyException{
        if (exeStack.isEmpty()){
            throw new StatementException("program stack is empty");
        }
        IStmt crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }


}
