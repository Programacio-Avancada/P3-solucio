package domini;

import java.util.ArrayList;
import java.util.List;

public class SequenciaEnllacada<E extends INom> {
    /* Seqüència enllaçada genèrica.
     * S'utilitza per guardar la seqüència de jugadors
     * i també per guardar la seqüència d'habilitats (una habilitat és un arbre binari de talents)
     */
    private NodeSE primer;

    private class NodeSE {
        E info;
        NodeSE seguent;

        public NodeSE(E info) {
            this.info = info;
            this.seguent = null;
        }
    }

    public SequenciaEnllacada(){
        this.primer = null;
    }

    public boolean afegir(E nouElement) {
        if( nouElement == null ) throw new IllegalArgumentException("No es pot afegir un element null");
        NodeSE nou = new NodeSE(nouElement);
        if (primer == null) {
            primer = nou;
            return true;
        }
        if( primer.info.getNom().equals(nouElement.getNom())) return false;

        NodeSE aux = primer;
        while (aux.seguent != null) {
            if (aux.seguent.info.getNom().equals(nouElement.getNom())) return false;
            aux = aux.seguent;
        }
        aux.seguent = nou;
        return true;
    }

    public E isElement(String elementBuscat) {
        if(elementBuscat == null || elementBuscat.isEmpty())
            throw new IllegalArgumentException("String null");
        NodeSE aux = primer;
        while (aux != null) {
            if (aux.info.getNom().equals(elementBuscat)) return aux.info;
            aux = aux.seguent;
        }
        return null;
    }
    public List<String> getElementsNom() {
        List<String> elements = new ArrayList<>();
        NodeSE aux = primer;
        while (aux != null) {
            elements.add(aux.info.getNom());
            aux = aux.seguent;
        }
        return elements;
    }

}
