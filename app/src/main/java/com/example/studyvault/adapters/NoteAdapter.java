
package com.example.studyvault.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.studyvault.R;
import com.example.studyvault.models.Note;

import java.util.ArrayList;

public class NoteAdapter extends ArrayAdapter<Note> {

    public interface OnNoteActionListener {
        void onEdit(Note note);
        void onDelete(Note note);
    }

    private final Context context;
    private final ArrayList<Note> noteList;
    private final OnNoteActionListener listener;

    public NoteAdapter(
            Context context,
            ArrayList<Note> noteList,
            OnNoteActionListener listener) {

        super(context, 0, noteList);

        this.context = context;
        this.noteList = noteList;
        this.listener = listener;
    }

    @Override
    public View getView(
            int position,
            View convertView,
            ViewGroup parent) {

        View view = convertView;

        if (view == null) {
            view = LayoutInflater.from(context).inflate(
                    R.layout.item_note,
                    parent,
                    false
            );
        }

        Note note = noteList.get(position);

        TextView tvNoteTitle =
                view.findViewById(R.id.tvNoteTitle);

        TextView tvNoteContent =
                view.findViewById(R.id.tvNoteContent);

        Button btnEditNote =
                view.findViewById(R.id.btnEditNote);

        Button btnDeleteNote =
                view.findViewById(R.id.btnDeleteNote);

        tvNoteTitle.setText(note.getTitle());
        tvNoteContent.setText(note.getContent());

        btnEditNote.setOnClickListener(v ->
                listener.onEdit(note)
        );

        btnDeleteNote.setOnClickListener(v ->
                listener.onDelete(note)
        );

        return view;
    }

    public void updateList(ArrayList<Note> newList) {

        noteList.clear();
        noteList.addAll(newList);

        notifyDataSetChanged();
    }
}
