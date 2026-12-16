#!/bin/bash
# Compila y abre GimberPang Deluxe. En macOS basta con hacer doble clic.
cd "$(dirname "$0")" || exit 1

if ! javac -d out -sourcepath src src/gimberpang/Main.java; then
    echo
    echo "No se ha podido compilar. Hace falta el JDK 21 (javac)."
    read -r -p "Pulsa Enter para cerrar."
    exit 1
fi

java -cp out gimberpang.Main
