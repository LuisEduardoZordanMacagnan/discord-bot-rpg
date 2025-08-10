package org.example.modelo;

public class Personagem {
    private String id;
    private String nome;
    private Integer maxCabeca;
    private Integer cabeca;
    private Integer maxTorso;
    private Integer torso;
    private Integer maxBracoDireito;
    private Integer bracoDireito;
    private Integer maxBracoEsquerdo;
    private Integer bracoEsquerdo;
    private Integer maxPernaDireita;
    private Integer pernaDireita;
    private Integer maxPernaEsquerda;
    private Integer pernaEsquerda;
    private Integer sanidade;
    private Integer maxSanidade;
    private String resistencia;

    public Personagem() {
    }

    public Personagem(String id, String nome, Integer maxCabeca, Integer cabeca, Integer maxTorso, Integer torso, Integer maxBracoDireito, Integer bracoDireito, Integer maxBracoEsquerdo, Integer bracoEsquerdo, Integer maxPernaDireita, Integer pernaDireita, Integer maxPernaEsquerda, Integer pernaEsquerda, Integer sanidade, Integer maxSanidade, String resistencia) {
        this.id = id;
        this.nome = nome;
        this.maxCabeca = maxCabeca;
        this.cabeca = cabeca;
        this.maxTorso = maxTorso;
        this.torso = torso;
        this.maxBracoDireito = maxBracoDireito;
        this.bracoDireito = bracoDireito;
        this.maxBracoEsquerdo = maxBracoEsquerdo;
        this.bracoEsquerdo = bracoEsquerdo;
        this.maxPernaDireita = maxPernaDireita;
        this.pernaDireita = pernaDireita;
        this.maxPernaEsquerda = maxPernaEsquerda;
        this.pernaEsquerda = pernaEsquerda;
        this.sanidade = sanidade;
        this.maxSanidade = maxSanidade;
        this.resistencia = resistencia;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getMaxCabeca() {
        return maxCabeca;
    }

    public void setMaxCabeca(Integer maxCabeca) {
        this.maxCabeca = maxCabeca;
    }

    public Integer getCabeca() {
        return cabeca;
    }

    public void setCabeca(Integer cabeca) {
        this.cabeca = cabeca;
    }

    public Integer getMaxTorso() {
        return maxTorso;
    }

    public void setMaxTorso(Integer maxTorso) {
        this.maxTorso = maxTorso;
    }

    public Integer getTorso() {
        return torso;
    }

    public void setTorso(Integer torso) {
        this.torso = torso;
    }

    public Integer getMaxBracoDireito() {
        return maxBracoDireito;
    }

    public void setMaxBracoDireito(Integer maxBracoDireito) {
        this.maxBracoDireito = maxBracoDireito;
    }

    public Integer getBracoDireito() {
        return bracoDireito;
    }

    public void setBracoDireito(Integer bracoDireito) {
        this.bracoDireito = bracoDireito;
    }

    public Integer getMaxBracoEsquerdo() {
        return maxBracoEsquerdo;
    }

    public void setMaxBracoEsquerdo(Integer maxBracoEsquerdo) {
        this.maxBracoEsquerdo = maxBracoEsquerdo;
    }

    public Integer getBracoEsquerdo() {
        return bracoEsquerdo;
    }

    public void setBracoEsquerdo(Integer bracoEsquerdo) {
        this.bracoEsquerdo = bracoEsquerdo;
    }

    public Integer getMaxPernaDireita() {
        return maxPernaDireita;
    }

    public void setMaxPernaDireita(Integer maxPernaDireita) {
        this.maxPernaDireita = maxPernaDireita;
    }

    public Integer getPernaDireita() {
        return pernaDireita;
    }

    public void setPernaDireita(Integer pernaDireita) {
        this.pernaDireita = pernaDireita;
    }

    public Integer getMaxPernaEsquerda() {
        return maxPernaEsquerda;
    }

    public void setMaxPernaEsquerda(Integer maxPernaEsquerda) {
        this.maxPernaEsquerda = maxPernaEsquerda;
    }

    public Integer getPernaEsquerda() {
        return pernaEsquerda;
    }

    public void setPernaEsquerda(Integer pernaEsquerda) {
        this.pernaEsquerda = pernaEsquerda;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getSanidade() {
        return sanidade;
    }

    public void setSanidade(Integer sanidade) {
        this.sanidade = sanidade;
    }

    public Integer getMaxSanidade() {
        return maxSanidade;
    }

    public void setMaxSanidade(Integer maxSanidade) {
        this.maxSanidade = maxSanidade;
    }

    public String getResistencia() {
        return resistencia;
    }

    public void setResistencia(String resistencia) {
        this.resistencia = resistencia;
    }

    public void resetarVida() {
        cabeca = maxCabeca;
        torso = maxTorso;
        bracoDireito = maxBracoDireito;
        bracoEsquerdo = maxBracoEsquerdo;
        pernaDireita = maxPernaDireita;
        pernaEsquerda = maxPernaEsquerda;
        sanidade = maxSanidade;
    }

    public void resetarMax() {
        if (cabeca == null) { cabeca = 0; }
        if (torso == null) { torso = 0; }
        if (bracoDireito == null) { bracoDireito = 0; }
        if (bracoEsquerdo == null) { bracoEsquerdo = 0; }
        if (pernaDireita == null) { pernaDireita = 0; }
        if (pernaEsquerda == null) { pernaEsquerda = 0; }
        if (sanidade == null) { sanidade = 0; }
    }

    public Double getResistenciaCalculada(Integer vida){
        if(resistencia==null){
            return null;
        }
        Double resistenciaCalculada;
        if (resistencia.contains("%")){
            resistenciaCalculada = Double.parseDouble(resistencia.replace("%", ""));
            return (resistenciaCalculada/100)*vida;
        }
        return Double.parseDouble(resistencia);
    }
}
