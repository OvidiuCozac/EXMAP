package statements;

import adt.PrgState;
import adt.MyIDictionary;
import expressions.Exp;
import types.Type;
import types.BoolType;
import exceptions.MyException;

public class CondAssignStmt implements IStmt{
    private final String v;
    private final Exp exp1;
    private final Exp exp2;
    private final Exp exp3;

    public CondAssignStmt(String v, Exp exp1, Exp exp2, Exp exp3){
        this.v = v;
        this.exp1 = exp1;
        this.exp2 = exp2;
        this.exp3 = exp3;
    }

    @Override
    public PrgState execute(PrgState state) {
        IStmt converted = new IfStmt(exp1, new AssignStmt(v, exp2),  new AssignStmt(v, exp3));
        state.getStk().push(converted);
        return null;
    }

    @Override
    public MyIDictionary<String, Type> typecheck(MyIDictionary<String, Type> typeEnv) throws MyException {
        Type typeVar;

        try {
            typeVar = typeEnv.lookup(v);
        } catch (Exception e) {
            throw new MyException(e.getMessage());
        }


        Type typeExp1 = exp1.typecheck(typeEnv);
        Type typeExp2 = exp2.typecheck(typeEnv);
        Type typeExp3 = exp3.typecheck(typeEnv);

        if (typeExp1.equals(new BoolType())) {
            if (typeVar.equals(typeExp2) && typeVar.equals(typeExp3)) {
                return typeEnv;
            } else {
                throw new MyException("Type of var and result expressions don t match.");
            }
        } else {
            throw new MyException("The condition of Conditional Assignment is not of type bool");
        }

    }

    @Override
    public String toString() {
        return v + "=(" + exp1 +") ? " + exp2 + " : " + exp3;
    }
}
