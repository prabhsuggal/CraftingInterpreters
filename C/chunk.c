#include <stdlib.h>

#include "chunk.h"
#include "memory.h"


void initChunk(Chunk* chunk) {
  chunk->count = 0;
  chunk->capacity = 0;
  chunk->code = NULL;
  chunk->debug_info = (DebugInfo) {
    .count = 0,
    .capacity = 0,
    .lines = NULL,
  };
  initValueArray(&chunk->constants);
}

void freeChunk(Chunk* chunk) {
  FREE_ARRAY(uint8_t, chunk->code, chunk->capacity);
  FREE_ARRAY(Line, chunk->debug_info.lines, chunk->debug_info.capacity);
  freeValueArray(&chunk->constants);
  initChunk(chunk);
}

void addLine(Chunk* chunk, int line) {
  // Check if we need a new line entry (first entry or different line)
  if (chunk->debug_info.count == 0 ||
      chunk->debug_info.lines[chunk->debug_info.count - 1].line_number != line) {

    // Grow array if needed
    if (chunk->debug_info.capacity < chunk->debug_info.count + 1) {
      int oldCapacity = chunk->debug_info.capacity;
      chunk->debug_info.capacity = GROW_CAPACITY(oldCapacity);
      chunk->debug_info.lines = GROW_ARRAY(Line, chunk->debug_info.lines,
        oldCapacity, chunk->debug_info.capacity);
    }

    // Add new line entry
    chunk->debug_info.lines[chunk->debug_info.count].line_number = line;
    chunk->debug_info.lines[chunk->debug_info.count].length_count = 1;
    chunk->debug_info.count++;
  } else {
    // Same line as previous, just increment count
    chunk->debug_info.lines[chunk->debug_info.count - 1].length_count++;
  }
}

void writeChunk(Chunk* chunk, uint8_t byte, int line) {
  if (chunk->capacity < chunk->count + 1) {
    int oldCapacity = chunk->capacity;
    chunk->capacity = GROW_CAPACITY(oldCapacity);
    chunk->code = GROW_ARRAY(uint8_t, chunk->code,
      oldCapacity, chunk->capacity);
  }

  chunk->code[chunk->count] = byte;
  chunk->count++;
  addLine(chunk, line);
}

int getLine(Chunk* chunk, int offset) {
  for (int i = 0; i < chunk->debug_info.count; i++) {
    if (offset < chunk->debug_info.lines[i].length_count) {
      return chunk->debug_info.lines[i].line_number;
    }
    offset -= chunk->debug_info.lines[i].length_count;
  }
  return 0;
}

int addConstant(Chunk* chunk, Value value) {
  writeValueArray(&chunk->constants, value);
  return chunk->constants.count - 1;
}

void writeConstant(Chunk* chunk, Value value, int line) {
  int constant = addConstant(chunk, value);
  if (constant > 255) {
    writeChunk(chunk, OP_CONSTANT_LONG, line);
    writeChunk(chunk, (constant >> 16) & 0xFF, line);
    writeChunk(chunk, (constant >> 8) & 0xFF, line);
    writeChunk(chunk, constant & 0xFF, line);
  } else {
    writeChunk(chunk, OP_CONSTANT, line);
    writeChunk(chunk, constant, line);
  }
}
