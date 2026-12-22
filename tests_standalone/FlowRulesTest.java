import br.com.requeue.pvp.FlowRules;
import br.com.requeue.pvp.FlowRules.*;
import java.util.*;

public final class FlowRulesTest {
    static int tests=0;
    static Line line(String s,int x,int y){return new Line(s,x-100,y-12,x+100,y+12);}
    static Screen f(Line... a){return new Screen(Arrays.asList(a));}
    static Decision inspect(Screen s,boolean between,boolean first,String selected,boolean afterReward){
        return FlowRules.decide(s,between,true,first,selected,afterReward);
    }
    static void check(boolean ok,String name){
        if(!ok)throw new AssertionError(name);
        System.out.println("OK "+name);tests++;
    }
    public static void main(String[] args){
        tests=0;
        Screen leagues=f(line("Escolha a sua liga",500,100),line("Ultra-liga Mega edição",500,260),
            line("PC máximo por Pokémon: 2500",500,310),
            line("Copa Festiva",500,470),line("Edição da Grande Liga",500,494),
            line("PC máximo por Pokémon: 1500",500,550));
        Decision list=inspect(leagues,true,true,"",false);
        check(list.kind==Kind.LEAGUE&&list.leagues.size()==2&&list.target.n.contains("ultra"),"primeira liga dinamica");
        Decision choose=inspect(leagues,true,false,"Copa Festiva Edição da Grande Liga",false);
        check(choose.kind==Kind.LEAGUE&&choose.target.n.contains("copa"),"liga escolhida pelo nome");
        check(inspect(leagues,true,false,"Liga Mestra",false).kind==Kind.CHOICE,"liga ausente nao substituida");
        check(inspect(leagues,false,true,"",false).kind==Kind.NONE,"sem seleção fora do fluxo");
        check(inspect(f(line("ÓTIMA TENTATIVA!",500,200),line("OK",500,815)),false,true,"",false).kind==Kind.RESULT,"derrota com botao");
        check(inspect(f(line("VOCÊ VENCEU!",500,200)),false,true,"",false).kind==Kind.RESULT_MARK,"vitória com ícone não adivinha");
        check(inspect(f(line("Batalhas disputadas: 2/5",500,200),line("Próxima batalha",500,420)),true,true,"",false).kind==Kind.NEXT,"prox partida");
        check(inspect(f(line("Escolha a sua equipe",500,120),line("USAR ESTA EQUIPE",500,700)),true,true,"",false).kind==Kind.TEAM,"equipe padrão");
        check(inspect(f(line("Escolha a sua equipe",500,120),line("USAR ESTA EQUIPE",500,700)),false,true,"",false).kind==Kind.NONE,"grupo isolado sem fluxo");
        Screen rewards=f(line("Batalhas disputadas: 5/5",500,160),line("Resgatar",300,420),line("Resgatar",700,420),line("Resgatar recompensas de ranque!",500,700));
        check(inspect(rewards,true,true,"",false).target.n.equals("resgatar"),"coletar premios individuais antes do premio de ranque");
        check(inspect(f(line("Batalhas disputadas: 5/5",500,160),line("Resgatar",300,420)),true,true,"",false).kind==Kind.REWARD,"resgate individual");
        check(inspect(f(line("Recompensas recebidas",500,200),line("OK",500,700)),true,true,"",true).kind==Kind.REWARD,"confirmar após recompensa");
        check(inspect(f(line("OK",500,700)),true,true,"",false).kind==Kind.NONE,"OK sem contexto ignorado");
        check(inspect(f(line("Encontro",500,250),line("OK",500,700)),true,true,"",true).kind==Kind.BLOCKED,"encontro manual");
        Screen basic=f(line("Liga de Batalha GO",500,60),line("Recompensas básicas",500,250),
                    line("Batalhar",500,420),line("Recompensas premium",500,530),line("Batalhar",500,700));
        Decision newSet=inspect(basic,true,true,"",false);
        check(newSet.kind==Kind.BASIC&&newSet.target.y()==420,"sem escolher premium");
        check(inspect(f(line("Você atingiu o número máximo de batalhas por hoje",500,350)),true,true,"",false).kind==Kind.BLOCKED,"limite diário");
        check(inspect(f(line("Confirmar compra",500,200),line("OK",500,700)),true,true,"",true).kind==Kind.BLOCKED,"compra nunca confirmada");
        check(inspect(f(line("Quer se render e sair?",500,350),line("OK",500,700)),true,true,"",true).kind==Kind.BLOCKED,"rendição nunca confirmada");
        check(inspect(f(line("Buscando oponente",500,200),line("Cancelar",500,700)),true,true,"",false).kind==Kind.NONE,"não toca na busca");
        System.out.println(tests+" testes aprovados");
    }
}

