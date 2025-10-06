package com.example.organizakids;

import android.content.Context;
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RewardCreateDialog {

    public interface OnCreate {
        void onCreate(String title, String desc, int cost);
    }

    public static void show(Context ctx, OnCreate cb) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * ctx.getResources().getDisplayMetrics().density);
        root.setPadding(p, p, p, 0);

        TextInputLayout tilT = new TextInputLayout(ctx);
        TextInputEditText etT = new TextInputEditText(ctx);
        etT.setHint("Título"); tilT.addView(etT);

        TextInputLayout tilD = new TextInputLayout(ctx);
        TextInputEditText etD = new TextInputEditText(ctx);
        etD.setHint("Descrição"); tilD.addView(etD);

        TextInputLayout tilC = new TextInputLayout(ctx);
        TextInputEditText etC = new TextInputEditText(ctx);
        etC.setHint("Custo (pontos)");
        etC.setInputType(InputType.TYPE_CLASS_NUMBER);
        tilC.addView(etC);

        root.addView(tilT); root.addView(tilD); root.addView(tilC);

        new MaterialAlertDialogBuilder(ctx)
                .setTitle("Nova recompensa")
                .setView(root)
                .setPositiveButton("Salvar", (d, w) -> {
                    String t = etT.getText()==null?"":etT.getText().toString().trim();
                    String ds = etD.getText()==null?"":etD.getText().toString().trim();
                    String cs = etC.getText()==null?"":etC.getText().toString().trim();
                    int cost = 0; try { cost = Integer.parseInt(cs); } catch (Exception ignored){}
                    if (t.isEmpty() || cost<=0) {
                        Toast.makeText(ctx, "Preencha título e custo válido", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    cb.onCreate(t, ds, cost);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
