package hu.unideb.inf.hibajegykezelo.entity.enums;

public enum HibajegyAllapot {
    UJ("Új"),
    FOLYAMATBAN("Folyamatban"),
    VARAKOZIK("Várakozik"),
    MEGOLDVA("Megoldva"),
    LEZARVA("Lezárva");

    private final String megjelenitettNev;

    HibajegyAllapot(String megjelenitettNev) {
        this.megjelenitettNev = megjelenitettNev;
    }

    public String getMegjelenitettNev() {
        return megjelenitettNev;
    }
}
