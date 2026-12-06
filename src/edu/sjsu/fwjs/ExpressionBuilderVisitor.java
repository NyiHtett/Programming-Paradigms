package edu.sjsu.fwjs;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.fwjs.parser.FeatherweightJavaScriptBaseVisitor;
import edu.sjsu.fwjs.parser.FeatherweightJavaScriptParser;

public class ExpressionBuilderVisitor extends FeatherweightJavaScriptBaseVisitor<Expression>{
    @Override
    public Expression visitProg(FeatherweightJavaScriptParser.ProgContext ctx) {
        List<Expression> stmts = new ArrayList<Expression>();
        for (int i=0; i<ctx.stat().size(); i++) {
            Expression exp = visit(ctx.stat(i));
            if (exp != null) stmts.add(exp);
        }
        return listToSeqExp(stmts);
    }

    @Override
    public Expression visitBareExpr(FeatherweightJavaScriptParser.BareExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Expression visitIfThenElse(FeatherweightJavaScriptParser.IfThenElseContext ctx) {
        Expression cond = visit(ctx.expr());
        Expression thn = visit(ctx.block(0));
        Expression els = visit(ctx.block(1));
        return new IfExpr(cond, thn, els);
    }

    @Override
    public Expression visitIfThen(FeatherweightJavaScriptParser.IfThenContext ctx) {
        Expression cond = visit(ctx.expr());
        Expression thn = visit(ctx.block());
        return new IfExpr(cond, thn, null);
    }

    @Override
    public Expression visitInt(FeatherweightJavaScriptParser.IntContext ctx) {
        int val = Integer.valueOf(ctx.INT().getText());
        return new ValueExpr(new IntVal(val));
    }

    @Override
    public Expression visitParens(FeatherweightJavaScriptParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Expression visitFullBlock(FeatherweightJavaScriptParser.FullBlockContext ctx) {
        List<Expression> stmts = new ArrayList<Expression>();
        for (int i=1; i<ctx.getChildCount()-1; i++) {
            Expression exp = visit(ctx.getChild(i));
            stmts.add(exp);
        }
        return listToSeqExp(stmts);
    }

    /**
     * Converts a list of expressions to one sequence expression,
     * if the list contained more than one expression.
     */
    private Expression listToSeqExp(List<Expression> stmts) {
        if (stmts.isEmpty()) return null;
        Expression exp = stmts.get(0);
        for (int i=1; i<stmts.size(); i++) {
            exp = new SeqExpr(exp, stmts.get(i));
        }
        return exp;
    }

    @Override
    public Expression visitSimpBlock(FeatherweightJavaScriptParser.SimpBlockContext ctx) {
        return visit(ctx.stat());
    }

    // ===== TODO: remaining visitor methods =====

    /** Context
     * ctx - grabs the current parse-tree, methods choose the specific nodes
     * evaluate in order to get values using expression's methods
     */

    // 1. visitBoolLiteral (Nyi)
     /**
     * Turns a true/false literal into an expression.
     * Grammar: BOOL
     *
     * @param ctx the bool literal
     * @return a ValueExpr holding a BoolVal
     */
    @Override
    public Expression visitBoolLiteral(FeatherweightJavaScriptParser.BoolLiteralContext ctx) {
        boolean val = Boolean.valueOf(ctx.BOOL().getText());
        return new ValueExpr(new BoolVal(val));
    }
    

    // 2. visitNullLiteral (Hannah)
    /**
     * Turns null into an expression.
     * Grammar: NULL
     *
     * @param ctx the null literal
     * @return a ValueExpr holding a NullVal
     */
    @Override
    public Expression visitNullLiteral(FeatherweightJavaScriptParser.NullLiteralContext ctx) {
        String val = ctx.NULL().getText();
        return new ValueExpr(new NullVal());
    }


    // 3. visitVariableReference (Nyi)
    /**
     * Makes an expression that looks up a variable by name.
     * Grammar: ID
     *
     * @param ctx the variable name node
     * @return a VarExpr for that variable
     */
    @Override 
    public Expression visitVariableReference(FeatherweightJavaScriptParser.VariableReferenceContext ctx) {
        String var = ctx.ID().getText();
        return new VarExpr(var);
    }

    // 4. visitVariableDeclaration (Hannah)
    /**
     * Declares a new variable in the local scope (var x = expr).
     * Grammar: VAR ID ASSIGN expr
     *
     * @param ctx the var declaration node
     * @return a VarDeclExpr with the name and value
     */
    @Override 
    public Expression visitVariableDeclaration(FeatherweightJavaScriptParser.VariableDeclarationContext ctx) {
        String var = ctx.ID().getText();
        Expression exp = visit(ctx.expr());
        return new VarDeclExpr(var, exp);
    }

    // 5. visitAssignment (Nyi)
    /**
     * Updates an existing variable (x = expr).
     * Grammar: ID ASSIGN expr
     *
     * @param ctx the assignment node
     * @return an AssignExpr with the name and new value
     */
    @Override 
    public Expression visitAssignment(FeatherweightJavaScriptParser.AssignmentContext ctx) {
        String var = ctx.ID().getText();
        // we want to get expression from that specific node
        Expression exp = visit(ctx.expr()); 
        return new AssignExpr(var, exp);
    }

    // 6. visitMulDivMod (Nyi)
     /**
     * Handles *, / and %.
     * Grammar: MUL DIV MOD expr
     *
     * @param ctx the operation node
     * @return a BinOpExpr with the right op and both sides
     * @throws RuntimeException if the operator isn't *, / or %
     */
    @Override 
    public Expression visitMulDivMod(FeatherweightJavaScriptParser.MulDivModContext ctx) {
        Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op;
        switch (ctx.op.getType()) {
            case FeatherweightJavaScriptParser.MUL:
                op = Op.MULTIPLY; 
                break;
            case FeatherweightJavaScriptParser.DIV:
                op = Op.DIVIDE; 
                break;
            case FeatherweightJavaScriptParser.MOD:
                op = Op.MOD; 
                break;
            default:
                throw new RuntimeException("Unexpected operator: " + ctx.op.getText());
        }
        return new BinOpExpr(op, first, second);
    }

    // 7. visitAddSub (Hannah)
    /**
     * Handles + and -.
     * Grammar: ADD SUB expr
     *
     * @param ctx the operation node
     * @return a BinOpExpr with the right op and both sides
     * @throws RuntimeException if the operator isn't + or -
     */
    @Override 
    public Expression visitAddSub(FeatherweightJavaScriptParser.AddSubContext ctx) {
         Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op;
        switch (ctx.op.getType()) {
            case FeatherweightJavaScriptParser.ADD:
                op = Op.ADD; 
                break;
            case FeatherweightJavaScriptParser.SUB:
                op = Op.SUBTRACT; 
                break;
            default:
                throw new RuntimeException("Unexpected operator: " + ctx.op.getText());
        }
        return new BinOpExpr(op, first, second);
    }

    // 8. visitComparison (Hannah)
    /**
     * Handles <, <=, >, >= and ==.
     * Grammar: LT LE GT GE EQ expr
     *
     * @param ctx the comparison node
     * @return a BinOpExpr with the right op and both sides
     * @throws RuntimeException if the operator isn't a comparison
     */
    @Override 
    public Expression visitComparison(FeatherweightJavaScriptParser.ComparisonContext ctx) {
         Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op;
        switch (ctx.op.getType()) {
            case FeatherweightJavaScriptParser.LT:
                op = Op.LT; 
                break;
            case FeatherweightJavaScriptParser.LE:
                op = Op.LE; 
                break;
            case FeatherweightJavaScriptParser.GT:
                op = Op.GT;
                break;
             case FeatherweightJavaScriptParser.GE:
                op = Op.GE;
                break;
             case FeatherweightJavaScriptParser.EQ:
                op = Op.EQ; 
                break;
            default:
                throw new RuntimeException("Unexpected operator: " + ctx.op.getText());
        }
        return new BinOpExpr(op, first, second);
    }

    // 9. visitPrint (Nyi)
    /**
     * Makes a print expression (print expr;)
     * Grammar: printStatement
     *
     * @param ctx the print statement node
     * @return a PrintExpr wrapping the thing to print
     */
    @Override 
    public Expression visitPrint(FeatherweightJavaScriptParser.PrintContext ctx) {
        return new PrintExpr(visit(ctx.printStatement().expr()));
    }

    // 10. visitWhile (Hannah)
    /**
     * Makes a while loop with a condition and body
     * Grammar: whileStatement
     *
     * @param ctx the while statement node
     * @return a WhileExpr with the condition and body
     */
    @Override 
    public Expression visitWhile(FeatherweightJavaScriptParser.WhileContext ctx) {
        Expression cond = visit(ctx.whileStatement().expr());
        Expression body = visit(ctx.whileStatement().block());
        return new WhileExpr(cond, body);
    }

    // 11. visitFunction (Nyi)
    /**
     * Makes a function declaration which evaluates to a closure.
     * Grabs the param names, then joins the body statements into one expression
     * Grammar: FUNCTION (params) {stat*}
     *
     * @param ctx the function declaration node
     * @return a FunctionDeclExpr with the params and body
     */
    @Override 
    public Expression visitFunction(FeatherweightJavaScriptParser.FunctionContext ctx) {
        /**
         * repetitively set the ID
         * repetitively set the statements to the body
         */
        List<String> params = new ArrayList<String>(); 
        for (int i=0; i<ctx.ID().size(); i++) {
            String newID = ctx.ID(i).getText();
            params.add(newID);
        }
        List<Expression> stmts = new ArrayList<Expression>();
        for (int i=0; i<ctx.stat().size(); i++) {
            Expression exp = visit(ctx.stat(i));
            if (exp != null) stmts.add(exp);
        }
        Expression body =  listToSeqExp(stmts);
        return new FunctionDeclExpr(params, body);
    }

    // 12. visitFunctionApplication (Hannah)
    /**
     * Makes a function call. Looks up the function by name
     * and builds each argument.
     * Grammar: ID (args)
     *
     * @param ctx the function call node
     * @return a FunctionAppExpr with the function and its args
     */
    @Override 
    public Expression visitFunctionApplication(FeatherweightJavaScriptParser.FunctionApplicationContext ctx) {
        Expression func = new VarExpr(ctx.ID().getText());
        List<Expression> args = new ArrayList<Expression>();
        for (int i=0; i<ctx.expr().size(); i++) {
            Expression exp = visit(ctx.expr(i));
            args.add(exp);
        }
        return new FunctionAppExpr(func, args);
    }
}