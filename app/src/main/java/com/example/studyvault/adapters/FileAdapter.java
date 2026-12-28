
package com.example.studyvault.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.studyvault.R;
import com.example.studyvault.models.StudyFile;
import com.example.studyvault.utils.FileUtils;

import java.util.ArrayList;

public class FileAdapter extends ArrayAdapter<StudyFile> {

    public interface OnFileActionListener {
        void onOpen(StudyFile studyFile);
        void onDelete(StudyFile studyFile);
    }

    private final Context context;
    private final ArrayList<StudyFile> fileList;
    private final OnFileActionListener listener;

    public FileAdapter(
            Context context,
            ArrayList<StudyFile> fileList,
            OnFileActionListener listener) {

        super(context, 0, fileList);

        this.context = context;
        this.fileList = fileList;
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
                    R.layout.item_file,
                    parent,
                    false
            );
        }

        StudyFile studyFile = fileList.get(position);

        TextView tvFileName =
                view.findViewById(R.id.tvFileName);

        TextView tvFileType =
                view.findViewById(R.id.tvFileType);

        TextView tvFileSize =
                view.findViewById(R.id.tvFileSize);

        TextView tvFileDate =
                view.findViewById(R.id.tvFileDate);

        Button btnOpenFile =
                view.findViewById(R.id.btnOpenFile);

        Button btnDeleteFile =
                view.findViewById(R.id.btnDeleteFile);

        tvFileName.setText(studyFile.getFileName());

        tvFileType.setText(
                FileUtils.getFileCategory(studyFile.getFileName())
        );

        tvFileSize.setText(
                FileUtils.getReadableFileSize(studyFile.getFileSize())
        );

        tvFileDate.setText(studyFile.getDateAdded());

        btnOpenFile.setOnClickListener(v ->
                listener.onOpen(studyFile)
        );

        btnDeleteFile.setOnClickListener(v ->
                listener.onDelete(studyFile)
        );

        return view;
    }

    public void updateList(ArrayList<StudyFile> newList) {

        fileList.clear();
        fileList.addAll(newList);

        notifyDataSetChanged();
    }
}
