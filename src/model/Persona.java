package model;

public class Persona {

    private int id;
    private int utenteId;
    private String nome;
    private String cognome;
    private String indirizzo;
    private String telefono;
    private int eta;

    //costruttore per persone nuove ancora non inserite in persistenza
    public Persona(int utenteId, String nome, String cognome, String telefono, String indirizzo,  int eta) {
        this.id = 0;
        this.utenteId = utenteId;
        this.nome = nome;
        this.cognome = cognome;
        this.indirizzo = indirizzo;
        this.telefono = telefono;
        this.eta = eta;
    }

    // costruttore completo usato dal DAO quando legge dal db
    public Persona(int id, int utenteId, String nome, String cognome, String telefono, String indirizzo,
                    int eta) {
        this.id = id;
        this.utenteId = utenteId;
        this.nome = nome;
        this.cognome = cognome;
        this.telefono = telefono;
        this.indirizzo = indirizzo;
        this.eta = eta;
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getEta() {
        return eta;
    }

    public void setEta(int eta) {
        this.eta = eta;
    }

    public int getUtenteId() {
        return utenteId;
    }

    public void setUtenteId(int utenteId) {
        this.utenteId = utenteId;
    }
}
