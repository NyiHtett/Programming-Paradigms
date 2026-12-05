package edu.sjsu.fwjs;

import java.lang.classfile.Opcode;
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
    @Override
    public Expression visitBoolLiteral(FeatherweightJavaScriptParser.BoolLiteralContext ctx) {
        boolean val = Boolean.valueOf(ctx.BOOL().getText());
        return new ValueExpr(new BoolVal(val));
    }
    

    // 2. visitNullLiteral (Hannah)
    // wrong implementation on accident, please fix
    // @Override
    // public Expression visitNullLiteral(FeatherweightJavaScriptParser.NullLiteralContext ctx) {
    //     String val = Boolean.valueOf(ctx.NULL().getText());
    //     return new ValueExpr(new NullVal(val));
    // }


    // 3. visitVariableReference (Nyi)
    @Override 
    public Expression visitVariableReference(FeatherweightJavaScriptParser.VariableReferenceContext ctx) {
        String var = ctx.ID().getText();
        return new VarExpr(var);
    }

    // 4. visitVariableDeclaration (Hannah)

    // 5. visitAssignment (Nyi)
    @Override 
    public Expression visitAssignment(FeatherweightJavaScriptParser.AssignmentContext ctx) {
        String var = ctx.ID().getText();
        // we want to get expression from that specific node
        Expression exp = visit(ctx.expr()); 
        return new AssignExpr(var, exp);
    }

    // 6. visitMulDivMod (Nyi)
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

    // 8. visitComparison (Hannah)

    // 9. visitPrint (Nyi)
    @Override 
    public Expression visitPrint(FeatherweightJavaScriptParser.PrintContext ctx) {
        return new PrintExpr(visit(ctx.printStatement().expr()));
    }

    // 10. visitWhile (Hannah)

    // 11. visitFunction (Nyi)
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
}