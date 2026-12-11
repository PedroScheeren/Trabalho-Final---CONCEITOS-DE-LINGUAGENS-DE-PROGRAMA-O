# RAII em C++ × try-with-resources em Java

Trabalho final de **Conceitos de Linguagens de Programação**.

**Integrantes**
- Eduardo Maliszewski Goulart
- Pedro Scheeren de Freitas
- Arthur Campello Gausmann

## Sobre o trabalho

Um contador de linhas, palavras e caracteres de arquivos textuais, implementado
em C++ (usando RAII) e em Java (usando AutoCloseable e try-with-resources), para
comparar o gerenciamento determinístico de recursos nas duas linguagens.

## Estrutura

```
cpp/     implementação em C++
java/    implementação em Java
testes/  arquivos de teste
```

## Compilação

Requisitos: `g++` com C++17, JDK 17 ou superior e `make`.

```bash
make        # compila as duas versões
make test   # compila e executa os testes
```
