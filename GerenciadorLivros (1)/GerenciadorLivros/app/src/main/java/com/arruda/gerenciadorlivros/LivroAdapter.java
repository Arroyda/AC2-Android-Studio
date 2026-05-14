/*
 * ============================================================
 *  Projeto : Gerenciador de Livros (AC2 - Mobile)
 *  Arquivo : LivroAdapter.java
 *  Descricao: Adapter do RecyclerView responsavel por
 *             desenhar a lista de livros e tratar os
 *             eventos de clique curto (editar) e clique
 *             longo (excluir).
 *  Autor   : Arruda
 * ============================================================
 */
package com.arruda.gerenciadorlivros;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LivroAdapter extends RecyclerView.Adapter<LivroAdapter.LivroViewHolder> {

    // Interfaces para comunicar eventos com a Activity
    public interface OnItemClickListener {
        void onItemClick(Livro livro);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Livro livro);
    }

    private final List<Livro> listaLivros;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public LivroAdapter(List<Livro> listaLivros) {
        this.listaLivros = listaLivros;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public LivroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_livro, parent, false);
        return new LivroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LivroViewHolder holder, int position) {
        Livro livro = listaLivros.get(position);

        // Adiciona um asterisco no titulo se for favorito
        String tituloFormatado = livro.isFavorito()
                ? "\u2605 " + livro.getTitulo()    // estrela
                : livro.getTitulo();

        holder.txtTitulo.setText(tituloFormatado);
        holder.txtAutor.setText("Autor: " + livro.getAutor());
        holder.txtGenero.setText("Genero: " + livro.getGenero());
        holder.txtAno.setText("Ano: " + livro.getAnoPublicacao());
        holder.txtStatus.setText("Status: " + livro.getStatusLeitura());

        // Clique curto - editar
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(livro);
            }
        });

        // Clique longo - excluir
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(livro);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaLivros.size();
    }

    static class LivroViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtAutor, txtGenero, txtAno, txtStatus;

        LivroViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtItemTitulo);
            txtAutor = itemView.findViewById(R.id.txtItemAutor);
            txtGenero = itemView.findViewById(R.id.txtItemGenero);
            txtAno = itemView.findViewById(R.id.txtItemAno);
            txtStatus = itemView.findViewById(R.id.txtItemStatus);
        }
    }
}
