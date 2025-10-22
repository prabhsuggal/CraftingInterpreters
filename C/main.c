#include "chunk.h"
#include "common.h"
#include "debug.h"

int main(int argc, const char* argv[]) {
  Chunk chunk;
  initChunk(&chunk);

  // Test the new writeConstant function
  writeConstant(&chunk, 1.2, 123);
  writeConstant(&chunk, 3.4, 123);

  writeChunk(&chunk, OP_RETURN, 123);
  disassembleChunk(&chunk, "test chunk");
  freeChunk(&chunk);

  return 0;
}
