package br.voxassist.core;

import java.util.List;

/**
 * Contrato para qualquer fonte de sugestões de palavras (lista de frequência,
 * modelo local via Ollama, etc.). A Etapa 4 fornecerá implementações reais;
 * a interface já usa este contrato.
 */
@FunctionalInterface
public interface SuggestionProvider {

    /** Fornecedor padrão da Etapa 1: não sugere nada. */
    SuggestionProvider NONE = (prefix, max) -> List.of();

    List<String> suggest(String prefix, int max);
}
