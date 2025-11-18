package domini;

import java.util.List;

public class Jugador implements INom{
    private final String nom;
    private int experiencia;
    private SequenciaEnllacada<ArbreBinari> habilitats;

    public Jugador(String nom) {
        this.nom = nom;
        this.experiencia = 500;
        this.habilitats = new SequenciaEnllacada<>();
    }

    public String getNom() { return nom; }
    public SequenciaEnllacada<ArbreBinari> getHabilitats() { return habilitats; }
    public int getExperiencia() { return experiencia; }
    public void setExperiencia(int experiencia) { this.experiencia = experiencia; }

    public boolean isHabilitat(String nomHabilitat) {
        return habilitats.isElement(nomHabilitat) == null ? false : true;
    }
    public boolean afegirHabilitat(ArbreBinari novaHabilitat) {
        return habilitats.afegir(novaHabilitat);
    }
    public boolean activarTalent(String nomHabilitat, String nomTalent, boolean pagar) throws MyException {
        ArbreBinari ab = habilitats.isElement(nomHabilitat);
        if (ab == null) return false;
        if (pagar) {
            int cost = ab.preuTalent(nomTalent);
            if (cost > experiencia) throw new MyException("No tens suficient experiència per: " + nomTalent);
            experiencia -= cost;
        }
        return ab.activarTalent(nomTalent);
    }

    @Override
    public String toString() {
        return nom + " (XP: " + experiencia + ")";
    }

    @Override
    public boolean equals(Object other) {
        if( other == null ) return false;
        if( !(other instanceof Jugador) ) return false;
        Jugador otherJugador = (Jugador) other;
        return this.nom.equals(otherJugador.nom);
    }

    public StringBuilder desaJugador() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"nomJugador\": \"").append(this.nom).append("\",\n");
        sb.append("  \"experiencia\": ").append(this.experiencia).append(",\n");
        sb.append("  \"habilitats\": [\n");

        List<String> noms = this.habilitats.getElementsNom();
        for (int i = 0; i < noms.size(); i++) {
            ArbreBinari h = this.habilitats.isElement(noms.get(i));
            sb.append("    {\n");
            sb.append("      \"nom\": \"").append(h.getNom()).append("\",\n");
            sb.append("      \"talents_actius\": [");
            sb.append(h.getTalentActivat());
            sb.append("]\n");
            sb.append("    }");
            if (i < noms.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n");
        sb.append("}");
        return sb;
    }

    public List<String> mostraTalents() {
        List<String> talents = new java.util.ArrayList<>();
        List<String> noms = this.habilitats.getElementsNom();
        for (int i = 0; i < noms.size(); i++) {
            ArbreBinari h = this.habilitats.isElement(noms.get(i));
            if( h == null ) continue;
            talents.add( "*"+noms.get(i) );
            talents.addAll(List.of(h.displayTree().split("\\n")));
        }
        return talents;
    }
}
