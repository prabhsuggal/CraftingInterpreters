package com.craftinginterpreters.lox;

public class BreakException extends RuntimeException {
  public BreakException(String message) {
    super(message);
  }
}
