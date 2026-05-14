/*
 * ============================================================
 *  Projeto : Gerenciador de Livros (AC2 - Mobile)
 *  Arquivo : MainActivity.java
 *  Descricao: Activity principal do aplicativo. Implementa
 *             o CRUD completo de livros utilizando o
 *             Firebase Firestore, alem de filtro por
 *             genero, contador total e dialog de
 *             confirmacao para exclusao.
 *  Autor   : Arruda
 * ============================================================
 */
package com.arruda.gerenciadorlivros;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Componentes da interface
    private EditText edtTitulo, edtAutor, edtAno;
    private Spinner spnGenero, spnStatus, spnFiltroGenero;
    private CheckBox chkFavorito;
    private Button btnSalvar, btnCancelar;
    private TextView txtTotal;
    private RecyclerView recyclerLivros;

    // Firestore + adapter
    private FirebaseFirestore db;
    private LivroAdapter adapter;
    private final List<Livro> listaLivros = new ArrayList<>();  // lista completa (vinda do Firebase)
    private final List<Livro> listaFiltrada = new ArrayList<>(); // lista exibida no recycler

    // Controle de edicao
    private Livro livroEditando = null;

    // Filtro atualmente selecionado
    private String filtroGeneroAtual = "Todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inicializa Firestore
        db = FirebaseFirestore.getInstance();

        // 2. Mapeia componentes
        inicializarComponentes();

        // 3. Configura o RecyclerView (precisa estar pronto antes do listener do filtro)
        configurarRecycler();

        // 4. Configura os Spinners com os arrays de strings.xml
        configurarSpinners();

        // 5. Configura listeners dos botoes
        btnSalvar.setOnClickListener(v -> salvarOuAtualizar());
        btnCancelar.setOnClickListener(v -> limparCampos());

        // 6. Carrega os livros ja cadastrados no Firebase
        carregarLivros();
    }

    // ============================================================
    //  Inicializacao da UI
    // ============================================================
    private void inicializarComponentes() {
        edtTitulo = findViewById(R.id.edtTitulo);
        edtAutor = findViewById(R.id.edtAutor);
        edtAno = findViewById(R.id.edtAno);
        spnGenero = findViewById(R.id.spnGenero);
        spnStatus = findViewById(R.id.spnStatus);
        spnFiltroGenero = findViewById(R.id.spnFiltroGenero);
        chkFavorito = findViewById(R.id.chkFavorito);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnCancelar = findViewById(R.id.btnCancelar);
        txtTotal = findViewById(R.id.txtTotal);
        recyclerLivros = findViewById(R.id.recyclerLivros);
    }

    private void configurarSpinners() {
        // Spinner de genero no cadastro
        ArrayAdapter<CharSequence> adapterGenero = ArrayAdapter.createFromResource(
                this, R.array.generos, android.R.layout.simple_spinner_item);
        adapterGenero.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGenero.setAdapter(adapterGenero);

        // Spinner de status de leitura
        ArrayAdapter<CharSequence> adapterStatus = ArrayAdapter.createFromResource(
                this, R.array.status_leitura, android.R.layout.simple_spinner_item);
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(adapterStatus);

        // Spinner de filtro - inclui a opcao "Todos"
        ArrayAdapter<CharSequence> adapterFiltro = ArrayAdapter.createFromResource(
                this, R.array.generos_filtro, android.R.layout.simple_spinner_item);
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFiltroGenero.setAdapter(adapterFiltro);

        spnFiltroGenero.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtroGeneroAtual = parent.getItemAtPosition(position).toString();
                aplicarFiltro();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void configurarRecycler() {
        recyclerLivros.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LivroAdapter(listaFiltrada);
        recyclerLivros.setAdapter(adapter);

        // Clique curto = editar
        adapter.setOnItemClickListener(livro -> {
            livroEditando = livro;
            edtTitulo.setText(livro.getTitulo());
            edtAutor.setText(livro.getAutor());
            edtAno.setText(String.valueOf(livro.getAnoPublicacao()));
            chkFavorito.setChecked(livro.isFavorito());
            selecionarSpinner(spnGenero, livro.getGenero());
            selecionarSpinner(spnStatus, livro.getStatusLeitura());
            btnSalvar.setText("Atualizar Livro");
            btnCancelar.setVisibility(View.VISIBLE);
        });

        // Clique longo = excluir (com dialog de confirmacao - extra)
        adapter.setOnItemLongClickListener(this::confirmarExclusao);
    }

    // ============================================================
    //  CRUD - Cadastro / Atualizacao
    // ============================================================
    private void salvarOuAtualizar() {
        // Coleta os dados dos campos
        String titulo = edtTitulo.getText().toString().trim();
        String autor = edtAutor.getText().toString().trim();
        String anoStr = edtAno.getText().toString().trim();
        String genero = spnGenero.getSelectedItem().toString();
        String status = spnStatus.getSelectedItem().toString();
        boolean favorito = chkFavorito.isChecked();

        // ===== Validacoes obrigatorias =====
        if (titulo.isEmpty()) {
            edtTitulo.setError("O titulo nao pode estar vazio");
            edtTitulo.requestFocus();
            return;
        }
        if (autor.isEmpty()) {
            edtAutor.setError("O autor nao pode estar vazio");
            edtAutor.requestFocus();
            return;
        }
        if (anoStr.isEmpty()) {
            edtAno.setError("O ano de publicacao nao pode estar vazio");
            edtAno.requestFocus();
            return;
        }
        if (genero.equals("Selecione...")) {
            Toast.makeText(this, "Selecione um genero valido", Toast.LENGTH_SHORT).show();
            return;
        }
        if (status.equals("Selecione...")) {
            Toast.makeText(this, "Selecione um status de leitura valido", Toast.LENGTH_SHORT).show();
            return;
        }

        int ano;
        try {
            ano = Integer.parseInt(anoStr);
        } catch (NumberFormatException e) {
            edtAno.setError("Digite um ano valido");
            edtAno.requestFocus();
            return;
        }

        // ===== Decide entre CREATE e UPDATE =====
        if (livroEditando == null) {
            // CREATE - novo livro
            Livro livro = new Livro(null, titulo, autor, genero, ano, status, favorito);
            db.collection("livros")
                    .add(livro)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(this, "Livro cadastrado!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarLivros();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Erro ao cadastrar: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        } else {
            // UPDATE - livro existente
            livroEditando.setTitulo(titulo);
            livroEditando.setAutor(autor);
            livroEditando.setGenero(genero);
            livroEditando.setAnoPublicacao(ano);
            livroEditando.setStatusLeitura(status);
            livroEditando.setFavorito(favorito);

            db.collection("livros")
                    .document(livroEditando.getId())
                    .set(livroEditando)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Livro atualizado!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarLivros();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Erro ao atualizar: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show());
        }
    }

    // ============================================================
    //  CRUD - Listagem
    // ============================================================
    private void carregarLivros() {
        db.collection("livros")
                .get()
                .addOnSuccessListener((QuerySnapshot query) -> {
                    listaLivros.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Livro livro = doc.toObject(Livro.class);
                        livro.setId(doc.getId());
                        listaLivros.add(livro);
                    }
                    aplicarFiltro(); // ja atualiza recycler + contador
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao carregar livros: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    // ============================================================
    //  CRUD - Exclusao (com dialog de confirmacao)
    // ============================================================
    private void confirmarExclusao(Livro livro) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir livro")
                .setMessage("Deseja realmente excluir \"" + livro.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirLivro(livro))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirLivro(Livro livro) {
        db.collection("livros")
                .document(livro.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Livro excluido!", Toast.LENGTH_SHORT).show();
                    // Se o livro excluido estava em edicao, limpa os campos
                    if (livroEditando != null && livroEditando.getId().equals(livro.getId())) {
                        limparCampos();
                    }
                    carregarLivros();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao excluir: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    // ============================================================
    //  Filtro por genero + contador (extra)
    // ============================================================
    private void aplicarFiltro() {
        listaFiltrada.clear();
        if (filtroGeneroAtual.equals("Todos")) {
            listaFiltrada.addAll(listaLivros);
        } else {
            for (Livro l : listaLivros) {
                if (l.getGenero().equalsIgnoreCase(filtroGeneroAtual)) {
                    listaFiltrada.add(l);
                }
            }
        }
        adapter.notifyDataSetChanged();
        atualizarContador();
    }

    private void atualizarContador() {
        // Extra: exibe a quantidade total de livros cadastrados (e filtrados)
        int total = listaLivros.size();
        int exibidos = listaFiltrada.size();
        if (filtroGeneroAtual.equals("Todos")) {
            txtTotal.setText("Total de livros cadastrados: " + total);
        } else {
            txtTotal.setText("Exibindo " + exibidos + " de " + total + " livro(s)");
        }
    }

    // ============================================================
    //  Utilitarios
    // ============================================================
    private void limparCampos() {
        livroEditando = null;
        edtTitulo.setText("");
        edtAutor.setText("");
        edtAno.setText("");
        spnGenero.setSelection(0);
        spnStatus.setSelection(0);
        chkFavorito.setChecked(false);
        btnSalvar.setText("Salvar Livro");
        btnCancelar.setVisibility(View.GONE);
        edtTitulo.requestFocus();
    }

    private void selecionarSpinner(Spinner spinner, String valor) {
        ArrayAdapter<?> adp = (ArrayAdapter<?>) spinner.getAdapter();
        if (adp == null) return;
        for (int i = 0; i < adp.getCount(); i++) {
            Object item = adp.getItem(i);
            if (item != null && item.toString().equalsIgnoreCase(valor)) {
                spinner.setSelection(i);
                return;
            }
        }
    }
}
