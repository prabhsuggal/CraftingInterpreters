package com.craftinginterpreters.lox;

import java.util.List;
import java.util.Map;

class LoxClass extends LoxInstance implements LoxCallable {
  final String name;
  private final Interpreter interpreter;
  private final Map<String, LoxFunction> methods;
  private final Map<String, LoxFunction> staticMethods;
  private final Map<String, LoxFunction> getters;

  LoxClass(String name, Interpreter interpreter, Map<String, LoxFunction> methods, Map<String, LoxFunction> staticMethods,
    Map<String, LoxFunction> getters) {
    super(null, null);
    this.name = name;
    this.interpreter = interpreter;
    this.methods = methods;
    this.staticMethods = staticMethods;
    this.getters = getters;

    for (String methodName : methods.keySet()) {
      if (getters.containsKey(methodName)) {
        throw new RuntimeError(new Token(TokenType.IDENTIFIER, methodName, null, 0), "Cannot have both method and getter named: " + methodName);
      }
    }
  }

  LoxFunction findMethod(String name) {
    if (methods.containsKey(name)) {
      return methods.get(name);
    }

    return null;
  }

  LoxFunction findStaticMethod(String name) {
    if (staticMethods.containsKey(name)) {
      return staticMethods.get(name);
    }

    return null;
  }

  LoxFunction findGetter(String name) {
    if (getters.containsKey(name)) {
      return getters.get(name);
    }

    return null;
  }

  @Override
  public String toString() {
    return name;
  }

  @Override
  public Object call(Interpreter interpreter,
                     List<Object> arguments) {
    LoxInstance instance = new LoxInstance(this, this.interpreter);
    LoxFunction initializer = findMethod("init");
    if (initializer != null) {
      initializer.bind(instance).call(interpreter, arguments);
    }
    return instance;
  }

  @Override
  public Object get(Token name) {
    LoxFunction staticMethod = findStaticMethod(name.lexeme);
    if (staticMethod != null) {
      return staticMethod; // Don't bind static methods to instances
    }

    throw new RuntimeError(name,
        "Undefined property '" + name.lexeme + "'.");
  }

  @Override
  public void set(Token name, Object value) {
    if (staticMethods.containsKey(name.lexeme)) {
      staticMethods.put(name.lexeme, (LoxFunction) value);
      return;
    }

    throw new RuntimeError(name,
        "Undefined property '" + name.lexeme + "'.");
  }

  @Override
  public int arity() {
    LoxFunction initializer = findMethod("init");
    if (initializer == null) return 0;
    return initializer.arity();
  }
}
