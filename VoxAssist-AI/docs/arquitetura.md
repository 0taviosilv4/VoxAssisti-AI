# Arquitetura

## Visão geral

```
┌──────────────── desktop-java (Java 21 + JavaFX) ────────────────┐
│ ui  ──►  keyboard  ──►  core (AppContext, Settings, contratos)   │
│ speech | accessibility | commands  (pacotes reservados)          │
└───────────────┬──────────────────────────────┬───────────────────┘
                │ HTTP local 127.0.0.1         │ HTTP local
         ai-python (olhar, transcrição, voz)   ai-integration (Ollama, agentes, JARVIS)
```

## Decisões

- **Um módulo Maven** (`desktop-java`) com pacotes por responsabilidade. Divisões como `core`, `keyboard` e `commands` são pacotes, não módulos, para simplificar o build.
- **`core` não depende de JavaFX**: lógica testável sem interface.
- **Contratos antes de implementações**: `SuggestionProvider` e `KeyboardListener` já existem; teclado, olhar e botões externos enviarão eventos pelo mesmo caminho.
- **Dwell**: `DwellButton.startDwell()/cancelDwell()` são o ponto de entrada para o rastreador ocular (Etapa 5).
- **Java ↔ Python (Etapas 5+)**: servidores HTTP locais (127.0.0.1) com JSON; cada módulo Python é um processo separado e substituível.
- **Privacidade**: sem rede por padrão; dados apenas locais e apagáveis.

## Pacotes Java

| Pacote | Responsabilidade |
|---|---|
| `br.voxassist.core` | Preferências, contexto, contratos, utilidades de texto |
| `br.voxassist.ui` | Janela, páginas, tema, emergência |
| `br.voxassist.ui.widget` | Componentes reutilizáveis (ícones, botão com permanência) |
| `br.voxassist.keyboard` | Layout, teclado virtual, sugestões |
| `br.voxassist.speech` | Voz (Etapas 3 e 8) |
| `br.voxassist.accessibility` | Recursos auditivos (Etapa 7) |
| `br.voxassist.commands` | Comandos e agentes (Etapas 4 e 6) |
