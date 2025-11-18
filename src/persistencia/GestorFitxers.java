package persistencia;

import controller.MasterController;
import domini.ArbreBinari;
import domini.Jugador;
import domini.SequenciaEnllacada;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GestorFitxers {

    public static List<String> getNomJugadors(){
        File folder = new File("files/players");
        List<String> playerNames = new ArrayList<>();

        // Comprovar que la carpeta existeix i és vàlida
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles((_dir, name) -> name.toLowerCase().endsWith(".json"));
            if (files != null) {
                for (File f : files) {
                    // Eliminar l’extensió .json per quedar-nos només amb el nom del jugador
                    String fileName = f.getName();
                    if (fileName.endsWith(".json")) {
                        playerNames.add(fileName.substring(0, fileName.length() - 5));
                    }
                }
            }
        }
        return playerNames;
    }
    public static Jugador carregarJugador(String nomJugador, SequenciaEnllacada<ArbreBinari> habilitatsDisponibles) throws Exception {
        String json = Files.readString(Paths.get("files/players/"+nomJugador+".json"));

        Jugador elJugador = new Jugador(getValue(json, "\"nomJugador\"\\s*:\\s*\"(.*?)\""));
        elJugador.setExperiencia(Integer.parseInt(getValue(json, "\"experiencia\"\\s*:\\s*(\\d+)")));

        Pattern habPattern = Pattern.compile("\\{\\s*\"nom\"\\s*:\\s*\"(.*?)\".*?\\[(.*?)\\]", Pattern.DOTALL);
        Matcher read = habPattern.matcher(json);
        while (read.find()) {
            String nomHabilitat = read.group(1);
            if(! MasterController.afegirHabilitatJugador(elJugador, nomHabilitat) ) continue;
            String talentsText = read.group(2);
            /*Matcher t = Pattern.compile("\"(.*?)\"").matcher(talentsText);
            while (t.find()) {
                elJugador.activarTalent(nomHabilitat, t.group(1),false);
            }*/
            if(! talentsText.isEmpty())
            for (String talent : talentsText.split(",")) {
                elJugador.activarTalent(nomHabilitat, talent.trim(),false);
            }
        }
        return elJugador;
    }
    private static String getValue(String json, String regex) {
        Matcher m = Pattern.compile(regex).matcher(json);
        return m.find() ? m.group(1) : "";
    }
    public static void desaJugador(Jugador elJugador) throws IOException {

        String filePath = "files/players/" + elJugador.getNom() + ".json";
        StringBuilder sb = elJugador.desaJugador();
        Files.writeString(Path.of(filePath), sb.toString());
    }
    public static ArbreBinari carregarArbre(String nomFitxer) {
        String filename = nomFitxer;
        if( ! filename.startsWith("files/ability/")) filename = "files/ability/" + filename;
        if( ! filename.endsWith(".txt")) filename += ".txt";
        // versió inicial: carregar només 3 talents simples
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            return new ArbreBinari(nomFitxer, br);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
