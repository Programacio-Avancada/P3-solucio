package domini;
public class Talent implements Cloneable, INom {
    private final String nom;
    private final String descripcio;
    private boolean actiu;

    public Talent(String nom, String descripcio) {
        this.nom = nom;
        this.descripcio = descripcio;
        this.actiu = false;
    }

    public String getNom() { return nom; }
    public String getDescripcio() { return descripcio; }
    public boolean isActiu() { return actiu; }
    public void setActiu(boolean actiu) {
        this.actiu = actiu;
    }

    @Override
    public String toString() {
        return nom + " (" + (actiu ? "Actiu" : "Inactiu") + "): " + descripcio;
    }

    @Override
    public Talent clone() throws CloneNotSupportedException {
        return (Talent) super.clone();
    }
    @Override
    public boolean equals(Object other) {
        if( other == null ) return false;
        if( !(other instanceof Talent) ) return false;
        Talent otherTalent = (Talent) other;
        return this.nom.equals(otherTalent.nom);
    }
}
