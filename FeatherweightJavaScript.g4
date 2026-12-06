/**
 * Authors: Htet, Nyi and Roddy, Hannah
 * CS152 Fall 2026
 */

grammar FeatherweightJavaScript;
@header { package edu.sjsu.fwjs.parser; }

// PART 1: LEXER RULES 

// Reserved words
IF          : 'if' ;
ELSE        : 'else' ;
WHILE       : 'while' ;
FUNCTION   : 'function' ;
VAR         : 'var' ;
PRINT       : 'print' ;

// Literals
INT         : '0' | [1-9] [0-9]*;
BOOL        : 'true' | 'false' ;
NULL        : 'null' ;

// Symbols
ADD         : '+' ;
SUB         : '-' ;
MUL         : '*' ;
DIV         : '/' ;
MOD         : '%' ;
GT          : '>' ;
LT          : '<' ;
GE          : '>=' ;
LE          : '<=' ;
EQ          : '==' ;
ASSIGN      : '=' ;
SEMI        : ';' ;

// Identifiers
ID : [a-zA-Z_] [a-zA-Z0-9_]* ;

// Whitespace and comments
NEWLINE       : '\r'? '\n' -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;
LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
WS            : [ \t]+ -> skip ;

// PART 2: PARSER RULES
/** starting rules **/
prog: stat+ ;

 stat:  expr SEMI         #bareExpr
    | IF '(' expr ')' block ELSE block      #IfThenElse
    | IF '(' expr ')' block       #IfThen
    | whileStatement           #While
    | printStatement           #Print
    | '{' stat* '}'                #blockStat
    | SEMI                     #EmptyStatement
    ;
    
 block: '{' stat* '}'   #fullBlock
    | stat              #simpBlock
    ;

ifThenElseStatement : IF '(' expr ')' block (ELSE block)? ;
ifStatement : IF '(' expr ')' block ;

whileStatement : WHILE '(' expr ')' block;

printStatement : PRINT expr SEMI;

// expressions
expr: expr op=( MUL | DIV | MOD) expr #MulDivMod
    | expr op=( ADD | SUB ) expr       #AddSub
    | expr op=( LT | LE | GT | GE | EQ) expr #Comparison
    | FUNCTION '(' (ID (',' ID)*)? ')' '{' stat* '}' #Function
    | ID '(' (expr (',' expr)*)? ')'                #FunctionApplication
    | VAR ID ASSIGN expr                            #VariableDeclaration
    | ID                                            #VariableReference
    | ID ASSIGN expr                                #Assignment
    | INT                                           #int
    | BOOL                                          #BoolLiteral
    | NULL                                          #NullLiteral
    | '(' expr ')'                                  #parens
    ;