package statements;

import exceptions.MyException;
import expressions.Exp;
import expressions.RelationalExp;
import expressions.VarExp;
import adt.MyIDictionary;
import adt.PrgState;
import types.IntType;
import types.Type;


public class ForStmt implements IStmt{
    private final String variable;
    private final Exp exp1;
    private final Exp exp2;
    private final Exp exp3;
    private final IStmt stmt;

    public ForStmt(String variable, Exp exp1, Exp exp2, Exp exp3, IStmt stmt) {
        this.variable = variable;
        this.exp1 = exp1;
        this.exp2 = exp2;
        this.exp3 = exp3;
        this.stmt = stmt;
    }

    @Override
    public PrgState execute(PrgState prgState) throws MyException {
        // Transform the for loop into:
        // int v; v=exp1; while(v<exp2) { stmt; v=exp3; }

        IStmt converted = new CompStmt(
                new VarDeclStmt(variable, new IntType()),
                new CompStmt(
                        new AssignStmt(variable, exp1),
                        new WhileStmt(
                                new RelationalExp("<", new VarExp(variable), exp2),
                                new CompStmt(stmt, new AssignStmt(variable, exp3))
                        )
                )
        );

        prgState.getStk().push(converted);

        return null;

    }

    @Override
    public MyIDictionary<String, Type> typecheck(MyIDictionary<String, Type> typeEnv) throws MyException {
        Type type = exp1.typecheck(typeEnv);
        if (!type.equals(new IntType()))
            throw new MyException("Type mismatch");

        MyIDictionary<String, Type> newEnv = typeEnv.clone();
        newEnv.put(variable, type);

        Type type2 = exp2.typecheck(newEnv);
        if (!type2.equals(new IntType()))
            throw new MyException("Type mismatch");

        Type type3 = exp3.typecheck(newEnv);
        if  (!type3.equals(new IntType()))
            throw new MyException("Type mismatch");

        stmt.typecheck(newEnv);

        return newEnv;
    }

    @Override
    public String toString(){
        return  String.format("for(%s=%s; %s<%s; %s=%s) {%s}",
        variable, exp1, variable, exp2, variable, exp3, stmt);
    }
}
