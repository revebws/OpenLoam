package wtf.loam.mod.feature;

/** An opponent listed in the Minemen Club match message, with the text in brackets after the name, if any. */
final class MinemenOpponent {
    private final String name;
    private final String division;

    public MinemenOpponent(String name, String division) {
        this.name = name;
        this.division = division;
    }

    public final String getName() {
        return this.name;
    }

    public final String getDivision() {
        return this.division;
    }
}
