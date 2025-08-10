
jlox:
	@ $(MAKE) -f util/java.make DIR=src PACKAGE=lox

# Compile and run the AST generator.
generate_ast:
	@ $(MAKE) -f util/java.make DIR=src PACKAGE=tool
	@ java -cp build/src com.craftinginterpreters.tool.GenerateAst \
			src/com/craftinginterpreters/lox

.PHONY: jlox generate_ast
