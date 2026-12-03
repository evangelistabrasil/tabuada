package com.evangelistapsilva.tabuada;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowInsets;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity implements View.OnClickListener {

    private View rootContainer;
    private View cardResultado;
    private Spinner spinnerOperacao;
    private EditText editBase;
    private EditText editLimite;
    private EditText editRespostaIA;
    private Button btnGerar;
    private Button btnLimpar;
    private Button btnOpAdicao;
    private Button btnOpSubtracao;
    private Button btnOpMultiplicacao;
    private Button btnOpDivisao;
    private Button btnLim10;
    private Button btnLim12;
    private Button btnLim20;
    private Button btnResponderIA;
    private Button btnDicaIA;
    private Button btnNovaQuestaoIA;
    private TextView txtTituloResultado;
    private TextView txtResultado;
    private TextView txtDiagnosticoIA;
    private TextView txtPerguntaIA;
    private TextView txtFeedbackIA;

    private final TutorIA tutorIA = new TutorIA();
    private TutorIA.Questao questaoAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ajustarBordas();

        rootContainer = findViewById(R.id.rootContainer);
        cardResultado = findViewById(R.id.cardResultado);
        spinnerOperacao = findViewById(R.id.spinnerOperacao);
        editBase = findViewById(R.id.editBase);
        editLimite = findViewById(R.id.editLimite);
        editRespostaIA = findViewById(R.id.editRespostaIA);
        btnGerar = findViewById(R.id.btnGerar);
        btnLimpar = findViewById(R.id.btnLimpar);
        btnOpAdicao = findViewById(R.id.btnOpAdicao);
        btnOpSubtracao = findViewById(R.id.btnOpSubtracao);
        btnOpMultiplicacao = findViewById(R.id.btnOpMultiplicacao);
        btnOpDivisao = findViewById(R.id.btnOpDivisao);
        btnLim10 = findViewById(R.id.btnLim10);
        btnLim12 = findViewById(R.id.btnLim12);
        btnLim20 = findViewById(R.id.btnLim20);
        btnResponderIA = findViewById(R.id.btnResponderIA);
        btnDicaIA = findViewById(R.id.btnDicaIA);
        btnNovaQuestaoIA = findViewById(R.id.btnNovaQuestaoIA);
        txtTituloResultado = findViewById(R.id.txtTituloResultado);
        txtResultado = findViewById(R.id.txtResultado);
        txtDiagnosticoIA = findViewById(R.id.txtDiagnosticoIA);
        txtPerguntaIA = findViewById(R.id.txtPerguntaIA);
        txtFeedbackIA = findViewById(R.id.txtFeedbackIA);

        configurarSpinner();
        registrarCliques();

        Animation entrada = AnimationUtils.loadAnimation(this, R.anim.fade_slide_in);
        rootContainer.startAnimation(entrada);

        atualizarTabuada(true);
        prepararNovaQuestaoIA();
        txtDiagnosticoIA.setText(tutorIA.gerarDiagnostico());
    }

    // Android 15+ desenha o app por baixo das barras do sistema: afasta o conteúdo delas.
    private void ajustarBordas() {
        getWindow().getDecorView().setBackgroundColor(0xFF0B0F17);
        View conteudo = findViewById(android.R.id.content);
        conteudo.setOnApplyWindowInsetsListener((v, insets) -> {
            int esq, topo, dir, baixo;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets b = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                esq = b.left; topo = b.top; dir = b.right; baixo = b.bottom;
            } else {
                esq = insets.getSystemWindowInsetLeft(); topo = insets.getSystemWindowInsetTop();
                dir = insets.getSystemWindowInsetRight(); baixo = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(esq, topo, dir, baixo);
            return insets;
        });
    }

    private void configurarSpinner() {
        String[] nomes = new String[] {
                TabuadaGerador.getRotuloOperacao(TabuadaGerador.ADICAO),
                TabuadaGerador.getRotuloOperacao(TabuadaGerador.SUBTRACAO),
                TabuadaGerador.getRotuloOperacao(TabuadaGerador.MULTIPLICACAO),
                TabuadaGerador.getRotuloOperacao(TabuadaGerador.DIVISAO)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nomes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOperacao.setAdapter(adapter);
        spinnerOperacao.setSelection(TabuadaGerador.MULTIPLICACAO);
    }

    private void registrarCliques() {
        btnGerar.setOnClickListener(this);
        btnLimpar.setOnClickListener(this);
        btnOpAdicao.setOnClickListener(this);
        btnOpSubtracao.setOnClickListener(this);
        btnOpMultiplicacao.setOnClickListener(this);
        btnOpDivisao.setOnClickListener(this);
        btnLim10.setOnClickListener(this);
        btnLim12.setOnClickListener(this);
        btnLim20.setOnClickListener(this);
        btnResponderIA.setOnClickListener(this);
        btnDicaIA.setOnClickListener(this);
        btnNovaQuestaoIA.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnGerar) {
            atualizarTabuada(true);
        } else if (id == R.id.btnLimpar) {
            editBase.setText("");
            editLimite.setText("10");
            txtTituloResultado.setText("Resultado");
            txtResultado.setText("");
            editBase.requestFocus();
        } else if (id == R.id.btnOpAdicao) {
            spinnerOperacao.setSelection(TabuadaGerador.ADICAO);
            atualizarTabuada(true);
            prepararNovaQuestaoIA();
        } else if (id == R.id.btnOpSubtracao) {
            spinnerOperacao.setSelection(TabuadaGerador.SUBTRACAO);
            atualizarTabuada(true);
            prepararNovaQuestaoIA();
        } else if (id == R.id.btnOpMultiplicacao) {
            spinnerOperacao.setSelection(TabuadaGerador.MULTIPLICACAO);
            atualizarTabuada(true);
            prepararNovaQuestaoIA();
        } else if (id == R.id.btnOpDivisao) {
            spinnerOperacao.setSelection(TabuadaGerador.DIVISAO);
            atualizarTabuada(true);
            prepararNovaQuestaoIA();
        } else if (id == R.id.btnLim10) {
            editLimite.setText("10");
            atualizarTabuada(true);
        } else if (id == R.id.btnLim12) {
            editLimite.setText("12");
            atualizarTabuada(true);
        } else if (id == R.id.btnLim20) {
            editLimite.setText("20");
            atualizarTabuada(true);
        } else if (id == R.id.btnResponderIA) {
            responderQuestaoIA();
        } else if (id == R.id.btnDicaIA) {
            if (questaoAtual != null) {
                txtFeedbackIA.setText(tutorIA.gerarDica(questaoAtual));
            }
        } else if (id == R.id.btnNovaQuestaoIA) {
            prepararNovaQuestaoIA();
            txtFeedbackIA.setText("");
        }
    }

    private int obterBaseSegura() {
        String texto = editBase.getText().toString().trim();
        if (TextUtils.isEmpty(texto)) {
            return 7;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 7;
        }
    }

    private int obterLimiteSeguro() {
        String texto = editLimite.getText().toString().trim();
        if (TextUtils.isEmpty(texto)) {
            return 10;
        }
        try {
            int val = Integer.parseInt(texto);
            return (val <= 0 || val > 100) ? 10 : val;
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    private void prepararNovaQuestaoIA() {
        int base = obterBaseSegura();
        int limite = obterLimiteSeguro();
        int operacao = spinnerOperacao.getSelectedItemPosition();
        questaoAtual = tutorIA.gerarQuestao(base, limite, operacao);
        txtPerguntaIA.setText(questaoAtual.enunciado);
        editRespostaIA.setText("");
    }

    private void responderQuestaoIA() {
        if (questaoAtual == null) {
            prepararNovaQuestaoIA();
            return;
        }
        String respTexto = editRespostaIA.getText().toString().trim();
        if (TextUtils.isEmpty(respTexto)) {
            Toast.makeText(this, "Digite um número para responder.", Toast.LENGTH_SHORT).show();
            return;
        }

        int resposta;
        try {
            resposta = Integer.parseInt(respTexto);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Digite um número inteiro válido.", Toast.LENGTH_SHORT).show();
            return;
        }

        String msg = tutorIA.registrarResposta(questaoAtual, resposta);
        txtFeedbackIA.setText(msg);
        txtDiagnosticoIA.setText(tutorIA.gerarDiagnostico());
        prepararNovaQuestaoIA();
    }

    private void atualizarTabuada(boolean animar) {
        String baseTexto = editBase.getText().toString().trim();
        String limiteTexto = editLimite.getText().toString().trim();

        if (TextUtils.isEmpty(baseTexto)) {
            Toast.makeText(this, "Informe um número base.", Toast.LENGTH_SHORT).show();
            return;
        }

        int base;
        int limite = 10;

        try {
            base = Integer.parseInt(baseTexto);
            if (!TextUtils.isEmpty(limiteTexto)) {
                limite = Integer.parseInt(limiteTexto);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Digite apenas números inteiros válidos.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (limite <= 0 || limite > 100) {
            Toast.makeText(this, "Escolha um limite entre 1 e 100.", Toast.LENGTH_SHORT).show();
            return;
        }

        int operacao = spinnerOperacao.getSelectedItemPosition();
        List<String> linhas = TabuadaGerador.gerarLinhas(base, limite, operacao);

        txtTituloResultado.setText("Tabuada do " + base + " - " + TabuadaGerador.getRotuloOperacao(operacao));
        txtResultado.setText(TextUtils.join("\n", linhas));

        if (animar) {
            Animation pop = AnimationUtils.loadAnimation(this, R.anim.result_pop);
            cardResultado.startAnimation(pop);
        }
    }
}
