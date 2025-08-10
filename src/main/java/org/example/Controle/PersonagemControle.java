package org.example.controle;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import io.github.cdimascio.dotenv.Dotenv;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.example.modelo.Personagem;

import javax.print.Doc;
import java.util.ArrayList;

public class PersonagemControle {

    static PersonagemControle instancia;
    final Dotenv config = Dotenv.configure().load();
    final String tableName = config.get("NOME_TABLE");
    final String clusterName = config.get("NOME_CLUSTER");

    private PersonagemControle(){}

    public static PersonagemControle getInstancia(){
        if (instancia==null){
            instancia = new PersonagemControle();
        }

        return instancia;
    }

    public void cadastrarPersonagem(String id, String nome) {
        MongoDatabase database = BancoDados.getInstancia().getDatabase(tableName);
        MongoCollection<Document> collection = database.getCollection(clusterName);

        collection.insertOne(new Document()
                .append("_id", id)
                .append("nome", nome)
        );
        System.out.println("Cadastrado com sucesso!");
    }

    public void atualizarPersonagem(Personagem personagem) {
        MongoDatabase database = BancoDados.getInstancia().getDatabase(tableName);
        MongoCollection<Document> collection = database.getCollection(clusterName);

        Document query = collection.find(Filters.eq("_id", personagem.getId())).first();

        if(query==null) {
            System.out.println("Erro ao atualizar personagem, personagem não encontrado");
            return;
        }
        Bson update = Updates.combine(
                Updates.set("_id", personagem.getId()),
                Updates.set("nome", personagem.getNome()),
                Updates.set("maxCabeca", personagem.getMaxCabeca()),
                Updates.set("cabeca", personagem.getCabeca()),
                Updates.set("maxTorso", personagem.getMaxTorso()),
                Updates.set("torso", personagem.getTorso()),
                Updates.set("maxBracoDireito", personagem.getMaxBracoDireito()),
                Updates.set("bracoDireito", personagem.getBracoDireito()),
                Updates.set("maxBracoEsquerdo", personagem.getMaxBracoEsquerdo()),
                Updates.set("bracoEsquerdo", personagem.getBracoEsquerdo()),
                Updates.set("maxPernaDireita", personagem.getMaxPernaDireita()),
                Updates.set("pernaDireita", personagem.getPernaDireita()),
                Updates.set("maxPernaEsquerda", personagem.getMaxPernaEsquerda()),
                Updates.set("pernaEsquerda", personagem.getPernaEsquerda()),
                Updates.set("sanidade", personagem.getSanidade()),
                Updates.set("maxSanidade", personagem.getMaxSanidade()),
                Updates.set("resistencia", personagem.getResistencia())
        );

        collection.updateOne(query, update);
        System.out.println("Atualizado com sucesso!");
    }

    public Personagem getPersonagem(String id) {
        MongoDatabase database = BancoDados.getInstancia().getDatabase(tableName);
        MongoCollection<Document> collection = database.getCollection(clusterName);

        Document query = collection.find(Filters.eq("_id", id)).first();

        if(query==null) {
            System.out.println("Erro ao buscar personagem, personagem não encontrado");
            return null;
        }

        Personagem personagem = carregaPersonagem(query);

        System.out.println("Personagem carregado com sucesso!");
        return personagem;
    }

    public ArrayList<Personagem> getPersonagemList() {
        MongoDatabase database = BancoDados.getInstancia().getDatabase(tableName);
        MongoCollection<Document> collection = database.getCollection(clusterName);
        ArrayList<Personagem> personagens = new ArrayList<Personagem>();

        for (Document query : collection.find()){
            personagens.add(carregaPersonagem(query));
        }

        return personagens;
    }
    
    private Personagem carregaPersonagem(Document query) {
        return new Personagem(
                query.getString("_id"),
                query.getString("nome"),
                query.getInteger("maxCabeca"),
                query.getInteger("cabeca"),
                query.getInteger("maxTorso"),
                query.getInteger("torso"),
                query.getInteger("maxBracoDireito"),
                query.getInteger("bracoDireito"),
                query.getInteger("maxBracoEsquerdo"),
                query.getInteger("bracoEsquerdo"),
                query.getInteger("maxPernaDireita"),
                query.getInteger("pernaDireita"),
                query.getInteger("maxPernaEsquerda"),
                query.getInteger("pernaEsquerda"),
                query.getInteger("sanidade"),
                query.getInteger("maxSanidade"),
                query.getString("resistencia")
        );
    }

    public Personagem getPersonagemNome(String nome) {
        MongoDatabase database = BancoDados.getInstancia().getDatabase(tableName);
        MongoCollection<Document> collection = database.getCollection(clusterName);

        Document query = collection.find(Filters.eq("nome", nome)).first();

        if(query==null) {
            System.out.println("Erro ao buscar personagem, personagem não encontrado");
            return null;
        }

        Personagem personagem = carregaPersonagem(query);

        System.out.println("Personagem carregado com sucesso!");
        return personagem;
    }

}
