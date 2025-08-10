package com.craftinginterpreters.lox;

import java.util.List;

import static com.craftinginterpreters.lox.TokenType.*;

class Parser {
  private static class ParseError extends RuntimeException {}

  private final List<Token> tokens;
  private int current = 0;

  Parser(List<Token> tokens) {
    this.tokens = tokens;
  }

  Expr parse() {
    try {
      return expression();
    } catch (ParseError error) {
      return null;
    }
  }

  private Expr expression() {
    return comma();
  }

  private Expr comma() {
    return parseBinaryWithErrorProduction(this::ternary, "comma", COMMA);
  }

  private Expr ternary() {
    Expr condition = equality();

    if (match(QUESTION)) {
      Token questionTok = previous();
      Expr trueBranch = equality();
      consume(COLON, "Expect ':' after true branch.");
      Token colonTok = previous();
      Expr falseBranch = ternary();
      return new Expr.Ternary(condition, questionTok, trueBranch, colonTok, falseBranch);
    }

    return condition;
  }

  private Expr equality() {
    return parseBinaryWithErrorProduction(this::comparison, "equality", BANG_EQUAL, EQUAL_EQUAL);
  }

  private Expr comparison() {
    return parseBinaryWithErrorProduction(this::term, "comparison", GREATER, GREATER_EQUAL, LESS, LESS_EQUAL);
  }

  private Expr term() {
    return parseBinaryWithErrorProduction(this::factor, "term", MINUS, PLUS);
  }

  private Expr factor() {
    return parseBinaryWithErrorProduction(this::unary, "factor", SLASH, STAR);
  }

  private Expr unary() {
    if (match(BANG, MINUS)) {
      Token operator = previous();
      Expr right = unary();
      return new Expr.Unary(operator, right);
    }

    return primary();
  }

  private Expr primary() {
    if (match(FALSE)) return new Expr.Literal(false);
    if (match(TRUE)) return new Expr.Literal(true);
    if (match(NIL)) return new Expr.Literal(null);

    if (match(NUMBER, STRING)) {
      return new Expr.Literal(previous().literal);
    }

    if (match(LEFT_PAREN)) {
      Expr expr = expression();
      consume(RIGHT_PAREN, "Expect ')' after expression.");
      return new Expr.Grouping(expr);
    }

    throw error(peek(), "Expect expression.");
  }

  private Token consume(TokenType type, String message) {
    if (check(type)) return advance();

    throw error(peek(), message);
  }

  private ParseError error(Token token, String message) {
    Lox.error(token, message);
    return new ParseError();
  }

  // Helper method to avoid code duplication for binary operator error productions
  private Expr parseBinaryWithErrorProduction(
      java.util.function.Supplier<Expr> operandParser,
      String operatorName,
      TokenType... operators) {

    Token errToken = null;
    Expr expr = null;

    // Check for binary operator at the start (error production)
    if (match(operators)) {
      errToken = previous();
    } else {
      expr = operandParser.get();
    }

    // Parse remaining binary operators normally
    while (match(operators)) {
      Token operator = previous();
      Expr right = operandParser.get();
      expr = new Expr.Binary(expr, operator, right);
    }

    // Report error if we found an operator without left operand
    if (errToken != null) {
      throw error(errToken, "Expect operand before " + operatorName + " operator.");
    }

    return expr;
  }

  private void synchronize() {
    advance();

    while (!isAtEnd()) {
      if (previous().type == SEMICOLON) return;

      switch (peek().type) {
        case CLASS:
        case FUN:
        case VAR:
        case FOR:
        case IF:
        case WHILE:
        case PRINT:
        case RETURN:
          return;
      }

      advance();
    }
  }

  private boolean match(TokenType... types) {
    for (TokenType type : types) {
      if (check(type)) {
        advance();
        return true;
      }
    }

    return false;
  }

  private boolean check(TokenType type) {
    if (isAtEnd()) return false;
    return peek().type == type;
  }

  private Token advance() {
    if (!isAtEnd()) current++;
    return previous();
  }

  private boolean isAtEnd() {
    return peek().type == EOF;
  }

  private Token peek() {
    return tokens.get(current);
  }

  private Token previous() {
    return tokens.get(current - 1);
  }
}
