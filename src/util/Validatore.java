package util;

public class Validatore {

    public static String validaNome(String s, String etichetta) {
        if (s == null || s.isBlank()) return etichetta + " obbligatorio.";
        if (s.length() > 50) return etichetta + " troppo lungo (max 50).";
        if (!s.matches("[\\p{L} '\\-]+")) {
            return etichetta + ": ammessi solo lettere, spazi, apostrofo e trattino.";
        }
        return null;
    }

    public static String validaTelefono(String s) {
        if (s == null || s.isBlank()) return null;   // opzionale
        if (s.length() > 20) return "Telefono troppo lungo (max 20).";
        if (!s.matches("[0-9 +\\-/]+")) {
            return "Telefono: ammessi solo cifre, spazi, '+', '-' e '/'.";
        }
        return null;
    }

    public static String validaIndirizzo(String s) {
        if (s == null) return null;
        if (s.length() > 200) return "Indirizzo troppo lungo (max 200).";
        return null;
    }
}