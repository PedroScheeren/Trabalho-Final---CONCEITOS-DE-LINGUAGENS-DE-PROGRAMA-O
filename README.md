# RAII em C++ × try-with-resources em Java

Trabalho final de **Conceitos de Linguagens de Programação**.

**Integrantes**
- Eduardo Maliszewski Goulart
- Pedro Scheeren de Freitas
- Arthur Campello Gausmann

**Relatório:** [`relatorio.pdf`](relatorio.pdf)

## Sobre o trabalho

Um contador de linhas, palavras e caracteres de arquivos textuais, implementado
duas vezes: em C++, usando **RAII**, e em Java, usando **AutoCloseable +
try-with-resources**. O objetivo é comparar como cada linguagem garante a
liberação dos arquivos abertos mesmo quando ocorrem retornos antecipados e
exceções. As duas versões têm a mesma estrutura e produzem exatamente a mesma
saída.

## Estrutura

```
cpp/src/contador.cpp      implementação em C++
java/src/Contador.java    implementação em Java
testes/entradas/          arquivos usados nos testes
testes/esperado/          saída esperada de cada caso (normal e com --trace)
testes/rodar_testes.sh    executa os mesmos casos nas duas implementações
relatorio.pdf             relatório (código completo nos anexos)
```

## Requisitos

- `g++` com suporte a C++17 (testado com g++ 13.3)
- JDK 17 ou superior (testado com OpenJDK 21)
- `make` e `bash` (no Windows, usar WSL ou Git Bash)

## Compilação

```bash
make
```

Ou manualmente:

```bash
g++ -std=c++17 -Wall -Wextra -pedantic -O2 -o cpp/contador cpp/src/contador.cpp
javac -d java/build java/src/Contador.java
```

## Execução

```bash
./cpp/contador [--trace] <arquivo1> [arquivo2 ...]
java -cp java/build Contador [--trace] <arquivo1> [arquivo2 ...]
```

Exemplo:

```bash
./cpp/contador testes/entradas/t1_valido.txt testes/entradas/t2_a.txt
```

Com `--trace` como primeiro argumento, o programa informa quando cada arquivo é
adquirido e liberado:

```
$ ./cpp/contador --trace testes/entradas/t4_marcador.txt
[trace] recurso adquirido: testes/entradas/t4_marcador.txt
[trace] recurso liberado: testes/entradas/t4_marcador.txt
ERRO [marcador] testes/entradas/t4_marcador.txt: sequencia #ERRO# encontrada na linha 3; processamento interrompido
...
```

Código de saída: `0` se todos os arquivos foram processados com sucesso, `1` se
houve algum erro e `2` se nenhum arquivo foi informado.

## Critérios de contagem

Os arquivos de entrada devem estar em UTF-8.

| Medida | Critério |
|---|---|
| Linhas | Número de linhas lidas. Um `\n` final não cria linha extra; uma última linha sem `\n` conta. Arquivo vazio tem 0 linhas. |
| Palavras | Sequências máximas de caracteres que não são espaço em branco ASCII (espaço, `\t`, `\n`, `\v`, `\f`, `\r`). |
| Caracteres | Pontos de código Unicode de cada linha, sem contar o terminador de linha (`ação` tem 4 caracteres; um emoji tem 1). |

- Um `\r` no fim da linha (arquivos CRLF) é descartado antes da contagem.
- Se uma linha contém `#ERRO#`, o processamento do arquivo é interrompido e ele é
  informado como erro.
- Erros de abertura, de leitura e de marcador são recuperáveis: o programa
  informa o erro e segue para o próximo arquivo.
- Os totais somam apenas os arquivos processados com sucesso.

## Testes

```bash
make test                     # compila e testa as duas versões
./testes/rodar_testes.sh cpp  # só C++
./testes/rodar_testes.sh java # só Java
```

| Teste | Situação | Arquivos | Resultado esperado |
|---|---|---|---|
| T1 | Um arquivo válido | `t1_valido.txt` | 5 linhas, 24 palavras, 176 caracteres |
| T2 | Múltiplos arquivos válidos | `t1_valido.txt t2_a.txt t2_b.txt` | Resultados individuais e totais (10 / 42 / 276) |
| T3 | Arquivo inexistente | `inexistente.txt` | Erro de abertura |
| T4 | Arquivo contendo `#ERRO#` | `t4_marcador.txt` | Processamento interrompido na linha 3 |
| T5 | Erro em arquivo intermediário | `t2_a.txt inexistente.txt t4_marcador.txt t2_b.txt` | Dois erros; os demais arquivos são processados |
| T6 | Arquivo vazio | `t6_vazio.txt` | Contagens iguais a zero |
| T7 | Erro de leitura | `t7_diretorio` (diretório) | Erro de leitura |
| T8 | Caracteres especiais | `t8_especiais.txt` (CRLF, emojis, `\v`, `\f`) | 6 linhas, 16 palavras, 60 caracteres |

Cada caso é executado sem e com `--trace`. A saída padrão e o código de saída são
comparados com os arquivos de `testes/esperado/`; as saídas obtidas ficam em
`testes/obtido/`.
