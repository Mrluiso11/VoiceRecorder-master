package com.laabbb.voicerecorder.Adaptadores;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.laabbb.voicerecorder.Clases.audios;
import com.laabbb.voicerecorder.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class AudioAdaptador extends RecyclerView.Adapter<AudioAdaptador.ViewHolder> {
    private Context context;
    private ArrayList<audios> audiosList;

    public AudioAdaptador(Context context, ArrayList<audios> audiosList) {
        this.context = context;
        this.audiosList = audiosList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar el layout de cada elemento de la lista
        View view = LayoutInflater.from(context).inflate(R.layout.audios_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        audios audio = audiosList.get(position);

        // Formatear la fecha y hora del audio
        SimpleDateFormat sdfFecha = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm", Locale.getDefault());

        // Asignar los valores a las vistas en el ViewHolder
        holder.lbl_name.setText(audio.getNombre());
        holder.lbl_fecha.setText(sdfFecha.format(audio.getFecha()));
        holder.lbl_hora.setText(audio.getHora());
        holder.lbl_duracion.setText(audio.getDuracion());

        // Configurar el OnClickListener para el botón de reproducción
        holder.play_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Obtener la ruta del archivo de audio
                String filePath = audio.getFilePath();

                // Crear una intención para reproducir el archivo de audio con la aplicación predeterminada
                Intent intent = new Intent();
                intent.setAction(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(filePath), "audio/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // Verificar si hay aplicaciones que pueden manejar esta intención
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent); // Iniciar la actividad para reproducir el audio
                } else {
                    // Mostrar mensaje si no se encuentra ninguna aplicación para manejar la intención
                    Toast.makeText(context, "No se encontró una aplicación para reproducir el audio", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return audiosList.size(); // Devolver el tamaño de la lista de audios
    }

    // ViewHolder para contener las vistas de cada elemento de la lista
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView lbl_name, lbl_fecha, lbl_hora, lbl_duracion; // Vistas para mostrar los datos del audio
        ImageView play_button; // Botón de reproducción

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Inicializar las vistas desde el layout de cada elemento
            lbl_name = itemView.findViewById(R.id.lbl_name);
            lbl_fecha = itemView.findViewById(R.id.lbl_fecha);
            lbl_hora = itemView.findViewById(R.id.lbl_hora);
            lbl_duracion = itemView.findViewById(R.id.lbl_duration);
            play_button = itemView.findViewById(R.id.play_button);
        }
    }
}
