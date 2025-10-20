package com.craftinginterpreters.lox;

import java.util.List;
import java.util.stream.Collectors;

public class LoxArrayList {
  private final List<Object> elements;

  LoxArrayList(List<Object> elements) {
    this.elements = elements;
  }

  Object get(int index) {
    return elements.get(index);
  }

  void set(int index, Object value) {
    elements.set(index, value);
  }

  int size() {
    return elements.size();
  }

  Object getArrMethods(Token method) {
    switch (method.lexeme) {
      case "push":
        return new LoxCallable() {
          @Override
          public int arity() { return 1; }

          @Override
          public Object call(Interpreter interpreter,
                              List<Object> arguments) {
            if (arguments.size() != 1) {
              throw new RuntimeError(method, "Expected 1 argument but got " + arguments.size() +
                ".");
            }
            elements.add(arguments.get(0));
            return null;
          }

          @Override
          public String toString() { return "<native array push fn>"; }
        };
      default:
        throw new RuntimeError(method, "Unknown method: " + method.lexeme);
    }
  }

  @Override
  public String toString() {
    return "[" + elements.stream().map(Object::toString).
      collect(Collectors.joining(", ")) + "]";
  }
}
