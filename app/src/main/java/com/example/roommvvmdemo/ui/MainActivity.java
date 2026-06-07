package com.example.roommvvmdemo.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roommvvmdemo.R;
import com.example.roommvvmdemo.data.local.Note;
import com.example.roommvvmdemo.viewmodel.NoteViewModel;

public class MainActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etDescription;
    private Button btnSave;
    private Button btnDeleteAll;
    private RecyclerView recyclerViewNotes;

    private NoteViewModel noteViewModel;
    private NoteAdapter noteAdapter;

    private Note selectedNote = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);
        recyclerViewNotes = findViewById(R.id.recyclerViewNotes);

        noteAdapter = new NoteAdapter();

        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNotes.setHasFixedSize(true);
        recyclerViewNotes.setAdapter(noteAdapter);

        noteViewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        noteViewModel.getAllNotes().observe(this, notes -> {
            noteAdapter.setNotes(notes);
        });

        btnSave.setOnClickListener(v -> saveNote());

        btnDeleteAll.setOnClickListener(v -> {
            noteViewModel.deleteAllNotes();
            selectedNote = null;
            clearFields();
            btnSave.setText("Ajouter la note");
            Toast.makeText(this, "Toutes les notes sont supprimées", Toast.LENGTH_SHORT).show();
        });

        noteAdapter.setOnNoteActionListener(new NoteAdapter.OnNoteActionListener() {
            @Override
            public void onNoteClick(Note note) {
                selectedNote = note;

                etTitle.setText(note.getTitle());
                etDescription.setText(note.getDescription());
                btnSave.setText("Modifier la note");
            }

            @Override
            public void onDeleteClick(Note note) {
                noteViewModel.delete(note);

                if (selectedNote != null && selectedNote.getId() == note.getId()) {
                    selectedNote = null;
                    clearFields();
                    btnSave.setText("Ajouter la note");
                }

                Toast.makeText(MainActivity.this, "Note supprimée", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedNote == null) {
            Note note = new Note(title, description);
            noteViewModel.insert(note);

            Toast.makeText(this, "Note ajoutée", Toast.LENGTH_SHORT).show();
        } else {
            selectedNote.setTitle(title);
            selectedNote.setDescription(description);

            noteViewModel.update(selectedNote);

            selectedNote = null;
            btnSave.setText("Ajouter la note");

            Toast.makeText(this, "Note modifiée", Toast.LENGTH_SHORT).show();
        }

        clearFields();
    }

    private void clearFields() {
        etTitle.setText("");
        etDescription.setText("");
    }
}