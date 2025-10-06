package com.example.organizakids;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizakids.data.Child;

import java.util.List;

public class ChildrenAdapter extends RecyclerView.Adapter<ChildrenAdapter.VH> {

    /** Callbacks para ações do item */
    public interface OnChildActions {
        void onClick(@NonNull Child child);
        void onEdit(@NonNull Child child);
        void onDelete(@NonNull Child child);
    }

    private final List<Child> data;
    private final OnChildActions callbacks;

    public ChildrenAdapter(@NonNull List<Child> data, @NonNull OnChildActions callbacks) {
        this.data = data;
        this.callbacks = callbacks;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_child, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Child c = data.get(position);

        // Campos do seu modelo (português)
        h.tvName.setText(safe(c.nome));
        h.tvAge.setText(c.idade + " anos");

        if (c.avatarUri != null && !c.avatarUri.isEmpty()) {
            h.img.setImageURI(Uri.parse(c.avatarUri));
        } else {
            h.img.setImageResource(R.drawable.ic_child_default);
        }

        // Clique simples
        h.itemView.setOnClickListener(v -> {
            if (callbacks != null) callbacks.onClick(c);
        });

        // Clique longo -> Popup com Editar/Excluir
        h.itemView.setOnLongClickListener(v -> {
            PopupMenu pm = new PopupMenu(v.getContext(), v);
            pm.getMenu().add(0, 1, 0, "Editar");
            pm.getMenu().add(0, 2, 1, "Excluir");
            pm.setOnMenuItemClickListener((MenuItem item) -> {
                if (callbacks == null) return false;
                int id = item.getItemId();
                if (id == 1) {
                    callbacks.onEdit(c);
                    return true;
                } else if (id == 2) {
                    callbacks.onDelete(c);
                    return true;
                }
                return false;
            });
            pm.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView tvName, tvAge;

        VH(@NonNull View v) {
            super(v);
            img    = v.findViewById(R.id.imgChild);
            tvName = v.findViewById(R.id.tvChildName);
            tvAge  = v.findViewById(R.id.tvChildAge);
        }
    }

    private static String safe(String s) { return s == null ? "" : s; }
}