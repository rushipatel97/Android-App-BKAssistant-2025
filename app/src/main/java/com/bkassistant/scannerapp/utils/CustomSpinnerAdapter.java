package com.bkassistant.scannerapp.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.bkassistant.scannerapp.R;

import java.util.ArrayList;

public class CustomSpinnerAdapter extends ArrayAdapter<String> {

    private Context context;
    private ArrayList<String> values;

    public CustomSpinnerAdapter(Context context, int textViewResourceId, ArrayList<String> values) {
        super(context, textViewResourceId, values);
        this.context = context;
        this.values = values;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return getCustomView(position, convertView, parent);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return getCustomView(position, convertView, parent);
    }

    public View getCustomView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View row = inflater.inflate(R.layout.custom_spinner_item, parent, false);
        TextView textView = row.findViewById(R.id.spinnerTv);

        // Set the text
        textView.setText(values.get(position));

        // Make the last item bold
        if (position == getCount() - 1) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                textView.setTypeface(context.getResources().getFont(R.font.outfit_bold));
            }else{
                textView.setTypeface(Typeface.DEFAULT_BOLD);
            }
            textView.setTextColor(context.getResources().getColor(R.color.black));
        }

        return row;
    }
}