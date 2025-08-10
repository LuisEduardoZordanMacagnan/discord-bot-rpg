package org.example.controle;

import org.example.modelo.Personagem;

import java.util.ArrayList;
import java.util.Arrays;

public class Outros {

    public static Outros instancia;
    ArrayList<String> ordem = new ArrayList<String>();
    Integer turno;
    ArrayList<String> balas = new ArrayList<>();
    String[] balasVetor = {
            /*1*/"Pequeno Viktor \nCaso dano crítico, o dano será triplicado.",
            /*2*/"Neurotoxina Oxidante \nAplica envenenamento e/ou oxidação (3 de dano a cada turno por 1 rodada), maior dano em biológicos (+1d8)",
            /*3*/"Alta Voltagem \nDano elétrico, maior dano em maquinários (+1d8)",
            /*4*/"Caça Recopensa \nEscolhe o membro que vai acertar e passa por qualquer cobertura",
            /*5*/"Molotov Compacto \nDano se torna de fogo, causa 1d2 de dano por 1d6 turnos",
            /*6*/"Abaixo de 0 \nCongela o membro acertado por 1d3 turnos, aumenta em 10 pontos a minimo para destruir o membro"
    };
    ArrayList<Personagem> inimigos = new ArrayList<Personagem>();
    Integer utilizacoesHal;

    private Outros () {}

    public static Outros getInstancia() {
        if (instancia == null){
            instancia = new Outros();
        }
        return instancia;
    }

    public void setarOrdemBatalha(String ordemString){
        ordem.clear();
        turno = 0;
        ordemString = ordemString.replace(", "," ");
        for (String string : ordemString.split(" ")) {
            ordem.add(string);
        }
    }

    public ArrayList<String> getOrdemBatalha(){
        return ordem;
    }

    public boolean removeDaOrdem(String p){
        if (ordem.contains(p)){
            ordem.remove(p);
            return true;
        }
        return false;
    }

    public void adicionarDaOrdem(String p){
        ordem.add(p);
    }

    public String getOrdem(){
        return ordem.toString();
    }

    public String proxTurno(){
        String escolhido = ordem.get(turno++);
        if (turno >= ordem.size()){
            turno = 0;
        }
        return escolhido;
    }

    public void recarregar(){
        balas.clear();
        balas.addAll(Arrays.asList(balasVetor));
    }

    public String atirar(){
        if (!balas.isEmpty()) {
            Integer n = Math.toIntExact(Math.round(Math.random() * (balas.size()-1)));
            String bala = balas.get(n);
            balas.remove(bala);
            return bala;
        }else{
            return null;
        }
    }

    public ArrayList<Personagem> getInimigos(){
        return inimigos;
    }

    public Personagem getInimigo(String nome){
        for (Personagem inimigo : inimigos) {
            if (inimigo.getNome().equals(nome)) {
                return inimigo;
            }
        }
        return null;
    }

    public void inserirInimigo(Personagem inimigo){
        inimigos.add(inimigo);
    }

    public void removerInimigo(Personagem inimigo){
        inimigos.remove(inimigo);
    }

    public void limparInimigos(){
        inimigos.clear();
    }

    public boolean hal(){
        if (utilizacoesHal == null || utilizacoesHal < 0){
            utilizacoesHal = 0;
        }

        utilizacoesHal++;

        if (utilizacoesHal >= 3){
            utilizacoesHal = 0;
            return true;
        }
        return false;
    }

    public void menosCargaHal(Integer n){
        if (utilizacoesHal == null || utilizacoesHal < 0){
            utilizacoesHal = 0;
        }

        utilizacoesHal = utilizacoesHal-n;
    }
}
