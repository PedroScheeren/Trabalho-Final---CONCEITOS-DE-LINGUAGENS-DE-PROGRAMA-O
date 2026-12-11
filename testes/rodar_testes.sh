#!/usr/bin/env bash
# Roda os casos de teste T1..T8 contra as implementações em C++ e/ou Java.
# Uso (a partir da raiz do repositório):
#   ./testes/rodar_testes.sh            -> testa C++ e Java
#   ./testes/rodar_testes.sh cpp        -> só C++
#   ./testes/rodar_testes.sh java       -> só Java
# Compile antes com `make` (ou veja o README).

set -u
cd "$(dirname "$0")/.."

D=testes/entradas
declare -A ARGS=(
  [T1]="$D/t1_valido.txt"
  [T2]="$D/t1_valido.txt $D/t2_a.txt $D/t2_b.txt"
  [T3]="$D/inexistente.txt"
  [T4]="$D/t4_marcador.txt"
  [T5]="$D/t2_a.txt $D/inexistente.txt $D/t4_marcador.txt $D/t2_b.txt"
  [T6]="$D/t6_vazio.txt"
  [T7]="$D/t7_diretorio"
  [T8]="$D/t8_especiais.txt"
)
declare -A CODIGO=( [T1]=0 [T2]=0 [T3]=1 [T4]=1 [T5]=1 [T6]=0 [T7]=1 [T8]=0 )
CASOS="T1 T2 T3 T4 T5 T6 T7 T8"

declare -A CMD=(
  [cpp]="./cpp/contador"
  [java]="java -cp java/build Contador"
)

alvos=${1:-"cpp java"}
falhas=0
mkdir -p testes/obtido

for alvo in $alvos; do
  echo "===== $alvo ====="
  for caso in $CASOS; do
    for modo in normal trace; do
      if [ "$modo" = trace ]; then flag="--trace"; suf=".trace"; else flag=""; suf=""; fi
      esperado="testes/esperado/${caso}${suf}.txt"
      obtido="testes/obtido/${alvo}_${caso}${suf}.txt"
      # shellcheck disable=SC2086
      ${CMD[$alvo]} $flag ${ARGS[$caso]} > "$obtido" 2>&1
      cod=$?
      if diff -u "$esperado" "$obtido" > /dev/null && [ "$cod" -eq "${CODIGO[$caso]}" ]; then
        printf '  %-3s %-6s OK\n' "$caso" "$modo"
      else
        printf '  %-3s %-6s FALHOU (codigo de saida %s, esperado %s)\n' "$caso" "$modo" "$cod" "${CODIGO[$caso]}"
        diff -u "$esperado" "$obtido" | sed 's/^/      /' | head -20
        falhas=$((falhas + 1))
      fi
    done
  done
done

echo
if [ "$falhas" -eq 0 ]; then echo "Todos os testes passaram."; else echo "$falhas teste(s) falharam."; fi
exit $((falhas > 0))
