# Compila as duas implementações e roda os testes.
#   make          -> compila C++ e Java
#   make test     -> compila e roda testes/rodar_testes.sh
#   make clean    -> apaga os binários

CXX      ?= g++
CXXFLAGS ?= -std=c++17 -Wall -Wextra -pedantic -O2

.PHONY: all cpp java test clean

all: cpp java

cpp: cpp/contador
cpp/contador: cpp/src/contador.cpp
	$(CXX) $(CXXFLAGS) -o $@ $<

java: java/build/Contador.class
java/build/Contador.class: java/src/Contador.java
	javac -d java/build $<

test: all
	./testes/rodar_testes.sh

clean:
	rm -rf cpp/contador java/build testes/obtido
