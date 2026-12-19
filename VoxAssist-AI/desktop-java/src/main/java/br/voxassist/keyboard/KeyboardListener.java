package br.voxassist.keyboard;

/** Quem recebe o que o teclado virtual produz (mouse, toque, olhar, botão externo...). */
public interface KeyboardListener {
    void onText(String text);
    void onBackspace();
    void onEnter();
}
