
package com.example.studyvault.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.studyvault.R;
import com.example.studyvault.models.Subject;

import java.util.ArrayList;

public class SubjectAdapter extends ArrayAdapter<Subject> {

    public interface OnSubjectActionListener {
        void onEdit(Subject subject);
        void onDelete(Subject subject);
    }

    private final Context context;
    private final ArrayList<Subject> subjectList;
    private final OnSubjectActionListener listener;

    public SubjectAdapter(
            Context context,
            ArrayList<Subject> subjectList,
            OnSubjectActionListener listener) {

        super(context, 0, subjectList);

        this.context = context;
        this.subjectList = subjectList;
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
                    R.layout.item_subject,
                    parent,
                    false
            );
        }

        Subject subject = subjectList.get(position);

        TextView tvSubjectName =
                view.findViewById(R.id.tvSubjectName);

        Button btnEditSubject =
                view.findViewById(R.id.btnEditSubject);

        Button btnDeleteSubject =
                view.findViewById(R.id.btnDeleteSubject);

        tvSubjectName.setText(subject.getName());

        btnEditSubject.setOnClickListener(v ->
                listener.onEdit(subject)
        );

        btnDeleteSubject.setOnClickListener(v ->
                listener.onDelete(subject)
        );

        return view;
    }
}
