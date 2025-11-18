package controller;

import domini.ArbreBinari;
import domini.Jugador;
import domini.MyException;
import domini.SequenciaEnllacada;
import persistencia.GestorFitxers;

import java.io.IOException;
import java.util.List;

public class MasterController {
    private static SequenciaEnllacada<ArbreBinari> habilitatsDisponibles;
    private static SequenciaEnllacada<Jugador> jugadors;

    private MasterController() {
        habilitatsDisponibles = new SequenciaEnllacada<>();
        habilitatsDisponibles.afegir(GestorFitxers.carregarArbre("balistica"));
        habilitatsDisponibles.afegir(GestorFitxers.carregarArbre("combateCC"));
        habilitatsDisponibles.afegir(GestorFitxers.carregarArbre("hackeo"));
        jugadors = new SequenciaEnllacada<>();
    }

    public static Jugador nouJugador(String nomJugador){
        if(nomJugador == null || nomJugador.isEmpty()) throw new IllegalArgumentException("Cal indicar el nom");
        Jugador nou = new Jugador(nomJugador);
        if( jugadors == null ) new MasterController();
        try {
            if( getJugador(nomJugador) != null  ) throw new RuntimeException("Error al afegir el nou jugador");
        } catch (Exception e) {
        }
        if( !jugadors.afegir(nou) ) throw new RuntimeException("Error al afegir el nou jugador");
        return nou;
    }

    public static Jugador getJugador(String nomJugador) throws Exception {
        if(nomJugador == null || nomJugador.isEmpty()) throw new IllegalArgumentException("Cal indicar el nom");
        if( jugadors == null || habilitatsDisponibles == null) new MasterController();
        Jugador carregat = jugadors.isElement(nomJugador);
        if( carregat != null )
            return carregat;
        carregat = GestorFitxers.carregarJugador(nomJugador, habilitatsDisponibles);
        if( !jugadors.afegir(carregat) ) throw new RuntimeException("Error al afegir el nou jugador");
        return carregat;
    }

    public static List<String> getHabilitatsNoAssignades(Jugador aPlayer) {
        if(aPlayer == null) throw new IllegalArgumentException("Jugador no pot ser nul.");
        if( habilitatsDisponibles == null ) new MasterController();
        List<String> habilitatsNoAssignades = habilitatsDisponibles.getElementsNom();
        List<String> habilitatsAssignades = aPlayer.getHabilitats().getElementsNom();
        /*for (String nom : habilitatsAssignades) {
            habilitatsNoAssignades.remove(nom);
        }*/
         habilitatsNoAssignades.removeAll(habilitatsAssignades);
        return habilitatsNoAssignades;
    }

    public static boolean afegirHabilitatJugador(Jugador aPlayer, String habilitatSeleccionada) {
        if(aPlayer == null) throw new IllegalArgumentException("Jugador no pot ser nul.");
        if(habilitatSeleccionada == null || habilitatSeleccionada.isEmpty()) throw new IllegalArgumentException("Cal indicar el nom");
        if( habilitatsDisponibles == null ) new MasterController();
        ArbreBinari ab = habilitatsDisponibles.isElement(habilitatSeleccionada);
        if( ab != null )
            return aPlayer.afegirHabilitat(ab.clonatgeProfund());
        return false;
    }

    public static void desaJugador(Jugador aPlayer) throws IOException {
        GestorFitxers.desaJugador(aPlayer);
    }

    public static boolean activarTalent(Jugador aPlayer, String habilitat, String talent) throws MyException {
        return aPlayer.activarTalent(habilitat, talent, true);
    }
}
