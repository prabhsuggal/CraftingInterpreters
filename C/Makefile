# Makefile for clox interpreter

# Compiler and flags
CC = gcc
CFLAGS = -Wall -Wextra -std=c99 -O2
DEBUG_FLAGS = -g -DDEBUG

# Target executable
TARGET = clox

# Automatically find all .c and .h files in current directory
SOURCES = $(wildcard *.c)
HEADERS = $(wildcard *.h)

# Object files (derived from sources)
OBJECTS = $(SOURCES:.c=.o)

# Default target
all: $(TARGET)

# Build the executable
$(TARGET): $(OBJECTS)
	$(CC) $(CFLAGS) -o $(TARGET) $(OBJECTS)

# Build object files
%.o: %.c $(HEADERS)
	$(CC) $(CFLAGS) -c $< -o $@

# Debug build
debug: CFLAGS += $(DEBUG_FLAGS)
debug: $(TARGET)

# Clean build artifacts
clean:
	rm -f $(OBJECTS) $(TARGET)

# Rebuild everything
rebuild: clean all

# Run the program
run: $(TARGET)
	./$(TARGET)

# Install (copy to /usr/local/bin)
install: $(TARGET)
	cp $(TARGET) /usr/local/bin/

# Uninstall
uninstall:
	rm -f /usr/local/bin/$(TARGET)

# Show what files will be compiled
show-files:
	@echo "Source files found: $(SOURCES)"
	@echo "Header files found: $(HEADERS)"
	@echo "Object files to build: $(OBJECTS)"

# Show help
help:
	@echo "Available targets:"
	@echo "  all      - Build the clox interpreter (default)"
	@echo "  debug    - Build with debug symbols and flags"
	@echo "  clean    - Remove build artifacts"
	@echo "  rebuild  - Clean and build"
	@echo "  run      - Build and run the program"
	@echo "  install  - Install to /usr/local/bin"
	@echo "  uninstall- Remove from /usr/local/bin"
	@echo "  show-files - Show discovered source and header files"
	@echo "  help     - Show this help message"

# Declare phony targets
.PHONY: all debug clean rebuild run install uninstall show-files help
