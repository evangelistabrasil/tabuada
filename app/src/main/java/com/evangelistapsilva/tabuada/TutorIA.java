package com.evangelistapsilva.tabuada;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TutorIA {

    public static class Questao {
        public final int base;
        public final int multiplicador;
        public final int operacao;
        public final String enunciado;
        public final int respostaCorreta;

        public Questao(int base, int multiplicador, int operacao, String enunciado, int respostaCorreta) {
            this.base = base;
            this.multiplicador = multiplicador;
            this.operacao = operacao;
            this.enunciado = enunciado;
            this.respostaCorreta = respostaCorreta;
        }
    }

    private final Random random = new Random();
    private final Map<String, Integer> pesosErro = new HashMap<>();
    private final Map<String, Integer> errosPorBase = new HashMap<>();
    private int acertos = 0;
    private int totalRespondidas = 0;

    private String chaveItem(int base, int i, int operacao) {
        return operacao + ":" + base + ":" + i;
    }

    public Questao gerarQuestao(int basePreferida, int limite, int operacao) {
        int limiteSeguro = (limite < 2) ? 10 : Math.min(limite, 20);
        int baseEscolhida = basePreferida;
        int iEscolhido = 1 + random.nextInt(limiteSeguro);

        if (!pesosErro.isEmpty() && random.nextInt(100) < 65) {
            String melhorChave = null;
            int maiorPeso = 0;
            for (Map.Entry<String, Integer> entry : pesosErro.entrySet()) {
                if (entry.getValue() > maiorPeso) {
                    maiorPeso = entry.getValue();
                    melhorChave = entry.getKey();
                }
            }
            if (melhorChave != null) {
                String[] partes = melhorChave.split(":");
                if (partes.length == 3) {
                    try {
                        int opSalva = Integer.parseInt(partes[0]);
                        int baseSalva = Integer.parseInt(partes[1]);
                        int iSalvo = Integer.parseInt(partes[2]);
                        if (opSalva == operacao && iSalvo >= 1 && iSalvo <= limiteSeguro) {
                            baseEscolhida = baseSalva;
                            iEscolhido = iSalvo;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return montarQuestao(baseEscolhida, iEscolhido, operacao);
    }

    private Questao montarQuestao(int base, int i, int operacao) {
        if (operacao == TabuadaGerador.ADICAO) {
            return new Questao(base, i, operacao, base + " + " + i + " = ?", base + i);
        } else if (operacao == TabuadaGerador.SUBTRACAO) {
            int minuendo = base + i - 1;
            return new Questao(base, i, operacao, minuendo + " - " + base + " = ?", minuendo - base);
        } else if (operacao == TabuadaGerador.DIVISAO) {
            if (base == 0) {
                return new Questao(0, i, operacao, "0 / " + i + " = ?", 0);
            }
            int dividendo = base * i;
            return new Questao(base, i, operacao, dividendo + " / " + base + " = ?", i);
        } else {
            return new Questao(base, i, TabuadaGerador.MULTIPLICACAO, base + " x " + i + " = ?", base * i);
        }
    }

    public String registrarResposta(Questao q, int respostaUsuario) {
        totalRespondidas++;
        String chave = chaveItem(q.base, q.multiplicador, q.operacao);
        String chaveBase = q.operacao + ":" + q.base;

        if (respostaUsuario == q.respostaCorreta) {
            acertos++;
            int pesoAtual = pesosErro.containsKey(chave) ? pesosErro.get(chave) : 0;
            if (pesoAtual > 0) {
                pesosErro.put(chave, Math.max(0, pesoAtual - 1));
            }
            return "Acertou! " + q.enunciado.replace("?", String.valueOf(q.respostaCorreta));
        } else {
            int pesoAtual = pesosErro.containsKey(chave) ? pesosErro.get(chave) : 0;
            pesosErro.put(chave, pesoAtual + 2);

            int erroBase = errosPorBase.containsKey(chaveBase) ? errosPorBase.get(chaveBase) : 0;
            errosPorBase.put(chaveBase, erroBase + 1);

            return "Quase! Resposta: " + q.respostaCorreta + ". " + gerarDica(q);
        }
    }

    public String gerarDica(Questao q) {
        if (q.operacao == TabuadaGerador.MULTIPLICACAO) {
            if (q.multiplicador > 5) {
                int metade = q.multiplicador / 2;
                int resto = q.multiplicador - metade;
                return "Dica IA: " + q.base + "x" + q.multiplicador + " = (" + q.base + "x" + metade + ") + (" + q.base + "x" + resto + ") = " + (q.base * metade) + " + " + (q.base * resto) + ".";
            }
            return "Dica IA: some " + q.base + " repetido " + q.multiplicador + " vezes.";
        } else if (q.operacao == TabuadaGerador.DIVISAO) {
            if (q.base == 0) {
                return "Dica IA: zero dividido por qualquer número diferente de zero é 0.";
            }
            return "Dica IA: qual número vezes " + q.base + " dá " + (q.base * q.multiplicador) + "?";
        } else if (q.operacao == TabuadaGerador.SUBTRACAO) {
            return "Dica IA: quanto falta para sair de " + q.base + " e chegar em " + (q.base + q.multiplicador - 1) + "?";
        } else {
            return "Dica IA: complete até a dezena mais próxima e some o restante.";
        }
    }

    public String gerarDiagnostico() {
        if (totalRespondidas == 0) {
            return "IA Pronta: responda no quiz para eu mapear seus pontos fortes e onde você erra mais.";
        }

        int taxa = (acertos * 100) / totalRespondidas;
        String piorBase = null;
        int maiorErroBase = 0;

        for (Map.Entry<String, Integer> entry : errosPorBase.entrySet()) {
            if (entry.getValue() > maiorErroBase) {
                maiorErroBase = entry.getValue();
                piorBase = entry.getKey();
            }
        }

        String resumo = "Placar: " + acertos + "/" + totalRespondidas + " (" + taxa + "%). ";
        if (piorBase != null) {
            String[] p = piorBase.split(":");
            if (p.length == 2) {
                resumo += "Foco recomendado: base " + p[1] + " (" + maiorErroBase + " erro(s)).";
                return resumo;
            }
        }
        resumo += "Ritmo consistente até agora!";
        return resumo;
    }
}
