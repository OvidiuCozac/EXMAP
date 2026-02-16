package statements;

import adt.MyIDictionary;
import adt.PrgState;
import exceptions.MyException;
import expressions.Exp;
import expressions.NotExp;
import types.BoolType;
import types.Type;

public class RepeatUntilStmt implements IStmt{
    private final IStmt stmt;
    private final Exp exp;

    public RepeatUntilStmt(IStmt stmt, Exp exp){
        this.stmt = stmt;
        this.exp = exp;
    }

    @Override
    public PrgState execute(PrgState prgState) throws MyException {
        IStmt converted = new CompStmt(stmt, new WhileStmt(new NotExp(exp), stmt));
        prgState.getStk().push(converted);
        return null;
    }

    @Override
    public MyIDictionary<String, Type> typecheck(MyIDictionary<String, Type> typeEnv) throws MyException {
        Type type = exp.typecheck(typeEnv);
        if(type.equals(new BoolType())){
            stmt.typecheck(typeEnv.clone());
            return typeEnv;
        }
        else{
            throw new MyException("Condition in repeat-until must be boolean!");
        }
    }

    @Override
    public String toString(){
        return "(repeat " + stmt.toString() + "until " + exp.toString() + ")";
    }
}
