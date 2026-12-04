package br.upe.rachauniversitario.enums;

public enum Formacao {
    // gol, def, mei, ata
    FORMACAO_222(1, 2, 2, 2);

    private final int gol;
    private final int def;
    private final int mei;
    private final int ata;

    Formacao(int gol, int def, int mei, int ata) {
        this.gol = gol;
        this.def = def;
        this.mei = mei;
        this.ata = ata;
    }

    public int vagas(Posicao posicao) {
        return switch (posicao) {
            case GOL -> gol;
            case DEF -> def;
            case MEI -> mei;
            case ATA -> ata;
        };
    }

    public int totalJogadores() {
        return gol + def + mei + ata;
    }
}
