package com.evangelistapsilva.tabuada;

import java.util.ArrayList;
import java.util.List;

public class TabuadaGerador {

    public static final int ADICAO = 0;
    public static final int SUBTRACAO = 1;
    public static final int MULTIPLICACAO = 2;
    public static final int DIVISAO = 3;

    public static String getRotuloOperacao(int operacao) {
        if (operacao == ADICAO) {
            return "Adição (+)";
        } else if (operacao == SUBTRACAO) {
            return "Subtração (-)";
        } else if (operacao == MULTIPLICACAO) {
            return "Multiplicação (x)";
        } else if (operacao == DIVISAO) {
            return "Divisão (/)";
        }
        return "Multiplicação (x)";
    }

    public static List<String> gerarLinhas(int base, int limite, int operacao) {
        List<String> linhas = new ArrayList<>();

        if (limite < 1) {
            limite = 10;
        }

        for (int i = 1; i <= limite; i++) {
            if (operacao == ADICAO) {
                linhas.add(base + " + " + i + " = " + (base + i));
            } else if (operacao == SUBTRACAO) {
                int minuendo = base + i - 1;
                linhas.add(minuendo + " - " + base + " = " + (minuendo - base));
            } else if (operacao == MULTIPLICACAO) {
                linhas.add(base + " x " + i + " = " + (base * i));
            } else if (operacao == DIVISAO) {
                if (base == 0) {
                    linhas.add("0 / " + i + " = 0");
                } else {
                    int dividendo = base * i;
                    linhas.add(dividendo + " / " + base + " = " + i);
                }
            }
        }

        return linhas;
    }
}
