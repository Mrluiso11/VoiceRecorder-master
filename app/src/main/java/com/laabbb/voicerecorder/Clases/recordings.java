package com.laabbb.voicerecorder.Clases;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.laabbb.voicerecorder.R;
import com.laabbb.voicerecorder.Adaptadores.*;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import android.media.MediaMetadataRetriever;

public class recordings extends AppCompatActivity {
    private Toolbar toolbar2;
    private RecyclerView rec_audios;
    private ArrayList<audios> audiosList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuración para aprovechar el espacio bajo la barra de sistema
        EdgeToEdge.enable(this);

        // Establecer el diseño de la actividad
        setContentView(R.layout.activity_recordings);

        // Aplicar el ajuste de los insets (márgenes bajo la barra de sistema)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar la barra de herramientas
        toolbar2 = findViewById(R.id.toolbar2);

        // Inicializar el RecyclerView para mostrar la lista de audios
        rec_audios = findViewById(R.id.rec_audios);

        // Inicializar la lista que almacenará los objetos de audio
        audiosList = new ArrayList<>();

        // Método para obtener y cargar los archivos de audio disponibles
        listAudioFiles();

        // Configuración del adaptador para el RecyclerView
        AudioAdaptador adaptador = new AudioAdaptador(this, audiosList);
        rec_audios.setLayoutManager(new LinearLayoutManager(this));
        rec_audios.setAdapter(adaptador);

        // Establecer la barra de herramientas como la barra de la actividad
        setSupportActionBar(toolbar2);
        toolbar2.setNavigationIcon(R.drawable.baseline_arrow_back_24);
        toolbar2.setNavigationOnClickListener(view -> finish());
    }

    // Método para listar los archivos de audio disponibles en el dispositivo
    private void listAudioFiles() {
        audiosList = new ArrayList<>();

        File directory = getExternalFilesDir(null);
        if (directory != null) {
            File recordingsDir = new File(directory.getAbsolutePath() + "/VoiceRecordings");
            if (recordingsDir.exists() && recordingsDir.isDirectory()) {
                File[] files = recordingsDir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        // Obtener la fecha de modificación del archivo de audio (fecha de grabación)
                        Date recordingTime = new Date(file.lastModified());
                        String name = file.getName();

                        // Obtener la duración del archivo de audio
                        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                        mmr.setDataSource(file.getAbsolutePath());
                        String durationStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                        long durationMs = Long.parseLong(durationStr);
                        String duration = formatDuration(durationMs);

                        // Obtener la hora de grabación específica
                        String horaDeGrabacion = getFormattedTime(recordingTime);

                        // Obtener la ruta completa del archivo de audio
                        String filePath = file.getAbsolutePath();

                        // Crear un objeto 'audios' con los datos obtenidos y añadirlo a la lista
                        audiosList.add(new audios(name, recordingTime, duration, horaDeGrabacion, filePath));
                    }
                }
            }
        }
    }

    // Método para obtener la hora formateada a partir de un objeto Date
    private String getFormattedTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a");
        return sdf.format(date); // Devuelve la hora formateada como una cadena con AM/PM
    }

    // Método para formatear la duración del audio en formato mm:ss
    private String formatDuration(long durationMs) {
        long seconds = durationMs / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflar el menú de opciones para la actividad desde 'menurecorders.xml'
        getMenuInflater().inflate(R.menu.menurecorders, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        return super.onOptionsItemSelected(item);
    }
}
