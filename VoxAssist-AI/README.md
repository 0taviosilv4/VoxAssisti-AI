# VoxAssist AI

Plataforma **gratuita e de código aberto** de comunicação e autonomia para pessoas com sequelas de AVC, paralisia motora, ELA, perda da fala, deficiência auditiva e mobilidade reduzida.

> **Status:** Etapa 1 (fundação) concluída. O projeto está em desenvolvimento inicial.

## O que já funciona (v0.1.0)

- Janela principal moderna com navegação lateral
- Temas escuro, claro e alto contraste; fonte, teclas e cor de destaque ajustáveis
- Área de escrita e teclado virtual em português (com acentos e `ç`), modo numérico
- Seleção por **permanência do ponteiro** (dwell), com tempo configurável, base para o controle pelo olhar
- Botão de emergência com tela cheia de alerta
- Preferências salvas localmente, com opção de apagar tudo

## Roteiro

| Etapa | Tema | Status |
|---|---|---|
| 1 | Fundação (Maven, JavaFX, interface) | Concluída |
| 2 | Teclado, frases rápidas, favoritas | Próxima |
| 3 | Texto para voz | Planejada |
| 4 | Previsão de palavras e comandos | Planejada |
| 5 | Rastreamento ocular (Python) | Planejada |
| 6 | Agente de computador com permissões | Planejada |
| 7 | Acessibilidade auditiva | Planejada |
| 8 | Voz personalizada (com consentimento) | Planejada |
| 9 | Android | Planejada |
| 10 | Publicação e instaladores | Planejada |

## Requisitos

- JDK 21 ou superior (ex.: [Eclipse Temurin](https://adoptium.net))
- Apache Maven 3.9+
- Windows, Linux ou macOS

## Executar

```bash
mvn -f desktop-java/pom.xml javafx:run
```

## Testar

```bash
mvn verify
```

## Privacidade

Nada é enviado pela internet. Apenas preferências visuais são gravadas em `~/.voxassist/settings.properties`; elas podem ser apagadas na tela Acessibilidade.

## Licença

[MIT](LICENSE). Veja `docs/creditos.md` para as bibliotecas utilizadas.
