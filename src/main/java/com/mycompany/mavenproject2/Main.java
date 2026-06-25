package com.mycompany.mavenproject2;

/**
 * Classe Launcher para contornar o erro de "componentes de runtime do JavaFX não encontrados".
 * Ao iniciar o JavaFX a partir de uma classe que não estende Application, o Java não exige
 * que os módulos estejam no module-path, permitindo rodar via classpath comum.
 */
public class Main {
    public static void main(String[] args) {
        App.main(args);
    }
}
