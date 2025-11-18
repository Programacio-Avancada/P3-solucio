package presentacio;


import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;
import controller.MasterController;
import domini.Jugador;
import domini.MyException;
import persistencia.GestorFitxers;

import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MenuLanterna {
    private static Screen screen;
    private static List<String> playerNames;
    private static String missatge = "";


    public static void main(String[] args) throws IOException {
        Font font = new Font("Consolas", Font.PLAIN, 20);
        SwingTerminalFontConfiguration fontConfig =
                SwingTerminalFontConfiguration.newInstance(font);

        DefaultTerminalFactory terminalFactory = new DefaultTerminalFactory()
                .setTerminalEmulatorFontConfiguration(fontConfig)
                .setInitialTerminalSize(new TerminalSize(120, 32))
                .setForceAWTOverSwing(true);

        screen = terminalFactory.createScreen();
        screen.startScreen();

        playerNames = GestorFitxers.getNomJugadors();
        playerNames.add("Crear un nou jugador");
        playerNames.add("Sortir");

        pantallaInicial();

        screen.stopScreen();

    }

    private static void pantallaInicial() throws IOException {
        int size = playerNames.size();
        int index = 0;
        boolean sortir = false;

        while (!sortir) {
            screen.clear();
            TextGraphics tg = screen.newTextGraphics();

            for (int i = 0; i < size; i++) {
                String text = (i == index ? "> " : "  ") + playerNames.get(i);
                tg.putString(2, 2 + i, text);
            }
            if(!missatge.isEmpty()){
                tg.setForegroundColor(TextColor.ANSI.YELLOW);
                tg.putString(2,size+2,missatge);
                tg.setForegroundColor(TextColor.ANSI.WHITE);
            }

            screen.refresh();

            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.ArrowDown) {
                index = (index + 1) % size;
            } else if (key.getKeyType() == KeyType.ArrowUp) {
                index = (index - 1 + size) % size;
            } else if (key.getKeyType() == KeyType.Enter) {
                sortir = true;
            }
        }
        missatge = "";
        if (index == size - 1) { // Sortir
            // Parar la pantalla abans de sortir
            screen.stopScreen();
            System.exit(0);
        }
        if (index == size - 2) { // Crear nou jugador
            String nomNouJugador = pantallaDemanarNom(size + 3);
            try {
                Jugador aPlayer = MasterController.nouJugador(nomNouJugador);
                playerNames.add(size - 2, nomNouJugador);
                pantallaJugador(aPlayer);
                MasterController.desaJugador(aPlayer);
                missatge = "-> Jugador " + aPlayer.getNom() + " guardat.";
            }catch (IOException _e){
                missatge = "-> Error al guardar el jugador " + nomNouJugador;
            }catch (Exception e){
                missatge = e.getMessage();
            }
        } else {
            System.out.println("Has triat: " + playerNames.get(index));
            try {
                Jugador aPlayer = MasterController.getJugador(playerNames.get(index));
                pantallaJugador(aPlayer);
                MasterController.desaJugador(aPlayer);
                missatge = "-> Jugador " + aPlayer.getNom() + " guardat.";
            }catch (IOException _e){
                missatge = "-> Error al guardar el jugador";
            }catch (Exception e) {
                missatge = e.getMessage();
            }
        }
        pantallaInicial();
    }

    private static void pantallaJugador(Jugador aPlayer) throws IOException {
        List<String> talents = aPlayer.mostraTalents();
        talents.add("Afegir nova habilitat");
        talents.add("Tornar enrere");
        int index = 0, size = talents.size();
        // posicionar el primer valor a escollir
        index = checkIndex(index,size,talents,+1);
        String text = "";
        boolean sortir = false;
        while (!sortir) {
            screen.clear();
            TextGraphics tg = screen.newTextGraphics();
            tg.putString(2, 2, "Benvingut, " + aPlayer.getNom() + "!");
            tg.putString(2, 4, "Experiència: " + aPlayer.getExperiencia());
            tg.putString(2, 6, "Habilitats: ");
            for (int i = 0; i < size; i++) {
                text = "  " + talents.get(i);
                if (i == index) {
                    text = "> " + text.substring(2);
                }
                tg.putString(2, 8 + i, text);
            }
            if (!missatge.isEmpty()){
                tg.setForegroundColor(TextColor.ANSI.YELLOW);
                tg.putString(2, size + 8, missatge);
                tg.setForegroundColor(TextColor.ANSI.WHITE);
            }
            screen.refresh();

            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.ArrowDown) {
                index = checkIndex(index, size, talents,+1);
            } else if (key.getKeyType() == KeyType.ArrowUp) {
                index = checkIndex(index, size, talents,-1);
            } else if (key.getKeyType() == KeyType.Enter) {
                sortir = true;
            }
        }
        missatge = "";
        if( index == size -1) return; // Tornar enrere
        if( index == size -2) { // Afegir nova habilitat
            pantallaAfegirNovaHabilitat(aPlayer);
        }else {
            try {
                String[] parts = talents.get(index).split("(Inactiu)");
                if (parts.length < 2) {
                    return; // No es pot activar un talent actiu
                }
                String habilitat = "", talent;
                talent = parts[0];
                talent = talent.substring(0, talent.length() - 1).trim();
                for (int i = index; i >= 0; i--) {
                    text = talents.get(i);
                    if (text.startsWith("*")) {
                        habilitat = text.substring(1);
                        break;
                    }
                }
                System.out.print(habilitat + " - " + talent);
                boolean activat = MasterController.activarTalent(aPlayer,habilitat, talent);
                missatge = (activat ? "-> Talent activat!" : "-> No s'ha pogut activar el talent.");
            } catch (MyException e) {
                missatge = e.getMessage();
            }
        }
        pantallaJugador(aPlayer);
    }
    private static int checkIndex(int index,int size,List<String> talents,int mod){
        index = (index + size + mod) % size;
        String text = "  " + talents.get(index);
        while (text.contains("*") || text.contains("(Actiu)")) {
            index = (index + size + mod) % size; // saltar habilitats i talents actius
            text = "  " + talents.get(index);
        }
        return index;
    }

    private static void pantallaAfegirNovaHabilitat(Jugador aPlayer) throws IOException {
        List<String> habilitatsDisponibles = MasterController.getHabilitatsNoAssignades(aPlayer);
        if( habilitatsDisponibles.isEmpty()) {
            missatge = "-> No hi ha habilitats disponibles per assignar.";
            return;
        }
        int habIndex = 0, habSize = habilitatsDisponibles.size();
        boolean habSortir = false;
        while (!habSortir) {
            screen.clear();
            TextGraphics tg = screen.newTextGraphics();
            tg.putString(2, 2, "Selecciona una habilitat per afegir:");
            for (int i = 0; i < habSize; i++) {
                String text = (i == habIndex ? "> " : "  ") + habilitatsDisponibles.get(i);
                tg.putString(2, 4 + i, text);
            }

            screen.refresh();

            KeyStroke key = screen.readInput();
            if (key.getKeyType() == KeyType.ArrowDown) {
                habIndex = (habIndex + 1) % habSize;
            } else if (key.getKeyType() == KeyType.ArrowUp) {
                habIndex = (habIndex - 1 + habSize) % habSize;
            } else if (key.getKeyType() == KeyType.Enter) {
                habSortir = true;
            }
        }
        String habilitatSeleccionada = habilitatsDisponibles.get(habIndex);
        boolean res = MasterController.afegirHabilitatJugador(aPlayer, habilitatSeleccionada);
        missatge = ( res ? "-> Habilitat " + habilitatSeleccionada + " afegida a " + aPlayer.getNom() : "-> Error al afegir l'habilitat");
    }

    private static String pantallaDemanarNom(int row) throws IOException {
        StringBuilder nom = new StringBuilder();
        boolean done = false;

        screen.clear();
        TextGraphics tg = screen.newTextGraphics();
        String missatge = "Introdueix el nom del nou jugador: ";

        // Dibuixar mensaje inicial
        tg.putString(2, row, missatge);

        // Mostrar y actualizar mentre se escribe
        while (!done) {
            // Mostrar el nombre tecleado
            tg.putString(2 + missatge.length(), row, nom + " "); // espacio para borrar restos
            // Colocar el cursor al final del texto
            screen.setCursorPosition(new TerminalPosition(2 + missatge.length() + nom.length(), row));
            screen.refresh();

            KeyStroke key = screen.readInput();
            if (key == null) continue;

            KeyType kt = key.getKeyType();

            if (kt == KeyType.Enter) {
                done = true;
            } else if (kt == KeyType.Escape || kt == KeyType.EOF) {
                // Cancel·lar entrada
                nom.setLength(0);
                done = true;
            } else if (kt == KeyType.Backspace) {
                if (!nom.isEmpty()) nom.deleteCharAt(nom.length() - 1);
            } else if (kt == KeyType.Character) {
                Character c = key.getCharacter();
                if (c != null) nom.append(c);
            }
        }

        // Amagar cursor abans de tornar
        screen.setCursorPosition(null);
        screen.refresh();

        return nom.toString().trim();
    }
}


/* TODO: Ara mateix tots els missatges surten al output,
 * modifica aquesta classe per tal que mostri un missatge al màster.
 */
