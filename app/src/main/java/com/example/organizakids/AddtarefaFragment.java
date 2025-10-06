package com.example.organizakids;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Child;
import com.example.organizakids.data.Task;
import com.example.organizakids.notifications.ReminderScheduler;
import com.example.organizakids.session.SessionManager;

import java.text.SimpleDateFormat;
import java.util.*;

public class AddtarefaFragment extends Fragment {

    private EditText etTitulo, etDescricao, etPontos;
    private Spinner spRecorrencia, spDiaSemana;
    private LinearLayout containerSemanal, containerDatas;
    private Button btnAdicionarData, btnHorario, btnSalvar;
    private TextView tvDatasSelecionadas, tvHorario;

    private Integer selectedHour = null, selectedMinute = null;
    private final List<Long> specificDates = new ArrayList<>();

    // Filho alvo da tarefa
    private long selectedChildId = 0L;
    private boolean isParent = false;

    public AddtarefaFragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_addtarefa, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        etTitulo = v.findViewById(R.id.etTitulo);
        etDescricao = v.findViewById(R.id.etDescricao);
        etPontos = v.findViewById(R.id.etPontos);

        spRecorrencia = v.findViewById(R.id.spRecorrencia);
        spDiaSemana  = v.findViewById(R.id.spDiaSemana);

        containerSemanal = v.findViewById(R.id.containerSemanal);
        containerDatas   = v.findViewById(R.id.containerDatas);

        btnAdicionarData = v.findViewById(R.id.btnAdicionarData);
        tvDatasSelecionadas = v.findViewById(R.id.tvDatasSelecionadas);

        btnHorario = v.findViewById(R.id.btnHorario);
        tvHorario  = v.findViewById(R.id.tvHorario);

        btnSalvar = v.findViewById(R.id.btnSalvar);

        // Define papel e childId (se for filho)
        SessionManager sm = new SessionManager(requireContext());
        isParent = "PARENT".equals(sm.getRole());
        if (!isParent) {
            selectedChildId = sm.getChildId(); // filho logado
        }

        ArrayAdapter<String> recAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Diária", "Semanal", "Datas específicas"}
        );
        spRecorrencia.setAdapter(recAdapter);

        ArrayAdapter<String> dowAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"}
        );
        spDiaSemana.setAdapter(dowAdapter);

        spRecorrencia.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                containerSemanal.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
                containerDatas.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAdicionarData.setOnClickListener(v1 -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        Calendar sel = Calendar.getInstance();
                        sel.set(Calendar.YEAR, year);
                        sel.set(Calendar.MONTH, month);
                        sel.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        sel.set(Calendar.HOUR_OF_DAY, 0);
                        sel.set(Calendar.MINUTE, 0);
                        sel.set(Calendar.SECOND, 0);
                        sel.set(Calendar.MILLISECOND, 0);
                        long midnight = sel.getTimeInMillis();

                        if (!specificDates.contains(midnight)) {
                            specificDates.add(midnight);
                            updateDatesPreview();
                        } else {
                            Toast.makeText(requireContext(), "Data já adicionada.", Toast.LENGTH_SHORT).show();
                        }
                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        btnHorario.setOnClickListener(v12 -> {
            Calendar now = Calendar.getInstance();
            int h = selectedHour != null ? selectedHour : now.get(Calendar.HOUR_OF_DAY);
            int m = selectedMinute != null ? selectedMinute : now.get(Calendar.MINUTE);

            new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> {
                        selectedHour = hourOfDay;
                        selectedMinute = minute;
                        tvHorario.setText(String.format(Locale.getDefault(), "Horário: %02d:%02d", hourOfDay, minute));
                    }, h, m, true
            ).show();
        });

        btnSalvar.setOnClickListener(v13 -> {
            // Se for pai e não escolheu filho ainda, peça para selecionar antes de salvar.
            if (isParent && selectedChildId <= 0) {
                pedirSelecaoDeFilho(this::saveTask);
            } else {
                saveTask();
            }
        });
    }

    /** Exibe um AlertDialog para o responsável escolher para qual filho criar a tarefa */
    private void pedirSelecaoDeFilho(@NonNull Runnable onSelected) {
        new Thread(() -> {
            List<Child> children = AppDatabase.getInstance(requireContext())
                    .childDao().getAll();

            requireActivity().runOnUiThread(() -> {
                if (children == null || children.isEmpty()) {
                    Toast.makeText(requireContext(),
                            "Cadastre uma criança antes de criar tarefas.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                String[] nomes = new String[children.size()];
                for (int i = 0; i < children.size(); i++) {
                    nomes[i] = (children.get(i).nome == null ? ("Criança " + children.get(i).id) : children.get(i).nome);
                }

                new AlertDialog.Builder(requireContext())
                        .setTitle("Selecionar criança")
                        .setItems(nomes, (dialog, which) -> {
                            selectedChildId = children.get(which).id;
                            onSelected.run();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            });
        }).start();
    }

    private void updateDatesPreview() {
        if (specificDates.isEmpty()) {
            tvDatasSelecionadas.setText("Nenhuma data adicionada");
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < specificDates.size(); i++) {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(specificDates.get(i));
            sb.append(sdf.format(c.getTime()));
            if (i < specificDates.size() - 1) sb.append(", ");
        }
        tvDatasSelecionadas.setText(sb.toString());
    }

    private void saveTask() {
        String titulo = etTitulo.getText() == null ? "" : etTitulo.getText().toString().trim();
        String desc   = etDescricao.getText() == null ? "" : etDescricao.getText().toString().trim();
        String pontosStr = etPontos.getText() == null ? "" : etPontos.getText().toString().trim();

        if (TextUtils.isEmpty(titulo)) {
            etTitulo.setError("Informe o título");
            return;
        }
        if (selectedHour == null || selectedMinute == null) {
            Toast.makeText(requireContext(), "Escolha o horário do lembrete.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isParent && selectedChildId <= 0) {
            Toast.makeText(requireContext(), "Selecione uma criança.", Toast.LENGTH_SHORT).show();
            return;
        }

        int pontos = 0;
        try { pontos = Integer.parseInt(pontosStr); } catch (Exception ignored) {}

        int recPos = spRecorrencia.getSelectedItemPosition();

        Task task = new Task();
        task.childId = selectedChildId; // 🔴 IMPORTANTE: vincula a tarefa ao filho
        task.title = titulo;
        task.description = desc;
        task.points = pontos;
        task.hour = selectedHour;
        task.minute = selectedMinute;

        switch (recPos) {
            case 0: // Diária
                task.recurrenceType = "DAILY";
                task.weeklyDayOfWeek = null;
                task.specificDatesMillisCsv = null;
                break;

            case 1: // Semanal
                task.recurrenceType = "WEEKLY";
                int idx = spDiaSemana.getSelectedItemPosition(); // 0..6
                int calendarDow = java.util.Calendar.SUNDAY + idx;
                task.weeklyDayOfWeek = calendarDow;
                task.specificDatesMillisCsv = null;
                break;

            case 2: // Datas específicas
                task.recurrenceType = "SPECIFIC_DATES";
                task.weeklyDayOfWeek = null;
                StringBuilder csv = new StringBuilder();
                for (int i = 0; i < specificDates.size(); i++) {
                    csv.append(specificDates.get(i));
                    if (i < specificDates.size() - 1) csv.append(",");
                }
                task.specificDatesMillisCsv = csv.toString();
                break;
        }
        new Thread(() -> {
            long id = AppDatabase.getInstance(requireContext()).taskDao().insert(task);
            task.id = id;

            // agenda lembretes conforme recorrência
            if ("DAILY".equals(task.recurrenceType)) {
                ReminderScheduler.scheduleDaily(requireContext(), task);
            } else if ("WEEKLY".equals(task.recurrenceType)) {
                ReminderScheduler.scheduleWeekly(requireContext(), task);
            } else if ("SPECIFIC_DATES".equals(task.recurrenceType)) {
                if (task.specificDatesMillisCsv != null && !task.specificDatesMillisCsv.trim().isEmpty()) {
                    String[] parts = task.specificDatesMillisCsv.split(",");
                    for (String p : parts) {
                        try {
                            long d = Long.parseLong(p.trim());
                            ReminderScheduler.scheduleSpecificDate(requireContext(), task, d);
                        } catch (Exception ignored) {}
                    }
                }
            }

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Tarefa salva para a criança e lembrete agendado!", Toast.LENGTH_LONG).show();

                // reset UI
                etTitulo.setText("");
                etDescricao.setText("");
                etPontos.setText("");
                selectedHour = selectedMinute = null;
                tvHorario.setText("Horário não selecionado");
                specificDates.clear();
                updateDatesPreview();
                spRecorrencia.setSelection(0);
            });
        }).start();
    }
}