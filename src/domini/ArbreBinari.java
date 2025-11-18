package domini;

import java.io.BufferedReader;
import java.io.IOException;

public class ArbreBinari implements INom {
    private static final int PREU_PER_NIVELL = 50;
    private final String nomHabilitat;
    private NodeArbre arrel;

    private class NodeArbre implements Cloneable{
        Talent info;
        NodeArbre esquerra;
        NodeArbre dreta;

        public NodeArbre(Talent valor) {
            this(valor, null, null);
        }
        public NodeArbre(Talent valor, NodeArbre left, NodeArbre right) {
            this.info = valor;
            this.esquerra = left;
            this.dreta = right;
        }


        private String displayTreeRecursive(int level) {
            // Imprimir espacios según el nivel del nodo
            String aux = ("\t".repeat(level)) + this.info + "\n";

            // Recorrer los hijos izquierdo y derecho con mayor profundidad
            if( this.esquerra != null) aux += this.esquerra.displayTreeRecursive(level + 1);
            if( this.dreta != null) aux += this.dreta.displayTreeRecursive(level + 1);
            return aux;
        }

        @Override
        public NodeArbre clone() throws CloneNotSupportedException {
            NodeArbre nou = (NodeArbre) super.clone();
            nou.info = this.info.clone();
            if (this.esquerra != null) nou.esquerra = this.esquerra.clone();
            if (this.dreta != null) nou.dreta = this.dreta.clone();
            return nou;
        }

        public int preuTalentRec(String nomTalent) throws MyException {
            if (this.info.getNom().equals(nomTalent)) {
                if( this.info.isActiu()) throw new MyException("El talent ja està actiu.");
                return PREU_PER_NIVELL;
            }
            if( !this.info.isActiu()) return Integer.MAX_VALUE; // No podem accedir a talents fills si el talent pare no està actiu
            if (this.esquerra != null ) {
                int costEsquerra = this.esquerra.preuTalentRec(nomTalent);
                if (costEsquerra != Integer.MAX_VALUE)
                    return PREU_PER_NIVELL + costEsquerra;
            }
            if (this.dreta != null) {
                int costDreta = this.dreta.preuTalentRec(nomTalent);
                if (costDreta != Integer.MAX_VALUE) {
                    return PREU_PER_NIVELL + costDreta;
                }
            }
            return Integer.MAX_VALUE;
        }

        public boolean activarTalentRec(String nomTalent) throws MyException {
            if (this.info.getNom().equals(nomTalent)) {
                if (!this.info.isActiu()) {
                    this.info.setActiu(true);
                    return true;
                } else {
                    throw new MyException("El talent " + nomTalent + " ja està actiu.");
                }
            }
            if( !this.info.isActiu()) return false; // No podem activar talents fills si el talent pare no està actiu
            boolean activat = false;
            if (this.esquerra != null) {
                activat = this.esquerra.activarTalentRec(nomTalent);
                if (activat) return true;
            }
            if (this.dreta != null) {
                activat = this.dreta.activarTalentRec(nomTalent);
            }
            return activat;
        }


    }


    private ArbreBinari(String nomHabilitat) {
        this.nomHabilitat = nomHabilitat;
        this.arrel = null;
    }

    public ArbreBinari(String nomHabilitat,BufferedReader bur ) throws IOException {
        this.nomHabilitat = nomHabilitat;
        this.arrel = this.preorderLoad(bur);
    }
    public String getNom(){return this.nomHabilitat;}

    private NodeArbre preorderLoad(BufferedReader bur) throws IOException{
        String linia;
        String[] parts;
        Talent unTalent;

        try {
            linia = bur.readLine();
            parts = linia.split(";");
            if( parts.length != 3) return null;

            unTalent = new Talent(parts[0], parts[1]);

            // últim element ens indica quants fills té el node
            switch (parts[2].trim()){
                case "0": return new NodeArbre(unTalent);
                case "1": return new NodeArbre(unTalent, preorderLoad(bur), null);
                case "2": return new NodeArbre(unTalent, preorderLoad(bur), preorderLoad(bur));
                default: return null;
            }
        }catch(Exception e)
        {
            return null; //hem acabat!
        }
    }

    public int preuTalent(String nomTalent) throws MyException {
        if(nomTalent == null || nomTalent.isEmpty()) throw new MyException("Cal indicar el nom del Talent");
        if( this.arrel == null) throw new MyException("Arbre buit");
        int cost = this.arrel.preuTalentRec(nomTalent);
        if (cost == Integer.MAX_VALUE)
            throw new MyException("El talent "+nomTalent+" no existeix o no es pot activar encara.");
        return cost;
    }

    public boolean activarTalent(String nomTalent) throws MyException {
        if(nomTalent == null || nomTalent.isEmpty()) throw new MyException("Cal indicar el nom del Talent");
        if( this.arrel == null) throw new MyException("Arbre buit");
        return this.arrel.activarTalentRec(nomTalent);
    }

    public String getTalentActivat() {
       String resultat = "";
       resultat = getTalentActivatRec(this.arrel);
       if(resultat.endsWith(", "))
           resultat = resultat.substring(0, resultat.length() - 2);
       return resultat;
    }

    private String getTalentActivatRec(NodeArbre aNode) {
        String resultat = "";
        if( aNode == null) return resultat;
        if( aNode.info.isActiu())
            resultat += aNode.info.getNom() + ", ";
        resultat += getTalentActivatRec(aNode.esquerra);
        resultat += getTalentActivatRec(aNode.dreta);
        return resultat;
    }

    public String displayTree() {
        if( this.arrel == null) return "Arbre buit.";
        return this.arrel.displayTreeRecursive(1);
    }

    public ArbreBinari clonatgeProfund() {
        if( this.arrel == null)
            return new ArbreBinari(this.nomHabilitat);
        try {
            ArbreBinari ab = new ArbreBinari(this.nomHabilitat);
            ab.arrel = this.arrel.clone();
            return ab;
        }
        catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }
    @Override
    public boolean equals(Object other) {
        if( other == null ) return false;
        if( !(other instanceof ArbreBinari) ) return false;
        ArbreBinari otherArbre = (ArbreBinari) other;
        return this.nomHabilitat.equals(otherArbre.nomHabilitat);
    }
}

