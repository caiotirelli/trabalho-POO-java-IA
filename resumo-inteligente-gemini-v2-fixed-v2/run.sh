#!/bin/bash

echo "🚀 Iniciando Resumo Inteligente..."
echo ""

# Verifica se a chave de API está configurada
if [ -z "$OPENAI_API_KEY" ]; then
    echo "⚠️  ATENÇÃO: Variável OPENAI_API_KEY não configurada!"
    echo ""
    echo "Configure antes de executar:"
    echo "  export OPENAI_API_KEY=sua_chave_aqui"
    echo ""
    echo "Para obter uma chave: https://platform.openai.com/api-keys"
    echo ""
    exit 1
fi

echo "✅ Chave de API configurada"
echo ""

# Compila o projeto se necessário
if [ ! -f "target/resumo-inteligente-1.0.0.jar" ]; then
    echo "📦 Compilando projeto..."
    mvn clean package -DskipTests
    echo ""
fi

echo "🎯 Iniciando aplicação..."
echo "📍 Acesse: http://localhost:8080"
echo ""

java -jar target/resumo-inteligente-1.0.0.jar
