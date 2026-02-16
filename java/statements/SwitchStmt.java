package statements;

import adt.MyIDictionary;
import adt.PrgState;
import exceptions.MyException;
import expressions.Exp;
import expressions.RelationalExp;
import types.Type;

public class SwitchStmt implements IStmt {
    private final Exp exp;
    private final Exp exp1;
    private final Exp exp2;
    private final IStmt stmt1;
    private final IStmt stmt2;
    private final IStmt stmt3;

    public SwitchStmt(Exp exp, Exp exp1, Exp exp2, IStmt stmt1, IStmt stmt2, IStmt stmt3) {
        this.exp = exp;
        this.exp1 = exp1;
        this.exp2 = exp2;
        this.stmt1 = stmt1;
        this.stmt2 = stmt2;
        this.stmt3 = stmt3;
    }

    @Override
    public PrgState execute(PrgState state) throws MyException {
        // Create the converted statement:
        // if (exp == exp1) then stmt1 else (if (exp == exp2) then stmt2 else stmt3)
        IStmt converted = new IfStmt(
                new RelationalExp("==", exp, exp1),
                stmt1,
                new IfStmt(
                        new RelationalExp("==", exp, exp2),
                        stmt2,
                        stmt3
                )
        );

        // Push the new statement onto the execution stack
        state.getStk().push(converted);
        return null;
    }

    @Override
    public MyIDictionary<String, Type> typecheck(MyIDictionary<String, Type> typeEnv) throws MyException {
        Type type = exp.typecheck(typeEnv);
        Type type1 = exp1.typecheck(typeEnv);
        Type type2 = exp2.typecheck(typeEnv);

        // Verify if exp, exp1, and exp2 have the same type
        if (type.equals(type1) && type.equals(type2)) {
            // Typecheck the statements
            stmt1.typecheck(typeEnv.clone());
            stmt2.typecheck(typeEnv.clone());
            stmt3.typecheck(typeEnv.clone());
            return typeEnv;
        } else {
            throw new MyException("The types of the expressions in the switch statement do not match!");
        }
    }

    @Override
    public String toString() {
        return String.format("switch(%s) (case %s: %s) (case %s: %s) (default: %s)",
                exp, exp1, stmt1, exp2, stmt2, stmt3);
    }
}