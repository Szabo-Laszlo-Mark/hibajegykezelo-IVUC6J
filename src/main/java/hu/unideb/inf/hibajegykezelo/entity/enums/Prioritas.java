package hu.unideb.inf.hibajegykezelo.entity.enums;

public enum Prioritas {
    ALACSONY("Alacsony"),
    KOZEPES("Közepes"),
    MAGAS("Magas"),
    KRITIKUS("Kritikus");

    private final String megjelenitettNev;

    Prioritas(String megjelenitettNev) {
        this.megjelenitettNev = megjelenitettNev;
    }

    public String getMegjelenitettNev() {
        return megjelenitettNev;
    }
}
