package com.craftinginterpreters.lox;

import java.util.HashMap;
import java.util.Map;

class Environment {
  final Environment enclosing;
  private final Map<String, EnvObject> values = new HashMap<>();

  class EnvObject {
    Object obj;
    boolean isInitialized;

    EnvObject(Object obj, boolean isInitialized) {
      this.obj = obj;
      this.isInitialized = isInitialized;
    }
  }

  Environment() {
    enclosing = null;
  }

  Environment(Environment enclosing) {
    this.enclosing = enclosing;
  }

  void define(String name, Object value, boolean isInitialized) {
    values.put(name, new EnvObject(value, isInitialized));
  }

  Object get(Token name) {
    if (values.containsKey(name.lexeme)) {
      if (!values.get(name.lexeme).isInitialized) {
        throw new RuntimeError(name,
            "Variable '" + name.lexeme + "' is not initialized.");
      }
      return values.get(name.lexeme).obj;
    }

    if (enclosing != null) return enclosing.get(name);

    throw new RuntimeError(name,
        "Undefined variable '" + name.lexeme + "'.");
  }

  void assign(Token name, Object value) {
    if (values.containsKey(name.lexeme)) {
      values.put(name.lexeme, new EnvObject(value, true));
      return;
    }

    if (enclosing != null) {
      enclosing.assign(name, value);
      return;
    }

    throw new RuntimeError(name,
        "Undefined variable '" + name.lexeme + "'.");
  }
}
