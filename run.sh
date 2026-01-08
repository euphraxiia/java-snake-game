#!/bin/bash

# Compile the game
echo "Compiling..."
javac -d bin src/main/java/src/*.java

# Check if compilation was successful
if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo "Starting game..."
    java -cp bin src.GameFrame
else
    echo "Compilation failed!"
    exit 1
fi

