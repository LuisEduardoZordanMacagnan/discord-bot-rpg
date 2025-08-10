package org.example.commands;

import io.github.cdimascio.dotenv.Dotenv;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.example.controle.Outros;
import org.example.controle.PersonagemControle;
import org.example.modelo.Personagem;
import org.example.modelo.cargos;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CommandManager extends ListenerAdapter {
    PersonagemControle pc = PersonagemControle.getInstancia();
    Outros outros = Outros.getInstancia();
    final Dotenv config = Dotenv.configure().load();

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        String command = event.getName();
        switch (command) {
            case "nome": {
                event.deferReply().queue();
                String nome = event.getOption("nome").getAsString();
                Personagem personagem = pc.getPersonagem(event.getMember().getId());
                if (personagem == null) {
                    pc.cadastrarPersonagem(event.getMember().getId(), nome);
                    event.getHook().sendMessage("Personagem de nome " + nome + " criado!").queue();
                } else {
                    personagem.setNome(nome);
                    pc.atualizarPersonagem(personagem);
                    event.getHook().sendMessage("Nome do personagem " + nome + " alterado!").queue();
                }
                break;
            }

            case "vida": {
                event.deferReply().queue();
                String nome;
                try {
                    nome = event.getOption("nome").getAsString();
                } catch (NullPointerException e) {
                    nome = null;
                }
                if (nome == null) {
                    Personagem p = pc.getPersonagem(event.getMember().getId());
                    if (p == null) {
                        event.getHook().sendMessage("Utilize o /nome antes!").queue();
                    } else {
                        if (!verificaCargo(event, cargos.NAO_PODE_VER_VIDA)) {
                            event.getHook().sendMessage(mensagemVida(p)).queue();
                        } else {
                            event.getHook().sendMessage("Não pode ver vida!").queue();
                        }
                    }
                } else if (nome.equals("*")) {
                    ArrayList<Personagem> personagens = pc.getPersonagemList();
                    String mensagem = "";
                    for (Personagem p : personagens) {
                        if (p.getId().equals(event.getMember().getId()) && verificaCargo(event, cargos.NAO_PODE_VER_VIDA)) {
                            mensagem += p.getNome() + "\n?";
                        } else {
                            mensagem += mensagemVida(p);
                        }
                        mensagem += "\n\n";
                    }
                    event.getHook().sendMessage("Está vendo a vida de todos").queue();
                    event.getHook().sendMessage(mensagem).setEphemeral(true).queue();
                } else {
                    Personagem p = pc.getPersonagemNome(nome);
                    if (p == null) {
                        event.getHook().sendMessage("Personagem não encontrado").queue();
                    } else {
                        if (p.getId().equals(event.getMember().getId()) && verificaCargo(event, cargos.NAO_PODE_VER_VIDA)) {
                            event.getHook().sendMessage("Não pode ver vida").setEphemeral(true).queue();
                        } else {
                            event.getHook().sendMessage("Está vendo a vida de "+p.getNome()).queue();
                            event.getHook().sendMessage(mensagemVida(p)).setEphemeral(true).queue();
                        }
                    }
                }
                break;
            }

            case "alterarvida": {
                event.deferReply().queue();

                Personagem personagem = pc.getPersonagem(event.getMember().getId());
                double[] desvantagem = null;
                String[] desvantagemMensagem = null;
                String nome = null;
                Integer atual = null;
                Integer max = null;

                Integer esc = (int) event.getOption("membro").getAsDouble();
                String operacao = event.getOption("operacao").getAsString();
                Integer qntVida = (int) event.getOption("vida").getAsDouble();
                Integer vida;

                switch (esc) {
                    case 8:
                    case 1:
                        nome = "Cabeça";
                        atual = personagem.getCabeca();
                        max = personagem.getMaxCabeca();
                        desvantagem = new double[]{personagem.getMaxCabeca() * 0.3, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Desmaiado!", "Morto!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setCabeca(vida);

                        if (esc!=8) break;
                    case 2:
                        nome = "Torso";
                        atual = personagem.getTorso();
                        max = personagem.getMaxTorso();
                        desvantagem = new double[]{personagem.getMaxTorso() * 0.3, 0, -20};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Incapacitado!", "Morto!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setTorso(vida);

                        if (esc!=8) break;
                    case 3:
                        nome = "Sanidade";
                        atual = personagem.getSanidade();
                        max = personagem.getMaxSanidade();
                        desvantagem = new double[]{personagem.getMaxSanidade() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Perca de Controle!", "Insano!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setSanidade(vida);

                        if (esc!=8) break;
                    case 4:
                        nome = "Braço Direito";
                        atual = personagem.getBracoDireito();
                        max = personagem.getMaxBracoDireito();
                        desvantagem = new double[]{personagem.getMaxBracoDireito() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Inutilizável!", "Perca de membro!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setBracoDireito(vida);

                        if (esc!=8) break;
                    case 5:
                        nome = "Braço Esquerdo";
                        atual = personagem.getBracoEsquerdo();
                        max = personagem.getMaxBracoEsquerdo();
                        desvantagem = new double[]{personagem.getMaxBracoEsquerdo() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Inutilizável!", "Perca de membro!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setBracoEsquerdo(vida);

                        if (esc!=8) break;
                    case 6:
                        nome = "Perna Direita";
                        atual = personagem.getPernaDireita();
                        max = personagem.getMaxPernaDireita();
                        desvantagem = new double[]{personagem.getMaxPernaDireita() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Inutilizável!", "Perca de membro!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setPernaDireita(vida);

                        if (esc!=8) break;
                    case 7:
                        nome = "Perna Esquerda";
                        atual = personagem.getPernaEsquerda();
                        max = personagem.getMaxPernaEsquerda();
                        desvantagem = new double[]{personagem.getMaxPernaEsquerda() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Inutilizável!", "Perca de membro!"};

                        vida = alteraVida(nome, desvantagem, desvantagemMensagem, max, atual, operacao, qntVida, personagem, event);
                        personagem.setPernaEsquerda(vida);

                        if (esc!=8) break;
                }

                pc.atualizarPersonagem(personagem);

                break;
            }

            case "reset": {
                event.deferReply().queue();
                Personagem personagem = pc.getPersonagem(event.getMember().getId());
                if (personagem == null) {
                    event.getHook().sendMessage("Utilize /nome antes!").queue();
                } else {
                    personagem.resetarVida();
                    pc.atualizarPersonagem(personagem);
                    event.getHook().sendMessage("Vida de " + personagem.getNome() + " resetada!").queue();
                }
                break;
            }

            case "ordem": {
                event.deferReply().queue();
                if (!(verificaCargo(event, cargos.MESTRE))){
                    event.getHook().sendMessage("Comando de administrador!").queue();
                    return;
                }
                if (event.getOption("ordem").getAsString().equals("*")){
                    String mensagem="";
                    for (String s : outros.getOrdemBatalha()){
                        mensagem+=s+"\n";
                    }
                    event.getHook().sendMessage(mensagem).queue();
                }else{
                    if (event.getOption("ordem").getAsString().startsWith("-")){
                        String p = event.getOption("ordem").getAsString().substring(1);
                        if (outros.removeDaOrdem(p)){
                            event.getHook().sendMessage(p+" removido da ordem").queue();
                        }else{
                            event.getHook().sendMessage("Não foi possível encontrar: "+p).queue();
                        }
                    }else {
                        if (event.getOption("ordem").getAsString().startsWith("+")){
                            String p = event.getOption("ordem").getAsString().substring(1);
                            outros.adicionarDaOrdem(p);
                            event.getHook().sendMessage(p+" adicionado").queue();
                        }else {
                            outros.setarOrdemBatalha(event.getOption("ordem").getAsString());
                            event.getHook().sendMessage("Ordem de batalha setada!\nTurno: " + outros.proxTurno()).queue();
                        }
                    }
                }
                break;
            }

            case "prox": {
                event.deferReply().queue();
                event.getHook().sendMessage("Turno: " + outros.proxTurno()).queue();
                break;
            }

            case "max": {
                event.deferReply().queue();

                Personagem p = pc.getPersonagem(event.getMember().getId());
                if (p == null) {
                    event.getHook().sendMessage("Personagem não encontrado!").queue();
                    return;
                }

                try{ p.setMaxCabeca((int) event.getOption("cabeca").getAsDouble()); }catch (NullPointerException ignored){};
                try{ p.setMaxTorso((int) event.getOption("torso").getAsDouble());}catch (NullPointerException ignored) {}
                try{ p.setMaxSanidade((int) event.getOption("sanidade").getAsDouble()); }catch (NullPointerException ignored) {}
                try{ p.setMaxBracoDireito((int) event.getOption("braco_direito").getAsDouble()); }catch (NullPointerException ignored) {}
                try{ p.setMaxBracoEsquerdo((int) event.getOption("braco_direito").getAsDouble()); }catch (NullPointerException ignored) {}
                try{ p.setMaxPernaDireita((int) event.getOption("braco_direito").getAsDouble()); }catch (NullPointerException ignored) {}
                try{ p.setMaxPernaEsquerda((int) event.getOption("braco_direito").getAsDouble()); }catch (NullPointerException ignored) {}

                p.resetarMax();
                pc.atualizarPersonagem(p);

                event.getHook().sendMessage(
                        "Max Cabeca: " + p.getMaxCabeca() + "\n" +
                                "Max Torso: " + p.getMaxTorso() + "\n" +
                                "Max Sanidade: " + p.getMaxSanidade() + "\n" +
                                "Max Braço Direito: " + p.getMaxBracoDireito() + "\n" +
                                "Max Braço Esquerdo: " + p.getMaxBracoEsquerdo() + "\n" +
                                "Max Perna Direita: " + p.getMaxPernaDireita() + "\n" +
                                "Max Perna Esquerda: " + p.getMaxPernaEsquerda()
                ).queue();
                break;
            }

            case "inimigos":{
                event.deferReply().queue();

                if (!verificaCargo(event, cargos.MESTRE)) {
                    event.getHook().sendMessage("Comando de administrador!").queue();
                    return;
                }

                Integer operacao = event.getOption("operacao").getAsInt();
                String nome = event.getOption("nome").getAsString();
                Integer vida;
                Integer operavaoVida;
                Integer membro;
                try{
                    vida = (int) event.getOption("vida").getAsDouble();

                }catch (Exception e){
                    vida=null;
                    System.out.println(e.getMessage());
                }
                try {
                    operavaoVida = (int) event.getOption("vidaoperacao").getAsDouble();
                    membro = (int) event.getOption("membro").getAsDouble();
                }catch (Exception e){
                    operavaoVida=null;
                    membro=null;
                    System.out.println(e.getMessage());
                }

                Personagem inimigo = outros.getInimigo(nome);

                switch (operacao) {
                    case 1:{
                        if (inimigo != null) {
                            event.getHook().sendMessage("Já existe um inimigo com esse nome!").queue();
                            return;
                        }
                        if (vida == null) {
                            event.getHook().sendMessage("Vida não informada").queue();
                            return;
                        }
                        inimigo = new Personagem("", nome, vida, vida, vida, vida, vida, vida, vida, vida, vida, vida, vida, vida, vida, vida, null);
                        outros.inserirInimigo(inimigo);
                        event.getHook().sendMessage("Inimigo "+inimigo.getNome()+" criado!").queue();

                        break;
                    }
                    case 2:{
                        if (nome.equals("*")){
                            outros.limparInimigos();
                            event.getHook().sendMessage("Todos inimigos deletados").queue();
                        }else{
                            if (inimigo==null){
                                event.getHook().sendMessage("Inimigo não encontrado").queue();
                                return;
                            }
                            outros.removerInimigo(inimigo);
                            event.getHook().sendMessage("Inimigo "+inimigo.getNome()+" removido!").queue();
                        }

                        break;
                    }
                    case 3:{
                        if (inimigo == null) {
                            event.getHook().sendMessage("Inimigo não encontrado").queue();
                            return;
                        }
                        if (vida == null) {
                            event.getHook().sendMessage("Vida não informada").queue();
                            return;
                        }
                        if (operavaoVida == null) {
                            event.getHook().sendMessage("Operação de vida ou membro não informado").queue();
                            return;
                        }
                        String membroString = "";
                        Integer atual=0;
                        Integer max=0;
                        switch (membro) {
                            case 1: atual = inimigo.getCabeca(); max = inimigo.getMaxCabeca(); membroString="Cabeça"; break;
                            case 2: atual = inimigo.getTorso(); max = inimigo.getMaxTorso(); membroString="Torso"; break;
                            case 3: atual = inimigo.getSanidade(); max = inimigo.getMaxSanidade(); membroString="Sanidade"; break;
                            case 4: atual = inimigo.getBracoDireito(); max = inimigo.getMaxBracoDireito(); membroString="Braço Direito"; break;
                            case 5: atual = inimigo.getBracoEsquerdo(); max = inimigo.getMaxBracoEsquerdo(); membroString="Braço Esquerdo"; break;
                            case 6: atual = inimigo.getPernaDireita(); max = inimigo.getMaxPernaDireita(); membroString="Perna Direita"; break;
                            case 7: atual = inimigo.getPernaEsquerda(); max = inimigo.getMaxPernaEsquerda(); membroString="Perna Esquerda"; break;
                        }
                        switch (operavaoVida) {
                            case 1:{atual = atual+vida; break;}
                            case 2:{atual = atual-vida; break;}
                        }
                        if (atual > max) {
                            atual = max;
                        }
                        switch (membro) {
                            case 1: inimigo.setCabeca(atual); break;
                            case 2: inimigo.setTorso(atual); break;
                            case 3: inimigo.setSanidade(atual); break;
                            case 4: inimigo.setBracoDireito(atual); break;
                            case 5: inimigo.setBracoEsquerdo(atual); break;
                            case 6: inimigo.setPernaDireita(atual); break;
                            case 7: inimigo.setPernaEsquerda(atual); break;
                        }
                        outros.removerInimigo(inimigo);
                        outros.inserirInimigo(inimigo);
                        String mensagem = inimigo.getNome()+": "+membroString+": "+atual+"/"+max;
                        if(atual<=0){
                            mensagem+="\n**Fatalidade!**";
                        }
                        event.getHook().sendMessage(mensagem).queue();

                        break;
                    }
                    case 4:{
                        String mensagem = "";
                        if (nome.equals("*")){
                            if (!outros.getInimigos().isEmpty()) {
                                for (Personagem i : outros.getInimigos()) {
                                    mensagem += mensagemVida(i);
                                }
                            }else{
                                mensagem="Lista vazia";
                            }
                        }else{
                            if (inimigo==null){
                                event.getHook().sendMessage("Inimigo não encontrado").queue();
                                return;
                            }
                            mensagem = mensagemVida(inimigo);
                        }
                        event.getHook().sendMessage(mensagem).queue();

                        break;
                    }
                }

                break;
            }

            case "criarinimigo":{
                event.deferReply().queue();

                if(!verificaCargo(event, cargos.MESTRE)){
                    event.getHook().sendMessage("Comando de adminsitrador!").queue();
                    return;
                }

                String nome = event.getOption("nome").getAsString();
                Integer cabeca = (int) event.getOption("cabeca").getAsDouble(),
                torso = (int) event.getOption("torso").getAsDouble(),
                sanidade = (int) event.getOption("sanidade").getAsDouble(),
                bracoDireito = (int) event.getOption("braco_direito").getAsDouble(),
                bracoEsquerdo = (int) event.getOption("braco_esquerdo").getAsDouble(),
                pernaDireita = (int) event.getOption("perna_direita").getAsDouble(),
                pernaEsquerda = (int) event.getOption("perna_esquerda").getAsDouble();


                Personagem inimigo = outros.getInimigo(nome);

                if (inimigo != null) {
                    event.getHook().sendMessage("Já existe um inimigo com esse nome!").queue();
                    return;
                }

                inimigo = new Personagem("", nome, cabeca, cabeca, torso, torso, bracoDireito, bracoDireito, bracoEsquerdo, bracoEsquerdo, pernaDireita, pernaDireita, pernaEsquerda, pernaEsquerda, sanidade, sanidade, null);
                outros.inserirInimigo(inimigo);
                event.getHook().sendMessage("Inimigo "+inimigo.getNome()+" criado!").queue();

                break;
            }

            case "pew":{
                event.deferReply().queue();
                if (!verificaCargo(event, cargos.PEW)) {
                    event.getHook().sendMessage("Não possui permissão").queue();
                    return;
                }
                String bala = outros.atirar();
                if (bala != null) {
                    event.getHook().sendMessage(bala).queue();
                }else{
                    event.getHook().sendMessage("Sem Munição").queue();
                }

                break;
            }

            case "re":{
                event.deferReply().queue();
                if (!verificaCargo(event, cargos.PEW)){
                    event.getHook().sendMessage("Não possui permissão").queue();
                    return;
                }
                outros.recarregar();
                event.getHook().sendMessage("Recarregado").queue();

                break;
            }

            case "hal":{
                event.deferReply().queue();

                if (!verificaCargo(event, cargos.HAL)){
                    event.getHook().sendMessage("Não possui H.A.L.").queue();
                    return;
                }

                Integer cabecaCombate = 1;
                Integer sanidadeCombate = 2;
                Integer cabeca = 2;
                Integer sanidade = 5;

                Personagem personagem = pc.getPersonagem(event.getUser().getId());
                if (personagem == null) {
                    event.getHook().sendMessage("Personagem não encontrado").queue();
                    return;
                }

                double[] desvantagem;
                String[] desvantagemMensagem;
                Integer vida;

                if (event.getOption("combate").getAsBoolean()) {
                    desvantagem = new double[]{personagem.getMaxCabeca() * 0.3, 0, -10};
                    desvantagemMensagem = new String[]{"Desvantagem!", "Desmaiado!", "Morto!"};
                    vida = alteraVida("Cabeça", desvantagem, desvantagemMensagem, personagem.getMaxCabeca(), personagem.getCabeca(), "-", cabecaCombate, personagem, event);
                    personagem.setCabeca(vida);

                    desvantagem = new double[]{personagem.getMaxSanidade() * 0.4, 0, -10};
                    desvantagemMensagem = new String[]{"Desvantagem!", "Perca de Controle!", "Insano!"};
                    vida = alteraVida("Sanidade", desvantagem, desvantagemMensagem, personagem.getMaxSanidade(), personagem.getSanidade(), "-", sanidadeCombate, personagem, event);
                    personagem.setSanidade(vida);
                }else{
                    if (outros.hal()) {
                        desvantagem = new double[]{personagem.getMaxCabeca() * 0.3, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Desmaiado!", "Morto!"};
                        vida = alteraVida("Cabeça", desvantagem, desvantagemMensagem, personagem.getMaxCabeca(), personagem.getCabeca(), "-", cabeca, personagem, event);
                        personagem.setCabeca(vida);

                        desvantagem = new double[]{personagem.getMaxSanidade() * 0.4, 0, -10};
                        desvantagemMensagem = new String[]{"Desvantagem!", "Perca de Controle!", "Insano!"};
                        vida = alteraVida("Sanidade", desvantagem, desvantagemMensagem, personagem.getMaxSanidade(), personagem.getSanidade(), "-", sanidade, personagem, event);
                        personagem.setSanidade(vida);
                    }
                }
                pc.atualizarPersonagem(personagem);

                event.getHook().sendMessage("H.A.L. Utilizado").queue();

                break;
            }

            case("cdhal"):{
                event.deferReply().queue();

                if (!verificaCargo(event, cargos.HAL)){
                    event.getHook().sendMessage("Não possui H.A.L.").queue();
                    return;
                }

                int cargas = (int) event.getOption("cargas").getAsDouble();
                outros.menosCargaHal(cargas);

                break;
            }
        }
    }

    @Override
    public void onGuildReady(@NotNull GuildReadyEvent event) {
        List<CommandData> commandData = new ArrayList<CommandData>();

        commandData.add(Commands.slash("nome", "Cria personagem / Altera o nome")
                .addOptions(new OptionData(OptionType.STRING, "nome", "Nome do personagem", true)));

        commandData.add(Commands.slash("vida", "Mostra sua vida atual")
                .addOptions(new OptionData(OptionType.STRING, "nome", "Nome do personagem, utilize um asterisco (*) para mostrar a vida de todos", false)));

        commandData.add(Commands.slash("alterarvida", "Altera a vida atual da cabeça")
                .addOptions(new OptionData(OptionType.NUMBER, "membro", "Membro afetado", true)
                        .addChoice("Cabeça", 1d)
                        .addChoice("Torso", 2d)
                        .addChoice("Sanidade", 3d)
                        .addChoice("Braço Direito", 4d)
                        .addChoice("Braço Esquerdo", 5d)
                        .addChoice("Perna Direita", 6d)
                        .addChoice("Perna Esquerda", 7d)
                        .addChoice("Tudo", 8d))
                .addOptions(new OptionData(OptionType.STRING, "operacao", "+/-", true)
                        .addChoice("+", "+")
                        .addChoice("-", "-"))
                .addOptions(new OptionData(OptionType.NUMBER, "vida", "Quantidade de vida", true)));

        commandData.add(Commands.slash("reset", "Reseta a vida do personagem"));

        commandData.add(Commands.slash("ordem", "Cria uma ordem de batalha")
                .addOptions(new OptionData(OptionType.STRING, "ordem", "Escreva separando cada personagem por espaço", true)));

        commandData.add(Commands.slash("prox", "Chama o próximo do turno de batalha"));

        commandData.add(Commands.slash("max", "Seta a vida máxima do personagem")
                .addOptions(new OptionData(OptionType.NUMBER, "cabeca", "Vida máxima da cabeça", false))
                .addOptions(new OptionData(OptionType.NUMBER, "torso", "Vida máxima do torso", false))
                .addOptions(new OptionData(OptionType.NUMBER, "sanidade", "Vida máxima da sanidade", false))
                .addOptions(new OptionData(OptionType.NUMBER, "braco_direito", "Vida máxima do braço direito / Todos os membros restantes", false))
                .addOptions(new OptionData(OptionType.NUMBER, "braco_esquerdo", "Vida máxima do braço esquerdo", false))
                .addOptions(new OptionData(OptionType.NUMBER, "perna_direita", "Vida máxima da perna direita", false))
                .addOptions(new OptionData(OptionType.NUMBER, "perna_esquerda", "Vida máxima da perna esquerda", false)));

        commandData.add(Commands.slash("inimigos", "Cria, edita, remove e exibe inimigos")
                .addOptions(new OptionData(OptionType.INTEGER, "operacao", "Operacao", true)
                        .addChoice("criar", 1)
                        .addChoice("remover", 2)
                        .addChoice("alterar", 3)
                        .addChoice("exibir", 4))
                .addOptions(new OptionData(OptionType.STRING, "nome", "Nome do inimigo", true))
                .addOptions(new OptionData(OptionType.NUMBER, "vida", "Quantidade de vida", false))
                .addOptions(new OptionData(OptionType.INTEGER, "vidaoperacao", "+/-", false)
                        .addChoice("+", 1)
                        .addChoice("-", 2))
                .addOptions(new OptionData(OptionType.INTEGER, "membro", "Membro afetado", false)
                        .addChoice("Cabeça", 1)
                        .addChoice("Torso", 2)
                        .addChoice("Sanidade", 3)
                        .addChoice("Braço Direito", 4)
                        .addChoice("Braço Esquerdo", 5)
                        .addChoice("Perna Direita", 6)
                        .addChoice("Perna Esquerda", 7)));

        commandData.add(Commands.slash("criarinimigo", "Cria um inimigo com vida diferente")
                .addOptions(new OptionData(OptionType.STRING, "nome", "Nome do Inimigo", true))
                .addOptions(new OptionData(OptionType.NUMBER, "cabeca", "Vida da Cabeça", true))
                .addOptions(new OptionData(OptionType.NUMBER, "torso", "Vida do Torso", true))
                .addOptions(new OptionData(OptionType.NUMBER, "sanidade", "Vida da Sanidade", true))
                .addOptions(new OptionData(OptionType.NUMBER, "braco_direito", "Vida do Braço Direito", true))
                .addOptions(new OptionData(OptionType.NUMBER, "braco_esquerdo", "Vida do Braço Esquerdo", true))
                .addOptions(new OptionData(OptionType.NUMBER, "perna_direita", "Vida da Perna Direita", true))
                .addOptions(new OptionData(OptionType.NUMBER, "perna_esquerda", "Vida da Perna Esquerda", true)));

        commandData.add(Commands.slash("pew", "Dispara a arma de Viktor"));
        commandData.add(Commands.slash("re", "Recarrega a arma de Viktor"));

        commandData.add(Commands.slash("hal", "Utiliza o H.A.L.")
                .addOptions(new OptionData(OptionType.BOOLEAN, "combate", "Utilizado em combate?", true)));

        commandData.add(Commands.slash("cdhal", "Diminui cargas do H.A.L.")
                .addOptions(new OptionData(OptionType.NUMBER, "cargas", "Cargas", true)));

        event.getGuild().updateCommands().addCommands(commandData).queue();
    }

    @Override
    public void onReady(@NotNull ReadyEvent event) {
        List<CommandData> commandData = new ArrayList<CommandData>();
        event.getJDA().updateCommands().addCommands(commandData).queue();
    }

    private boolean verificaCargo(SlashCommandInteractionEvent event, cargos cargo) {
        return event.getMember().getRoles().stream().anyMatch(role -> role.getId().equals(cargo.getId()));
    }

    private String mensagemVida(Personagem p){
        return p.getNome() + "\n" +
                "Cabeça: " + p.getCabeca() + "/" + p.getMaxCabeca() + "\n" +
                "Torso: " + p.getTorso() + "/" + p.getMaxTorso() + "\n" +
                "Sanidade: " + p.getSanidade() + "/" + p.getMaxSanidade() + "\n" +
                "Braço Direito: " + p.getBracoDireito() + "/" + p.getMaxBracoDireito() + "\n" +
                "Braço Esquerdo: " + p.getBracoEsquerdo() + "/" + p.getMaxBracoEsquerdo() + "\n" +
                "Perna Direita: " + p.getPernaDireita() + "/" + p.getMaxPernaDireita() + "\n" +
                "Perna Esquerda: " + p.getPernaEsquerda() + "/" + p.getMaxPernaEsquerda();
    }

    private Integer alteraVida(String nome,
                               double[] desvantagem,
                               String[] desvantagemMensagem,
                               Integer max,
                               Integer atual,
                               String operacao,
                               Integer vida,
                               Personagem personagem,
                               SlashCommandInteractionEvent event){

        if (personagem == null){
            event.getHook().sendMessage("Utilize /nome antes!").queue();
            return null;
        }


        Double resistencia = personagem.getResistenciaCalculada(max);
        if (resistencia!=null) {
            desvantagem[0] = desvantagem[0] - resistencia;
            desvantagem[1] = desvantagem[1] - resistencia;
            desvantagem[2] = desvantagem[2] - resistencia;
        }

        if(operacao.equals("+")){
            atual=atual+vida;
        }else{
            atual=atual-vida;
        }

        if(atual>max){
            atual = max;
        }

        String mensagem = nome+": " + atual + "/" + max;
        if(!verificaCargo(event, cargos.NAO_PODE_VER_VIDA)){
            event.getHook().sendMessage(mensagem).queue();
        }else{
            event.getHook().sendMessage(nome+": ?/" + max).queue();
            if (!config.get("CANAL_MESTRE").isEmpty()){
                event.getGuild().getTextChannelById(config.get("CANAL_MESTRE")).sendMessage("**"+personagem.getNome()+"** -> "+mensagem).queue();
            }
        }

        if(atual<=desvantagem[2]){
            event.getHook().sendMessage(desvantagemMensagem[2]).queue();
        } else if(atual<=desvantagem[1]) {
            event.getHook().sendMessage(desvantagemMensagem[1]).queue();
        } else if(atual<=desvantagem[0]) {
            event.getHook().sendMessage(desvantagemMensagem[0]).queue();
        }

        return atual;
    }
}
