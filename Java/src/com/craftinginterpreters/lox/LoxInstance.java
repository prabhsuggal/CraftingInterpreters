package com.craftinginterpreters.lox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

class LoxInstance {
  private final LoxClass klass;
  private final Interpreter interpreter;
  private final Map<String, Object> fields = new HashMap<>();

  LoxInstance(LoxClass klass, Interpreter interpreter) {
    this.interpreter = interpreter;
    this.klass = klass;
  }

  Object get(Token name) {
    if (fields.containsKey(name.lexeme)) {
      return fields.get(name.lexeme);
    }

    LoxFunction getter = klass.findGetter(name.lexeme);
    if (getter != null) return getter.bind(this).call(interpreter, new ArrayList<>());

    LoxFunction method = klass.findMethod(name.lexeme);
    if (method != null) return method.bind(this);

    LoxFunction staticMethod = klass.findStaticMethod(name.lexeme);
    if (staticMethod != null) return staticMethod;

    throw new RuntimeError(name,
        "Undefined property '" + name.lexeme + "'.");
  }

  void set(Token name, Object value) {
    fields.put(name.lexeme, value);
  }

  @Override
  public String toString() {
    return klass.name + " instance";
  }
}
